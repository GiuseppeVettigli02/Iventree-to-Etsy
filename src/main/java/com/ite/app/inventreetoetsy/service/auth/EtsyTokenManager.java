package com.ite.app.inventreetoetsy.service.auth;

import com.ite.app.inventreetoetsy.dto.EtsyToken;
import com.ite.app.inventreetoetsy.dto.EtsyTokenResponse;
import com.ite.app.inventreetoetsy.exception.EtsyAuthenticationRequiredException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EtsyTokenManager {

    private final TokenStoreService tokenStore;
    private final EtsyOAuthService oauthService;

    public String getAccessToken() {

        EtsyToken token = tokenStore.load()
                .orElseThrow(() ->
                        new EtsyAuthenticationRequiredException(
                                "No Etsy token configured."
                        ));

        if (token.isExpired()) {
            token = refresh(token);
        }

        return token.accessToken();
    }

    private synchronized EtsyToken refresh(EtsyToken current) {

        EtsyToken latest = tokenStore.load().orElseThrow();

        if (!latest.isExpired()) {
            return latest;
        }

        try {

            EtsyTokenResponse response =
                    oauthService.refresh(latest.refreshToken());

            EtsyToken refreshed = new EtsyToken(
                    response.accessToken(),
                    response.refreshToken(),
                    Instant.now().plusSeconds(response.expiresIn())
            );

            tokenStore.save(refreshed);

            return refreshed;

        }
        catch (EtsyAuthenticationRequiredException ex) {

            tokenStore.delete();

            throw ex;

        }

    }

}