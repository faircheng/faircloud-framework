package com.faircloud.crypto.sm;

import com.faircloud.crypto.encrypt.AbstractValidatingEncryptEncoder;
import org.bouncycastle.crypto.CipherParameters;
import org.bouncycastle.crypto.engines.SM4Engine;
import org.bouncycastle.crypto.modes.CBCBlockCipher;
import org.bouncycastle.crypto.paddings.PKCS7Padding;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * SM4 对称加密实现（国密，类似 AES，CBC + PKCS7 填充）
 * encode：使用随机 IV 加密，返回 iv:ciphertext（均为十六进制）
 * matches：从 encoded 中提取 IV，解密后与原文比较
 * key 长度必须为 16 字节
 *
 * @author Felix Cheng
 */
public class Sm4EncryptEncoder extends AbstractValidatingEncryptEncoder {

    private static final int KEY_SIZE = 16;
    private static final int IV_SIZE = 16;

    private final byte[] key;

    /**
     * @param hexKey 32 位十六进制字符串（对应 16 字节 SM4 密钥）
     */
    public Sm4EncryptEncoder(String hexKey) {
        byte[] keyBytes = hexToBytes(hexKey);
        if (keyBytes.length != KEY_SIZE) {
            throw new IllegalArgumentException("SM4 key must be 16 bytes (32 hex chars)");
        }
        this.key = keyBytes;
    }

    @Override
    protected String encodeNonNullEncrypt(String rawEncrypt) {
        try {
            byte[] iv = new byte[IV_SIZE];
            new SecureRandom().nextBytes(iv);
            byte[] plaintext = rawEncrypt.getBytes(StandardCharsets.UTF_8);
            byte[] ciphertext = doSm4(plaintext, iv, true);
            return bytesToHex(iv) + ":" + bytesToHex(ciphertext);
        } catch (Exception e) {
            throw new IllegalStateException("SM4 encrypt failed", e);
        }
    }

    @Override
    protected boolean matchesNonNull(String rawEncrypt, String encodedEncrypt) {
        try {
            String[] parts = encodedEncrypt.split(":", 2);
            if (parts.length != 2) {
                return false;
            }
            byte[] iv = hexToBytes(parts[0]);
            byte[] ciphertext = hexToBytes(parts[1]);
            byte[] plaintext = doSm4(ciphertext, iv, false);
            return rawEncrypt.equals(new String(plaintext, StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] doSm4(byte[] input, byte[] iv, boolean forEncryption) throws Exception {
        PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(
                CBCBlockCipher.newInstance(new SM4Engine()), new PKCS7Padding());
        CipherParameters params = new ParametersWithIV(new KeyParameter(key), iv);
        cipher.init(forEncryption, params);
        byte[] output = new byte[cipher.getOutputSize(input.length)];
        int len = cipher.processBytes(input, 0, input.length, output, 0);
        len += cipher.doFinal(output, len);
        byte[] result = new byte[len];
        System.arraycopy(output, 0, result, 0, len);
        return result;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}
