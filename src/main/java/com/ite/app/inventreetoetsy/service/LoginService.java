package com.ite.app.inventreetoetsy.service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;

public interface LoginService {
    ResponseEntity<Void> login();
    void loginCallback(String state,String code, String error, String error_description, String error_uri);
}
