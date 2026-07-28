package com.ite.app.inventreetoetsy.service.auth;

import com.ite.app.inventreetoetsy.dto.EtsyToken;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Optional;
@Service
@RequiredArgsConstructor
public class TokenStoreServiceImpl implements TokenStoreService {

    private final ObjectMapper mapper;
    private final CryptoService crypto;

    @Value("${etsy.token-store.path}")
    private Path tokenStorePath;

    @Override
    public Optional<EtsyToken> load() {
        Path file = tokenStorePath;

        if (Files.notExists(file)) {
            return Optional.empty();
        }
        try {

            byte[] encrypted = Files.readAllBytes(file);

            byte[] json = crypto.decrypt(encrypted);

            return Optional.of(
                    mapper.readValue(json, EtsyToken.class)
            );

        } catch (IOException e) {

            throw new IllegalStateException(e);

        }

    }

    @Override
    public void save(EtsyToken token) {
        try {

            Path file = tokenStorePath;

            Files.createDirectories(file.getParent());

            byte[] json =
                    mapper.writeValueAsBytes(token);

            byte[] encrypted =
                    crypto.encrypt(json);

            Path tmp =
                    Files.createTempFile(
                            file.getParent(),
                            "etsy",
                            ".tmp"
                    );

            Files.write(
                    tmp,
                    encrypted,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            try {

                Files.setPosixFilePermissions(
                        tmp,
                        PosixFilePermissions.fromString("rw-------")
                );
            } catch (UnsupportedOperationException ignore) {
            }

            Files.move(
                    tmp,
                    file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );

        } catch (IOException e) {

            throw new IllegalStateException(e);

        }
    }

    @Override
    public void delete() {
        try {
            Files.deleteIfExists(tokenStorePath);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
