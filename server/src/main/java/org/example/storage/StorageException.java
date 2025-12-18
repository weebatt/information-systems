package org.example.storage;

/**
 * Marker exception for storage-related failures (e.g., MinIO/S3).
 * Used to classify errors in HTTP layer without relying on generic IO errors.
 */
public class StorageException extends RuntimeException {
    public StorageException(String message, Throwable cause) { super(message, cause); }
    public StorageException(String message) { super(message); }
}

