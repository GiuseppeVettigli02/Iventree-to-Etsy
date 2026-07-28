package com.ite.app.inventreetoetsy.service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import com.ite.app.inventreetoetsy.dto.EtsyToken;
import com.ite.app.inventreetoetsy.dto.EtsyTokenResponse;
import com.ite.app.inventreetoetsy.exception.AuthenticationCallbackException;
import com.ite.app.inventreetoetsy.exception.LoginException;
import com.ite.app.inventreetoetsy.service.auth.TokenStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@Slf4j
public class LoginServiceImpl implements LoginService {

    @Value("${etsy.authentication.url}")
    private String etsyLoginUrl;
    @Value("${etsy.authentication.scopes}")
    private String etsyLoginScope;
    @Value("${etsy.authorization.url}")
    private String etsyAuthorizationUrl;
    @Value("${etsy.redirect.url}")
    private String etsyRedirectUrl;
    @Value("${etsy.clientid}")
    private String etsyClientId;
    private String uuidRequest;
    private String codeVerifier;
    private final RestClient restClient;
    private final TokenStoreService tokenStoreService;


    public LoginServiceImpl(@Qualifier("restClientDefault") RestClient restClient, TokenStoreService tokenStoreService) {
        this.restClient = restClient;
        this.tokenStoreService = tokenStoreService;
    }

    @Override
    public ResponseEntity<Void> login() {
        uuidRequest = UUID.randomUUID().toString();
        String codeChallenge = "";
        try {
            codeVerifier = generateCodeVerifier();
            codeChallenge = generateCodeChallenge(codeVerifier);
        } catch (Exception e) {
            throw new LoginException("Cannot create challenge", e);
        }

        URI uri = UriComponentsBuilder
                .fromUriString(etsyLoginUrl)
                .queryParam("response_type", "code")
                .queryParam("client_id", etsyClientId)
                .queryParam("redirect_uri", etsyRedirectUrl)
                .queryParam("scope", etsyLoginScope)
                .queryParam("state", uuidRequest)
                .queryParam("code_challenge", codeChallenge)
                .queryParam("code_challenge_method", "S256")
                .build().toUri();
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(uri)
                .build();
    }

    @Override
    public void loginCallback(String state, String code, String error, String error_description, String error_uri) {
        if (error != null && !error.isBlank()) {
            if (!log.isDebugEnabled()) {
                error_uri = null;
            }
            throw new AuthenticationCallbackException(error_description, error, error_uri);
        }
        if (!state.equals(uuidRequest)) {
            throw new AuthenticationCallbackException("invalid state");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("grant_type", "authorization_code");
        form.add("client_id", etsyClientId);
        form.add("redirect_uri", etsyRedirectUrl);
        form.add("code", code);
        form.add("code_verifier", codeVerifier);


        EtsyTokenResponse body = restClient.post()
                .uri(etsyAuthorizationUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(EtsyTokenResponse.class);

        if (body != null) {
            tokenStoreService.save(new EtsyToken(body.accessToken(), body.refreshToken(), Instant.now().plusSeconds(body.expiresIn())));
            return;
        }
        throw new AuthenticationCallbackException("Invalid response body in callback");
    }

    String generateCodeVerifier(){
        SecureRandom secureRandom = new SecureRandom();
        byte[] codeVerifier = new byte[32];
        secureRandom.nextBytes(codeVerifier);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(codeVerifier);
    }

    String generateCodeChallenge(String codeVerifier)throws NoSuchAlgorithmException {
        byte[] bytes = codeVerifier.getBytes(StandardCharsets.UTF_8);
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        messageDigest.update(bytes, 0, bytes.length);
        byte[] digest = messageDigest.digest();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    }
}
