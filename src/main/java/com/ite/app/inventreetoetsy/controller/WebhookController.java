package com.ite.app.inventreetoetsy.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ite.app.inventreetoetsy.dto.EtsyWebhookRequest;
import com.ite.app.inventreetoetsy.service.EtsyService;

import lombok.extern.slf4j.Slf4j;


@RestController
@RequestMapping("/webhook")
@Slf4j
public class WebhookController {

    private final EtsyService etsyService;

    public WebhookController(EtsyService etsyService) {
        this.etsyService = etsyService;
    }


    
    


    @PostMapping("/etsy/paid")
    public ResponseEntity<Void> handlePaidEvent(@RequestHeader(name = "webhook-id") String webhookId,
            @RequestHeader(name = "webhook-timestamp") String webHookTimestamp,
            @RequestHeader(name = "webhook-signature") String webhookSignature,
            @RequestBody String request) {
        log.info("fromEtsy request: {}", request);
        etsyService.handlePaidEvent(webhookId,webHookTimestamp,webhookSignature,request);
        return ResponseEntity.ok().build();
    }

   

}
