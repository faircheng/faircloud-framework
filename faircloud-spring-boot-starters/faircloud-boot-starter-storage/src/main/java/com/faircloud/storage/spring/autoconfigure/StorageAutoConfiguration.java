package com.faircloud.storage.spring.autoconfigure;

import com.faircloud.storage.properties.StorageProperties;
import com.faircloud.storage.provider.local.LocalStorageService;
import com.faircloud.storage.provider.minio.MinioStorageService;
import com.faircloud.storage.provider.oss.OssStorageService;
import com.faircloud.storage.service.StorageService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * oss starter config
 *
 * @author Fair Cheng
 */
@AutoConfiguration
@EnableConfigurationProperties({StorageProperties.class})
public class StorageAutoConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "storage", name = "provider", havingValue = "local")
    public StorageService localStorageService(StorageProperties properties) {
        return new LocalStorageService(properties.getLocal());
    }

    @Bean
    @ConditionalOnProperty(prefix = "storage", name = "provider", havingValue = "oss")
    public StorageService ossStorageService(StorageProperties properties) {
        return new OssStorageService(properties.getOss());
    }

    @Bean
    @ConditionalOnProperty(prefix = "storage", name = "provider", havingValue = "minio")
    public StorageService minioStorageService(StorageProperties properties) {
        return new MinioStorageService(properties.getMinio());
    }
}