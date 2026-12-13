package com.hm.hospital_service.exception;

import com.hm.hospital_service.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {
    @Mock
    private BindingResult bindingResult;

    @Mock
    private MethodArgumentNotValidException validationException;

    @InjectMocks
    private GlobalExceptionHandler handler;

    @Test
    void resourceNotFoundReturns404ErrorResponse() {
        var response = handler.handleNotFound(new ResourceNotFoundException("Hospital missing"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(new ErrorResponse("Hospital missing", HttpStatus.NOT_FOUND, 404), response.getBody());
    }

    @Test
    void hospitalAlreadyExistsReturns409ErrorResponse() {
        var response = handler.handleHospitalAlreadyExists(
                new HospitalAlreadyExistsException("Hospital already registered"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(new ErrorResponse("Hospital already registered", HttpStatus.CONFLICT, 409),
                response.getBody());
    }

    @Test
    void validationReturns400WithFieldErrorMap() {
        when(validationException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(
                List.of(new FieldError("request", "name", "Name is required")));

        var response = handler.handleValidationException(validationException);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("name", "Name is required"), response.getBody());
    }
}
