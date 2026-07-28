package com.ite.app.inventreetoetsy.service.auth;

import com.ite.app.inventreetoetsy.dto.EtsyErrorResponse;
import com.ite.app.inventreetoetsy.dto.EtsyTokenResponse;
import com.ite.app.inventreetoetsy.exception.EtsyAuthenticationRequiredException;
import com.ite.app.inventreetoetsy.exception.EtsyTemporaryException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Service
public class EtsyOAuthService {

    private final RestClient restClient;
    @Value("${etsy.clientid}")
    private String clientId;
    @Value("${etsy.authorization.url}")
    private String authorizationUrl;

    public EtsyOAuthService(@Qualifier("restClientDefault")RestClient restClient) {
        this.restClient = restClient;
    }

    public EtsyTokenResponse refresh(String refreshToken) {

        MultiValueMap<String, String> form =
                new LinkedMultiValueMap<>();

        form.add("grant_type", "refresh_token");
        form.add("client_id", clientId);
        form.add("refresh_token", refreshToken);

        try {

            return restClient.post()
                    .uri(authorizationUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(EtsyTokenResponse.class);

        }
        catch (HttpClientErrorException.BadRequest ex) {

            EtsyErrorResponse error = readError(ex);

            if ("invalid_grant".equals(error.error())) {

                throw new EtsyAuthenticationRequiredException(
                        "Refresh token expired or revoked."
                );
            }

            throw ex;
        }
        catch (HttpServerErrorException ex) {

            throw new EtsyTemporaryException(
                    "Etsy temporarily unavailable.",
                    ex
            );

        }

    }

    private EtsyErrorResponse readError(HttpStatusCodeException ex) {

        try {

            return new ObjectMapper()
                    .readValue(
                            ex.getResponseBodyAsString(),
                            EtsyErrorResponse.class
                    );

        } catch (Exception e) {

            return new EtsyErrorResponse(
                    "unknown",
                    ex.getResponseBodyAsString()
            );

        }

    }

}