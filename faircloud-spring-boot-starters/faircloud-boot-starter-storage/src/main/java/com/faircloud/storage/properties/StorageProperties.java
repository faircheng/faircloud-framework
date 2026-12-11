package com.faircloud.storage.properties;

import com.faircloud.storage.enums.Provider;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Oss配置类
 *
 * @author Felix Cheng
 */
@Validated
@Data
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {

    /**
     * 默认使用的存储源名称
     */
    @NotNull
    private Provider provider;

    /**
     * 本地 配置
     */
    private Local local = new Local();

    /**
     * OSS 配置
     */
    private Oss oss = new Oss();

    /**
     * COS 配置
     */
    private Cos cos = new Cos();

    /**
     * Minio 配置
     */
    private Minio minio = new Minio();

    @Data
    public static class Local {

        private String path;
    }

    @Data
    public static class Oss {

        private String endpoint;

        private String accessKey;

        private String secretKey;
    }

    @Data
    public static class Cos {

    }

    @Data
    public static class Minio {

    }
}
