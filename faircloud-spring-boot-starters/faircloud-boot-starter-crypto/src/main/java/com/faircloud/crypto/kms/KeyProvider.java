package com.faircloud.crypto.kms;

/**
 * 密钥提供者接口
 *
 * <p>抽象密钥加载方式，当前默认实现从环境变量读取（{@link EnvKeyProvider}）。
 * 后期接入密钥管理服务（KMS）时，只需提供新的实现并通过 {@link KmsFactory#setKeyProvider} 注入，
 * 无需修改加密编码器和工厂方法。
 *
 * @author Felix Cheng
 */
public interface KeyProvider {

    /**
     * 获取指定 key ID 对应的密钥值
     *
     * @param keyId 密钥标识（如 CRYPTO_SM2_PUBLIC_KEY）
     * @return 密钥字符串（hex 格式）
     */
    String getKey(String keyId);
}
