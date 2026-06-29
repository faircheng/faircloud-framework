package com.faircloud.storage.provider.oss;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.faircloud.storage.properties.StorageProperties;
import com.faircloud.storage.service.StorageService;

import java.io.InputStream;
import java.time.Duration;
import java.util.Date;

/**
 * oss service impl
 *
 * @author Felix Cheng
 */
public class OssStorageService implements StorageService {

    private final OSS ossClient;

    private final StorageProperties.Oss properties;

    public OssStorageService(StorageProperties.Oss properties) {
        this.properties = properties;
        this.ossClient = new OSSClientBuilder().build(properties.getEndpoint(), properties.getAccessKey(), properties.getSecretKey());
    }

    @Override
    public void putObject(String bucket, String objectName, InputStream input) {
        ossClient.putObject(bucket, objectName, input);
    }

    @Override
    public InputStream getObject(String bucket, String objectName) {
        return ossClient.getObject(bucket, objectName).getObjectContent();
    }

    @Override
    public void deleteObject(String bucket, String objectName) {
        ossClient.deleteObject(bucket, objectName);
    }

    @Override
    public boolean exists(String bucket, String objectName) {
        return ossClient.doesObjectExist(bucket, objectName);
    }

    @Override
    public String getUrl(String bucket, String objectName) {
        return "https://" + bucket + "." + properties.getEndpoint() + "/" + objectName;
    }

    @Override
    public String getPresignedUrl(String bucket, String objectName, Duration expire) {
        Date expiration = new Date(System.currentTimeMillis() + expire.toMillis());
        return ossClient.generatePresignedUrl(bucket, objectName, expiration).toString();
    }
}
