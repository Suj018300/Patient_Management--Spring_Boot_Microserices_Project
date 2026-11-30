package com.hm.analytics_service.dto;
import org.springframework.http.HttpStatus;
public record ErrorResponse(String message,HttpStatus status,int statusCode){}
