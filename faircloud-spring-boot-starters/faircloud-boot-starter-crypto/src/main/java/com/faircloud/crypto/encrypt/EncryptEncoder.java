package com.faircloud.crypto.encrypt;

import org.jspecify.annotations.Nullable;

public interface EncryptEncoder {

    @Nullable String encode(@Nullable CharSequence rawPassword);

    boolean matches(@Nullable CharSequence rawPassword, @Nullable String encodedPassword);

    default boolean upgradeEncoding(@Nullable String encodedPassword) {
        return false;
    }
}
