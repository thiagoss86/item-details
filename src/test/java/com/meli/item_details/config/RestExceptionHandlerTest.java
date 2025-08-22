package com.meli.item_details.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.meli.item_details.api.exception.FileStorageException;
import jakarta.validation.ConstraintViolationException;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;

@DisplayName("RestExceptionHandler Tests")
class RestExceptionHandlerTest {
    private MockMvc mockMvc;

    @RestController
    static class DummyController {
        @GetMapping("/test/notfound")
        public void notFound() {
            throw new java.util.NoSuchElementException("item missing");
        }

        @PostMapping("/test/validate")
        public void validate(@Valid @RequestBody TestDto dto) {
            // intentionally empty stub method for validation testing
        }

        @GetMapping("/test/filestorage")
        public void storageError() {
            throw new FileStorageException("disk full");
        }
        @GetMapping("/test/constraint")
        public void constraintError() {
            throw new ConstraintViolationException("viol", Collections.emptySet());
        }
    }

    static class TestDto {
        @NotBlank
        public String field;
    }

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new DummyController())
                .setControllerAdvice(new RestExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Nested
    @DisplayName("NoSuchElementException")
    class NoSuchElement {
        @Test
        @DisplayName("returns 404 with error payload")
        void handlesNotFound() throws Exception {
            mockMvc.perform(get("/test/notfound"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timetamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("item missing"));
        }
    }

    @Nested
    @DisplayName("MethodArgumentNotValidException")
    class MethodArgNotValid {
        @Test
        @DisplayName("returns 400 with error payload on validation failure")
        void handlesBadRequest() throws Exception {
            // send empty JSON to fail @NotBlank on field
            mockMvc.perform(post("/test/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timetamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("field")));
        }
    }

    @Nested
    @DisplayName("FileStorageException")
    class FileStorage {
        @Test
        @DisplayName("returns 500 with error payload on file storage error")
        void handlesFileStorage() throws Exception {
            mockMvc.perform(get("/test/filestorage"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timetamp").exists())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("File Storage Error"))
                .andExpect(jsonPath("$.message").value("disk full"));
        }
    }
    @Nested
    @DisplayName("ConstraintViolationException")
    class ConstraintViolations {
        @Test
        @DisplayName("returns 400 with details array on constraint violation")
        void handlesConstraintViolation() throws Exception {
            mockMvc.perform(get("/test/constraint"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("viol"))
                .andExpect(jsonPath("$.details", hasSize(0)));
        }
    }
}
