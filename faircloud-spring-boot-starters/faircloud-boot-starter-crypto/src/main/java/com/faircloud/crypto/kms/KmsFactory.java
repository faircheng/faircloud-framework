package com.faircloud.crypto.kms;

/**
 * 密钥管理工厂
 *
 * <p>持有全局 {@link KeyProvider} 实例，由 {@code CryptoAutoConfiguration} 在启动时注入
 * 基于 {@code application.yaml} 配置的实现。接入外部 KMS 时，调用
 * {@link #setKeyProvider} 替换为 KMS 实现即可，无需修改加密逻辑。
 *
 * @author Felix Cheng
 */
public class KmsFactory {

    private static KeyProvider keyProvider;

    private KmsFactory() {}

    public static KeyProvider getKeyProvider() {
        if (keyProvider == null) {
            throw new IllegalStateException("KeyProvider 尚未初始化，请确认 crypto starter 已正确引入并配置 crypto.sm2/sm4 属性");
        }
        return keyProvider;
    }

    /**
     * 注入密钥提供者，由 CryptoAutoConfiguration 或自定义 KMS 实现调用
     */
    public static void setKeyProvider(KeyProvider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("keyProvider cannot be null");
        }
        keyProvider = provider;
    }
}

