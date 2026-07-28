package com.ite.app.inventreetoetsy.controller;

import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;

import com.ite.app.inventreetoetsy.service.auth.EtsyTokenManager;
import com.ite.app.inventreetoetsy.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/login")
@Slf4j
@RequiredArgsConstructor
public class LoginController {



    private final LoginService loginService;

    private final EtsyTokenManager etsyTokenManager;

    @GetMapping
    public ResponseEntity<Void> login() throws UnsupportedEncodingException, NoSuchAlgorithmException {
        return loginService.login();
    }

    @GetMapping("/callback")
    public ResponseEntity<String> loginCallback(@RequestParam(required = false) String code,
                                              @RequestParam(required = true) String state,
                                              @RequestParam(required = false) String error,
                                              @RequestParam(required = false) String error_description,
                                              @RequestParam(required = false) String error_uri) {
        log.info("Callback received");
        loginService.loginCallback(state,code,error,error_description,error_uri);
        return ResponseEntity.ok().body("Token retrieved");
    }

    @GetMapping("/token")
    public ResponseEntity<String> getToken(){
        return ResponseEntity.ok(etsyTokenManager.getAccessToken());
    }


}
