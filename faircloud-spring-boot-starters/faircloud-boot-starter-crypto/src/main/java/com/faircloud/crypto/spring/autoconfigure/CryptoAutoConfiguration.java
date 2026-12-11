package com.faircloud.crypto.spring.autoconfigure;

import com.faircloud.crypto.kms.KmsFactory;
import com.faircloud.crypto.properties.CryptoProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * crypto starter 自动配置
 * 将 CryptoProperties 中的密钥注入到 KmsFactory，
 * 应用可通过 KmsFactory.setKeyProvider() 替换为 KMS 实现
 *
 * @author Felix Cheng
 */
@AutoConfiguration
@EnableConfigurationProperties(CryptoProperties.class)
public class CryptoAutoConfiguration {

    public CryptoAutoConfiguration(CryptoProperties properties) {
        KmsFactory.setKeyProvider(keyId -> switch (keyId) {
            case "CRYPTO_SM2_PUBLIC_KEY" -> properties.getSm2().getPublicKey();
            case "CRYPTO_SM2_PRIVATE_KEY" -> properties.getSm2().getPrivateKey();
            case "CRYPTO_SM4_KEY" -> properties.getSm4().getKey();
            default -> throw new IllegalArgumentException("未知的密钥 ID: " + keyId);
        });
    }
}
