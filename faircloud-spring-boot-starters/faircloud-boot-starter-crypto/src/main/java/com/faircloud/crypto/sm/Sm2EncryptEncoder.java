package com.faircloud.crypto.sm;

import com.faircloud.crypto.encrypt.AbstractValidatingEncryptEncoder;
import org.bouncycastle.asn1.gm.GMNamedCurves;
import org.bouncycastle.asn1.x9.X9ECParameters;
import org.bouncycastle.crypto.AsymmetricCipherKeyPair;
import org.bouncycastle.crypto.CipherParameters;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.crypto.generators.ECKeyPairGenerator;
import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.crypto.params.ECKeyGenerationParameters;
import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
import org.bouncycastle.crypto.params.ECPublicKeyParameters;
import org.bouncycastle.math.ec.ECPoint;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * SM2 非对称加密实现（国密，基于椭圆曲线 sm2p256v1）
 * encode：使用公钥加密，返回密文十六进制字符串
 * matches：使用私钥解密后与原文比较
 * 需通过构造器传入十六进制格式的公钥（04 开头非压缩点）和私钥（大整数 hex）
 * 可通过 {@link #generateKeyPair()} 生成密钥对
 *
 * @author Felix Cheng
 */
public class Sm2EncryptEncoder extends AbstractValidatingEncryptEncoder {

    private static final X9ECParameters SM2_PARAMS = GMNamedCurves.getByName("sm2p256v1");
    private static final ECDomainParameters DOMAIN = new ECDomainParameters(
            SM2_PARAMS.getCurve(), SM2_PARAMS.getG(), SM2_PARAMS.getN(), SM2_PARAMS.getH());

    private final ECPublicKeyParameters publicKeyParams;
    private final ECPrivateKeyParameters privateKeyParams;

    /**
     * @param hexPublicKey  十六进制公钥（04 + x + y，共 130 字符）
     * @param hexPrivateKey 十六进制私钥（64 字符大整数）
     */
    public Sm2EncryptEncoder(String hexPublicKey, String hexPrivateKey) {
        ECPoint point = DOMAIN.getCurve().decodePoint(hexToBytes(hexPublicKey));
        this.publicKeyParams = new ECPublicKeyParameters(point, DOMAIN);
        BigInteger d = new BigInteger(hexPrivateKey, 16);
        this.privateKeyParams = new ECPrivateKeyParameters(d, DOMAIN);
    }

    @Override
    protected String encodeNonNullEncrypt(String rawEncrypt) {
        try {
            SM2Engine engine = new SM2Engine(SM2Engine.Mode.C1C3C2);
            engine.init(true, new org.bouncycastle.crypto.params.ParametersWithRandom(publicKeyParams, new SecureRandom()));
            byte[] input = rawEncrypt.getBytes(StandardCharsets.UTF_8);
            byte[] ciphertext = engine.processBlock(input, 0, input.length);
            return bytesToHex(ciphertext);
        } catch (Exception e) {
            throw new IllegalStateException("SM2 encrypt failed", e);
        }
    }

    @Override
    protected boolean matchesNonNull(String rawEncrypt, String encodedEncrypt) {
        try {
            SM2Engine engine = new SM2Engine(SM2Engine.Mode.C1C3C2);
            engine.init(false, privateKeyParams);
            byte[] ciphertext = hexToBytes(encodedEncrypt);
            byte[] plaintext = engine.processBlock(ciphertext, 0, ciphertext.length);
            return rawEncrypt.equals(new String(plaintext, StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 生成 SM2 密钥对，返回 [hexPublicKey, hexPrivateKey]
     */
    public static String[] generateKeyPair() {
        ECKeyPairGenerator generator = new ECKeyPairGenerator();
        generator.init(new ECKeyGenerationParameters(DOMAIN, new SecureRandom()));
        AsymmetricCipherKeyPair keyPair = generator.generateKeyPair();
        ECPublicKeyParameters pub = (ECPublicKeyParameters) keyPair.getPublic();
        ECPrivateKeyParameters priv = (ECPrivateKeyParameters) keyPair.getPrivate();
        String hexPub = bytesToHex(pub.getQ().getEncoded(false));
        String hexPriv = priv.getD().toString(16);
        return new String[]{hexPub, hexPriv};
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
