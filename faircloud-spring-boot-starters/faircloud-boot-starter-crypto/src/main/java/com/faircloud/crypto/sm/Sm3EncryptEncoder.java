package com.faircloud.crypto.sm;

import com.faircloud.crypto.encrypt.AbstractValidatingEncryptEncoder;
import org.bouncycastle.crypto.digests.SM3Digest;

/**
 * SM3 哈希摘要实现（国密，类似 SHA-256，单向不可逆）
 * encode：计算 SM3 摘要并返回十六进制字符串
 * matches：对原文重新计算摘要后与已存储摘要比较
 *
 * @author Felix Cheng
 */
public class Sm3EncryptEncoder extends AbstractValidatingEncryptEncoder {

    @Override
    protected String encodeNonNullEncrypt(String rawEncrypt) {
        byte[] input = rawEncrypt.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        SM3Digest digest = new SM3Digest();
        digest.update(input, 0, input.length);
        byte[] result = new byte[digest.getDigestSize()];
        digest.doFinal(result, 0);
        return bytesToHex(result);
    }

    @Override
    protected boolean matchesNonNull(String rawEncrypt, String encodedEncrypt) {
        return encodeNonNullEncrypt(rawEncrypt).equalsIgnoreCase(encodedEncrypt);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
