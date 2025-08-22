package com.meli.item_details.api.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FileStorageException Tests")
class FileStorageExceptionTest {

    @Test
    @DisplayName("message constructor sets message and no cause")
    void messageConstructor() {
        String msg = "file error";
        FileStorageException ex = new FileStorageException(msg);

        assertThat(ex).hasMessage(msg)
                .hasNoCause();
    }

    @Test
    @DisplayName("message and cause constructor sets both values")
    void messageAndCauseConstructor() {
        String msg = "file error";
        Throwable cause = new IllegalStateException("disk full");
        FileStorageException ex = new FileStorageException(msg, cause);

        assertThat(ex).
                hasMessage(msg)
                .hasCause(cause);
    }
}
