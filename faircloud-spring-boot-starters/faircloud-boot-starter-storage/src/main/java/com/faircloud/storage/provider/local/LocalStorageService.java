package com.faircloud.storage.provider.local;

import com.faircloud.storage.properties.StorageProperties;
import com.faircloud.storage.service.StorageService;
import lombok.SneakyThrows;
import org.springframework.util.StreamUtils;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Duration;

public class LocalStorageService implements StorageService {

    private final Path rootPath;

    private final StorageProperties.Local properties;

    public LocalStorageService(StorageProperties.Local properties) {
        this.properties = properties;
        this.rootPath = Paths.get(properties.getPath()).toAbsolutePath().normalize();
    }

    private Path resolvePath(String bucket, String objectName) {
        Path resolved = rootPath.resolve(bucket).resolve(objectName).normalize();
        if (!resolved.startsWith(rootPath)) {
            throw new SecurityException("非法路径：bucket/objectName 试图穿越根目录");
        }
        return resolved;
    }

    @SneakyThrows
    @Override
    public void putObject(String bucket, String objectName, InputStream input) {
        Path path = resolvePath(bucket, objectName);
        Files.createDirectories(path.getParent());
        try (OutputStream out = Files.newOutputStream(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            StreamUtils.copy(input, out);
        }
    }

    @SneakyThrows
    @Override
    public InputStream getObject(String bucket, String objectName) {
        Path path = resolvePath(bucket, objectName);
        return Files.newInputStream(path);
    }

    @SneakyThrows
    @Override
    public void deleteObject(String bucket, String objectName) {
        Path path = resolvePath(bucket, objectName);
        Files.deleteIfExists(path);
    }

    @Override
    public boolean exists(String bucket, String objectName) {
        Path path = resolvePath(bucket, objectName);
        return Files.exists(path);
    }

    @Override
    public String getUrl(String bucket, String objectName) {
        return properties.getPath() + "/" + bucket + "/" + objectName;
    }

    @Override
    public String getPresignedUrl(String bucket, String objectName, Duration expire) {
        return properties.getPath() + "/" + bucket + "/" + objectName;
    }
}
