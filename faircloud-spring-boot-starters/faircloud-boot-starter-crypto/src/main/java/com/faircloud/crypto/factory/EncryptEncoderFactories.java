package com.faircloud.crypto.factory;

import com.faircloud.crypto.encrypt.DelegatingEncryptEncoder;
import com.faircloud.crypto.encrypt.EncryptEncoder;
import com.faircloud.crypto.sm.Sm2EncryptEncoder;
import com.faircloud.crypto.sm.Sm3EncryptEncoder;
import com.faircloud.crypto.sm.Sm4EncryptEncoder;
import com.google.common.collect.Maps;

import java.util.Map;

public final class EncryptEncoderFactories {

    private EncryptEncoderFactories() {}

    public static EncryptEncoder createDelegatingEncryptEncoder() {
        String encodingId = "sm2";
        Map<String, EncryptEncoder> encoders = Maps.newHashMap();
        encoders.put(encodingId, new Sm2EncryptEncoder());
        encoders.put("sm3", new Sm3EncryptEncoder());
        encoders.put("sm4", new Sm4EncryptEncoder());
        return new DelegatingEncryptEncoder(encodingId, encoders);
    }
}
