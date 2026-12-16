package com.hm.patient_service.exception;

import com.hm.patient_service.dto.ErrorResponse;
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
    @Mock private MethodArgumentNotValidException validationException;
    @Mock private BindingResult bindingResult;
    @InjectMocks private GlobalExceptionHandler handler;

    @Test void patientNotFoundReturns404() {
        var response = handler.handlePatientDoesNotExistException(
                new PatientDoesNotExistsException("Patient missing"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(new ErrorResponse("Patient missing", HttpStatus.NOT_FOUND, 404),
                response.getBody());
    }

    @Test void medicineNotFoundReturns404() {
        var response = handler.handleMedicineDoesNotExistException(
                new MedicineDoesNotExistException("Medicine missing"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(new ErrorResponse("Medicine missing", HttpStatus.NOT_FOUND, 404),
                response.getBody());
    }

    @Test void emailAlreadyExistsReturns400() {
        var response = handler.handleEmailAlreadyExistsException(
                new EmailAlreadyExistsException("Email exists"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(new ErrorResponse("Email exists", HttpStatus.BAD_REQUEST, 400),
                response.getBody());
    }

    @Test void validationReturns400FieldMap() {
        when(validationException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(
                List.of(new FieldError("request", "email", "Email is required")));

        var response = handler.handleValidationException(validationException);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("email", "Email is required"), response.getBody());
    }
}
