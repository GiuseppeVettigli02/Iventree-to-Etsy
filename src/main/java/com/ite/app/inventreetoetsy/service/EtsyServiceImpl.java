package com.ite.app.inventreetoetsy.service;

import java.time.Instant;
import java.util.Base64;

import gen.etsy.model.ShopListing;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ite.app.inventreetoetsy.dto.EtsyWebhookRequest;
import com.ite.app.inventreetoetsy.exception.InvalidWebHookException;

import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
public class EtsyServiceImpl implements EtsyService {

    private final ObjectMapper objectMapper;
    private final RestClient restClient;


    @Value("${etsy.webhook.paid.secret}")
    private String paidSecret;

    public EtsyServiceImpl(ObjectMapper objectMapper, @Qualifier("etsyClient") RestClient restClient) {
        this.objectMapper = objectMapper;
        this.restClient = restClient;
    }

    @Override
    public void handlePaidEvent(String webhookId, String webHookTimestamp, String webhookSignature, String request) {
        EtsyWebhookRequest etsyWebhookRequest = checkRequest(webhookId, Long.parseLong(webHookTimestamp), webhookSignature, request);
        log.info("resource_url = {}", etsyWebhookRequest.resource_url());
        ShopListing body = restClient.get().uri(etsyWebhookRequest.resource_url()).retrieve().body(ShopListing.class);




        log.info("body= {}", body);
    }

    private EtsyWebhookRequest checkRequest(String webhookId, long webHookTimestamp, String webhookSignature, String request) {
        String signedContent = webhookId + "." + webHookTimestamp + "." + request;

        byte[] secretbyte = Base64.getDecoder().decode(paidSecret.split("_")[1]);
        String expectedSignature = Base64.getEncoder().encodeToString(hmacWithApacheCommons(secretbyte, signedContent));
        String signature = webhookSignature.substring(webhookSignature.indexOf(',') + 1);

        if (!expectedSignature.equalsIgnoreCase(signature)) {
            throw new InvalidWebHookException("Invalid signature");
        }
        if ((Instant.now().getEpochSecond() - webHookTimestamp) > 300) {
            throw new InvalidWebHookException("Invalid Timestamp");
        }
        return objectMapper.readValue(request, EtsyWebhookRequest.class);
    }

    private static byte[] hmacWithApacheCommons(byte[] key, String data) {
        return new HmacUtils(HmacAlgorithms.HMAC_SHA_256, key).hmac(data);
    }
}
