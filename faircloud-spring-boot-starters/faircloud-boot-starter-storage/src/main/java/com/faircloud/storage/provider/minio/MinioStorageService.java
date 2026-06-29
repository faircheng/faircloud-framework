package com.faircloud.storage.provider.minio;

import com.faircloud.storage.properties.StorageProperties;
import com.faircloud.storage.service.StorageService;

import java.io.InputStream;
import java.time.Duration;

public class MinioStorageService implements StorageService {

    private final StorageProperties.Minio properties;

    public MinioStorageService(StorageProperties.Minio properties) {
        this.properties = properties;
    }

    @Override
    public void putObject(String bucket, String objectName, InputStream input) {

    }

    @Override
    public InputStream getObject(String bucket, String objectName) {
        return null;
    }

    @Override
    public void deleteObject(String bucket, String objectName) {

    }

    @Override
    public boolean exists(String bucket, String objectName) {
        return false;
    }

    @Override
    public String getUrl(String bucket, String objectName) {
        return "";
    }

    @Override
    public String getPresignedUrl(String bucket, String objectName, Duration expire) {
        return "";
    }
}
