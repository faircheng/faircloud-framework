package com.faircloud.storage.service;

import java.io.InputStream;
import java.time.Duration;

/**
 * oss service
 *
 * @author Felix Cheng
 */
public interface StorageService {

    void putObject(String bucket, String objectName, InputStream input);

    InputStream getObject(String bucket, String objectName);

    void deleteObject(String bucket, String objectName);

    boolean exists(String bucket, String objectName);

    String getUrl(String bucket, String objectName);

    String getPresignedUrl(String bucket, String objectName, Duration expire);
}
