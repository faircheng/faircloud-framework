package com.faircloud.crypto.factory;

import com.faircloud.crypto.encrypt.DelegatingEncryptEncoder;
import com.faircloud.crypto.encrypt.EncryptEncoder;
import com.faircloud.crypto.kms.KmsFactory;
import com.faircloud.crypto.kms.KeyProvider;
import com.faircloud.crypto.sm.Sm2EncryptEncoder;
import com.faircloud.crypto.sm.Sm3EncryptEncoder;
import com.faircloud.crypto.sm.Sm4EncryptEncoder;
import com.google.common.collect.Maps;

import java.util.Map;

/**
 * 加密编码器工厂
 *
 * <p>唯一入口：{@link #createDelegatingEncryptEncoder(String)}，传入算法名（sm2 / sm3 / sm4）。
 * 密钥由 {@link KmsFactory} 提供，默认从环境变量读取，接入 KMS 时通过
 * {@link KmsFactory#setKeyProvider} 替换实现即可。
 *
 * <p>环境变量约定：
 * <ul>
 *   <li>SM2：{@code CRYPTO_SM2_PUBLIC_KEY}、{@code CRYPTO_SM2_PRIVATE_KEY}</li>
 *   <li>SM4：{@code CRYPTO_SM4_KEY}</li>
 *   <li>SM3：无需密钥</li>
 * </ul>
 *
 * @author Felix Cheng
 */
public final class EncryptEncoderFactories {

    private EncryptEncoderFactories() {}

    /**
     * 创建 Delegating 加密编码器
     *
     * @param algorithm 默认编码算法：sm2 / sm3 / sm4
     * @return 包含全部国密算法的委托编码器
     */
    public static EncryptEncoder createDelegatingEncryptEncoder(String algorithm) {
        KeyProvider keys = KmsFactory.getKeyProvider();
        Map<String, EncryptEncoder> encoders = Maps.newHashMap();
        encoders.put("sm3", new Sm3EncryptEncoder());
        encoders.put("sm2", new Sm2EncryptEncoder(
                keys.getKey("CRYPTO_SM2_PUBLIC_KEY"),
                keys.getKey("CRYPTO_SM2_PRIVATE_KEY")));
        encoders.put("sm4", new Sm4EncryptEncoder(
                keys.getKey("CRYPTO_SM4_KEY")));
        return new DelegatingEncryptEncoder(algorithm, encoders);
    }
}
