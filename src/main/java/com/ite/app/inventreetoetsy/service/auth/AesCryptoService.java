package com.ite.app.inventreetoetsy.service.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class AesCryptoService implements CryptoService {

        private static final int IV_LENGTH = 12;
        private static final int TAG_LENGTH = 128;

        private final SecretKey key;

        public AesCryptoService(
                @Value("${ETSY_AES_KEY}") String base64Key) {

            byte[] decoded = Base64.getDecoder().decode(base64Key);

            if (decoded.length != 32) {
                throw new IllegalArgumentException(
                        "AES key must be exactly 32 bytes"
                );
            }

            this.key = new SecretKeySpec(decoded, "AES");
        }

        @Override
        public byte[] encrypt(byte[] plain) {

            try {

                byte[] iv = new byte[IV_LENGTH];
                SecureRandom.getInstanceStrong().nextBytes(iv);

                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

                cipher.init(
                        Cipher.ENCRYPT_MODE,
                        key,
                        new GCMParameterSpec(TAG_LENGTH, iv)
                );

                byte[] encrypted = cipher.doFinal(plain);

                ByteBuffer buffer =
                        ByteBuffer.allocate(iv.length + encrypted.length);

                buffer.put(iv);
                buffer.put(encrypted);

                return buffer.array();

            } catch (GeneralSecurityException e) {

                throw new IllegalStateException(e);

            }

        }

        @Override
        public byte[] decrypt(byte[] encrypted) {

            try {

                ByteBuffer buffer = ByteBuffer.wrap(encrypted);

                byte[] iv = new byte[IV_LENGTH];
                buffer.get(iv);

                byte[] cipherText = new byte[buffer.remaining()];
                buffer.get(cipherText);

                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

                cipher.init(
                        Cipher.DECRYPT_MODE,
                        key,
                        new GCMParameterSpec(TAG_LENGTH, iv)
                );

                return cipher.doFinal(cipherText);

            } catch (GeneralSecurityException e) {

                throw new IllegalStateException(e);

            }

        }


  }
