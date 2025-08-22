package com.meli.item_details.api.exception;

/**
 * Custom exception class for handling file storage related errors.
 */
public class FileStorageException extends RuntimeException {
    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public FileStorageException(String message) {
        super(message);
    }
}
