package com.ite.app.inventreetoetsy.service.auth;

import com.ite.app.inventreetoetsy.dto.EtsyToken;

import java.util.Optional;

public interface TokenStoreService {
    Optional<EtsyToken> load();

    void save(EtsyToken token);

    void delete();

}
