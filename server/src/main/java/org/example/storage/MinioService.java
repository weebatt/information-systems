package org.example.storage;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.example.config.Env;

import java.io.InputStream;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Logger;

@ApplicationScoped
public class MinioService {
    private static final Logger LOG = Logger.getLogger(MinioService.class.getName());
    private MinioClient client;
    private String bucket;

    @PostConstruct
    void init() {
        String endpoint = Objects.requireNonNullElse(Env.get("MINIO_ENDPOINT"), "http://localhost:9000");
        String access = Objects.requireNonNullElse(Env.get("MINIO_ACCESS_KEY"), "minioadmin");
        String secret = Objects.requireNonNullElse(Env.get("MINIO_SECRET_KEY"), "minioadmin");
        boolean secure = Boolean.parseBoolean(Env.getOrDefault("MINIO_SECURE", "false"));
        this.bucket = Objects.requireNonNullElse(Env.get("MINIO_BUCKET"), "imports");

        MinioClient.Builder b = MinioClient.builder().endpoint(endpoint);
        if (secure) b = b.credentials(access, secret);
        else b = b.credentials(access, secret);
        this.client = b.build();

        try {
            ensureBucket();
        } catch (Exception e) {
            LOG.warning("MinIO bucket ensure failed: " + e.getMessage());
        }
    }

    public void ensureBucket() throws Exception {
        boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
    }

    public String putObject(String objectName, InputStream stream, long size, String contentType) throws Exception {
        ensureBucket();
        client.putObject(PutObjectArgs.builder()
                .bucket(bucket)
                .object(objectName)
                .contentType(contentType)
                .stream(stream, size, -1)
                .build());
        return objectName;
    }

    public InputStream getObject(String objectName) throws Exception {
        return client.getObject(GetObjectArgs.builder().bucket(bucket).object(objectName).build());
    }

    public void removeObject(String objectName) {
        try {
            client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(objectName).build());
        } catch (Exception e) {
            LOG.warning("Failed to remove MinIO object " + objectName + ": " + e.getMessage());
        }
    }

    public String generateKey(String originalFileName) {
        String base = UUID.randomUUID().toString();
        if (originalFileName == null || originalFileName.isBlank()) return "imports/" + base + ".json";
        String safe = originalFileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        return "imports/" + base + "-" + safe;
    }

    public String getBucket() { return bucket; }
}
