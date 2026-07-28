package com.ite.app.inventreetoetsy.dto;

public record EtsyWebhookRequest(String event_type,String resource_url,String shop_id) {} 
