package com.faircloud.crypto.encrypt;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class DelegatingEncryptEncoder extends AbstractValidatingEncryptEncoder {

    private static final String DEFAULT_ID_PREFIX = "{";

    private static final String DEFAULT_ID_SUFFIX = "}";

    private final String idPrefix;

    private final String idSuffix;

    private final String idForEncode;

    private final EncryptEncoder encryptEncoderForEncode;

    private final Map<@Nullable String, EncryptEncoder> idToEncryptEncoder;

    private EncryptEncoder defaultEncryptEncoderForMatches;

    public DelegatingEncryptEncoder(String idForEncode, Map<String, EncryptEncoder> idToEncryptEncoder) {
        this(idForEncode, idToEncryptEncoder, DEFAULT_ID_PREFIX, DEFAULT_ID_SUFFIX);
    }

    public DelegatingEncryptEncoder(String idForEncode, Map<String, EncryptEncoder> idToEncryptEncoder, String idPrefix, String idSuffix) {
        this.defaultEncryptEncoderForMatches = new UnmappedIdEncryptEncoder();
        if (idForEncode == null) {
            throw new IllegalArgumentException("idForEncode cannot be null");
        } else if (idPrefix == null) {
            throw new IllegalArgumentException("prefix cannot be null");
        } else if (idSuffix != null && !idSuffix.isEmpty()) {
            if (idPrefix.contains(idSuffix)) {
                throw new IllegalArgumentException("idPrefix " + idPrefix + " cannot contain idSuffix " + idSuffix);
            } else if (!idToEncryptEncoder.containsKey(idForEncode)) {
                throw new IllegalArgumentException("idForEncode " + idForEncode + "is not found in idToEncryptEncoder " + idToEncryptEncoder);
            } else {
                for (String id : idToEncryptEncoder.keySet()) {
                    if (id != null) {
                        if (!idPrefix.isEmpty() && id.contains(idPrefix)) {
                            throw new IllegalArgumentException("id " + id + " cannot contain " + idPrefix);
                        }

                        if (id.contains(idSuffix)) {
                            throw new IllegalArgumentException("id " + id + " cannot contain " + idSuffix);
                        }
                    }
                }

                this.idForEncode = idForEncode;
                this.encryptEncoderForEncode = idToEncryptEncoder.get(idForEncode);
                this.idToEncryptEncoder = new HashMap<>(idToEncryptEncoder);
                this.idPrefix = idPrefix;
                this.idSuffix = idSuffix;
            }
        } else {
            throw new IllegalArgumentException("suffix cannot be empty");
        }
    }

    public void setDefaultEncryptEncoderForMatches(EncryptEncoder defaultEncryptEncoderForMatches) {
        if (defaultEncryptEncoderForMatches == null) {
            throw new IllegalArgumentException("defaultEncryptEncoderForMatches cannot be null");
        } else {
            this.defaultEncryptEncoderForMatches = defaultEncryptEncoderForMatches;
        }
    }

    protected String encodeNonNullEncrypt(String rawEncrypt) {
        return this.idPrefix + this.idForEncode + this.idSuffix + this.encryptEncoderForEncode.encode(rawEncrypt);
    }

    protected boolean matchesNonNull(String rawEncrypt, String prefixEncodedEncrypt) {
        String id = this.extractId(prefixEncodedEncrypt);
        EncryptEncoder delegate = this.idToEncryptEncoder.get(id);
        if (delegate == null) {
            return this.defaultEncryptEncoderForMatches.matches(rawEncrypt, prefixEncodedEncrypt);
        } else {
            String encodedEncrypt = this.extractEncodedEncrypt(prefixEncodedEncrypt);
            return delegate.matches(rawEncrypt, encodedEncrypt);
        }
    }

    private @Nullable String extractId(@Nullable String prefixEncodedEncrypt) {
        if (prefixEncodedEncrypt == null) {
            return null;
        } else {
            int start = prefixEncodedEncrypt.indexOf(this.idPrefix);
            if (start != 0) {
                return null;
            } else {
                int end = prefixEncodedEncrypt.indexOf(this.idSuffix, start);
                return end < 0 ? null : prefixEncodedEncrypt.substring(start + this.idPrefix.length(), end);
            }
        }
    }

    protected boolean upgradeEncodingNonNull(String prefixEncodedEncrypt) {
        String id = this.extractId(prefixEncodedEncrypt);
        if (!this.idForEncode.equalsIgnoreCase(id)) {
            return true;
        } else {
            String encodedEncrypt = this.extractEncodedEncrypt(prefixEncodedEncrypt);
            return this.encryptEncoderForEncode.upgradeEncoding(encodedEncrypt);
        }
    }

    private String extractEncodedEncrypt(String prefixEncodedEncrypt) {
        int start = prefixEncodedEncrypt.indexOf(this.idSuffix);
        return prefixEncodedEncrypt.substring(start + this.idSuffix.length());
    }

    private class UnmappedIdEncryptEncoder extends AbstractValidatingEncryptEncoder {
        protected String encodeNonNullEncrypt(String rawEncrypt) {
            throw new UnsupportedOperationException("encode is not supported");
        }

        protected boolean matchesNonNull(String rawEncrypt, String prefixEncodedEncrypt) {
            String id = DelegatingEncryptEncoder.this.extractId(prefixEncodedEncrypt);
            if (id != null && !id.isBlank()) {
                throw new IllegalArgumentException(String.format("There is no encrypt encoder mapped for the id '%s'. Check your configuration to ensure it matches one of the registered encoders.", id));
            } else {
                if (prefixEncodedEncrypt != null && !prefixEncodedEncrypt.isBlank()) {
                    int start = prefixEncodedEncrypt.indexOf(DelegatingEncryptEncoder.this.idPrefix);
                    int end = prefixEncodedEncrypt.indexOf(DelegatingEncryptEncoder.this.idSuffix, start);
                    if (start < 0 && end < 0) {
                        throw new IllegalArgumentException("Given that there is no default encrypt encoder configured, each encrypt must have a encrypt encoding prefix. Please either prefix this encrypt with '{noop}' or set a default encrypt encoder in `DelegatingEncryptEncoder`.");
                    }
                }

                throw new IllegalArgumentException(String.format("The name of the encrypt encoder is improperly formatted or incomplete. The format should be '%sENCODER%sencrypt'.", DelegatingEncryptEncoder.this.idPrefix, DelegatingEncryptEncoder.this.idSuffix));
            }
        }
    }
}
