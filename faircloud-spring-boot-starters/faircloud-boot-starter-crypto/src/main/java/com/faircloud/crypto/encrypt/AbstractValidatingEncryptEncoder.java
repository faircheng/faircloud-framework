package com.faircloud.crypto.encrypt;

import org.jspecify.annotations.Nullable;

public abstract class AbstractValidatingEncryptEncoder implements EncryptEncoder {

    public final @Nullable String encode(@Nullable CharSequence rawEncrypt) {
        return rawEncrypt == null ? null : this.encodeNonNullEncrypt(rawEncrypt.toString());
    }

    protected abstract String encodeNonNullEncrypt(String rawEncrypt);

    public final boolean matches(@Nullable CharSequence rawEncrypt, @Nullable String encodedEncrypt) {
        return rawEncrypt != null && !rawEncrypt.isEmpty() && encodedEncrypt != null && !encodedEncrypt.isEmpty() && this.matchesNonNull(rawEncrypt.toString(), encodedEncrypt);
    }

    protected abstract boolean matchesNonNull(String rawEncrypt, String encodedEncrypt);

    public final boolean upgradeEncoding(@Nullable String encodedEncrypt) {
        return encodedEncrypt != null && !encodedEncrypt.isEmpty() && this.upgradeEncodingNonNull(encodedEncrypt);
    }

    protected boolean upgradeEncodingNonNull(String encodedEncrypt) {
        return false;
    }
}
