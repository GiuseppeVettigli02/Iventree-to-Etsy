package com.ite.app.inventreetoetsy.service;

import com.ite.app.inventreetoetsy.dto.EtsyWebhookRequest;

public interface EtsyService {
    void handlePaidEvent(String webhookId, String webHookTimestamp, String webhookSignature,
            EtsyWebhookRequest request);
}
