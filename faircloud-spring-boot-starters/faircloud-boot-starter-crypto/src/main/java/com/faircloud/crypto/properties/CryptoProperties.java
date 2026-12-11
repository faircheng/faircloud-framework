package com.faircloud.crypto.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 国密加密配置
 *
 * <pre>{@code
 * crypto:
 *   sm2:
 *     public-key: 04...     # SM2 公钥（hex，04 开头非压缩点）
 *     private-key: ...      # SM2 私钥（hex 大整数）
 *   sm4:
 *     key: ...              # SM4 密钥（32 字符 hex，16 字节）
 * }</pre>
 *
 * @author Felix Cheng
 */
@Data
@ConfigurationProperties(prefix = "crypto")
public class CryptoProperties {

    private Sm2 sm2 = new Sm2();

    private Sm4 sm4 = new Sm4();

    @Data
    public static class Sm2 {
        private String publicKey;
        private String privateKey;
    }

    @Data
    public static class Sm4 {
        private String key;
    }
}
