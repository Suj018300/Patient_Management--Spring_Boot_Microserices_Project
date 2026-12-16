package com.hm.billingservice.exception;

import com.hm.billingservice.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {
    @InjectMocks private GlobalExceptionHandler handler;

    @Test
    void billingNotFoundReturns404ErrorResponse() {
        var response = handler.handleNotFound(
                new BillingNotFoundException("Billing record missing"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(new ErrorResponse("Billing record missing", HttpStatus.NOT_FOUND, 404),
                response.getBody());
    }
}
