package com.ite.app.inventreetoetsy.service;

import java.time.Instant;
import java.util.Base64;

import gen.etsy.model.ApplicationScopesBody;
import gen.etsy.model.ShopListing;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ite.app.inventreetoetsy.dto.EtsyWebhookRequest;
import com.ite.app.inventreetoetsy.exception.InvalidWebHookException;

import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Service
public class EtsyServiceImpl implements EtsyService {

    private final ObjectMapper objectMapper;
    private final RestClient restClient;


    @Value("${etsy.clientid.secret}")
    private String secret;

    public EtsyServiceImpl(ObjectMapper objectMapper, @Qualifier("etsyClient") RestClient restClient) {
        this.objectMapper = objectMapper;
        this.restClient = restClient;
    }

    @Override
    public void handlePaidEvent(String webhookId, String webHookTimestamp, String webhookSignature, EtsyWebhookRequest request) {
        checkRequest(webhookId, Long.parseLong(webhookSignature), webhookSignature, request);
        restClient.get().uri(request.resource_url()).retrieve().body(ShopListing.class);
    }

    private void checkRequest(String webhookId, long webHookTimestamp, String webhookSignature, EtsyWebhookRequest request) {
        String json = objectMapper.writeValueAsString(request);
        String signedContent = webhookId + "." + webHookTimestamp + "." + json;

        byte[] secretbyte = Base64.getDecoder().decode(secret.split("_")[1]);
        String expectedSignature = Base64.getEncoder().encodeToString(hmacWithApacheCommons(secretbyte, signedContent));
        if (!expectedSignature.equalsIgnoreCase(webhookSignature)) {
            throw new InvalidWebHookException("Invalid signature");
        }
        if ((Instant.now().getEpochSecond() - webHookTimestamp) > 300) {
            throw new InvalidWebHookException("Invalid Timestamp");
        }
    }

    private static byte[] hmacWithApacheCommons(byte[] key, String data) {
        String hmac = new HmacUtils("HmacSHA256", key).hmacHex(data);
        return hmac.getBytes();
    }
}
