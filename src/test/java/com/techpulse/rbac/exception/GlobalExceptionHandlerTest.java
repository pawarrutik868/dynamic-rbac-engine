
package com.techpulse.rbac.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleNotFound() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("Role not found");

        ResponseEntity<Map<String, Object>> response =
                handler.handleNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Role not found", response.getBody().get("message"));
        assertEquals(404, response.getBody().get("status"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Test
    void handleDuplicate() {
        DuplicateResourceException exception =
                new DuplicateResourceException("Role already exists");

        ResponseEntity<Map<String, Object>> response =
                handler.handleDuplicate(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Role already exists", response.getBody().get("message"));
        assertEquals(409, response.getBody().get("status"));
    }

    @Test
    void handleValidation() {
        BindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "roleRequest");

        bindingResult.addError(
                new FieldError("roleRequest", "name", "Name is required"));

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().get("status"));
        assertEquals("name: Name is required",
                response.getBody().get("message"));
    }

    @Test
    void handleGeneral() {
        Exception exception = new Exception("Internal error");

        ResponseEntity<Map<String, Object>> response =
                handler.handleGeneral(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode());
        assertEquals(500, response.getBody().get("status"));
        assertEquals("An unexpected error occurred",
                response.getBody().get("message"));
    }

    @Test
    void handleAccessDenied() {
        AccessDeniedException exception =
                new AccessDeniedException("Access denied");

        ResponseEntity<Map<String, Object>> response =
                handler.handleAccessDenied(exception);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(403, response.getBody().get("status"));
        assertEquals("Forbidden", response.getBody().get("error"));
        assertEquals(
                "You do not have permission to access this resource",
                response.getBody().get("message"));
        assertNotNull(response.getBody().get("timestamp"));
    }
}
