package com.hm.hospital_service.exception;

public class HospitalAlreadyExistsException extends RuntimeException {
    public HospitalAlreadyExistsException(String message) {
        super(message);
    }
}
