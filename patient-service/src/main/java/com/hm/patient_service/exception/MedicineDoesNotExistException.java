package com.hm.patient_service.exception;

public class MedicineDoesNotExistException extends RuntimeException {
    public MedicineDoesNotExistException(String message) {
        super(message);
    }
}
