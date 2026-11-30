package com.hm.analytics_service.exception;
import com.hm.analytics_service.dto.ErrorResponse;
import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.ExceptionHandler; import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<ErrorResponse> handle(IllegalArgumentException ex){return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage(),HttpStatus.BAD_REQUEST,400));}
}
