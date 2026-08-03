package com.ite.app.inventreetoetsy.service;

import com.ite.app.inventreetoetsy.dto.EtsyWebhookRequest;
import gen.etsy.model.ShopListing;

public interface EtsyService {
    void handlePaidEvent(String webhookId, String webHookTimestamp, String webhookSignature,
                                String request);
}
