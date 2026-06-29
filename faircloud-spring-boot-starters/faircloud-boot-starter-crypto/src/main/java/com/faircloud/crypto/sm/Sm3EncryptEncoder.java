package com.faircloud.crypto.sm;

import com.faircloud.crypto.encrypt.AbstractValidatingEncryptEncoder;

public class Sm3EncryptEncoder extends AbstractValidatingEncryptEncoder {

    @Override
    protected String encodeNonNullEncrypt(String rawEncrypt) {
        return "";
    }

    @Override
    protected boolean matchesNonNull(String rawEncrypt, String encodedEncrypt) {
        return false;
    }
}
