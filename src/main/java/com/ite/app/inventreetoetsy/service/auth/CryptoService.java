package com.ite.app.inventreetoetsy.service.auth;

public interface CryptoService {
    byte[] encrypt(byte[] plain);

    byte[] decrypt(byte[] encrypted);

}
