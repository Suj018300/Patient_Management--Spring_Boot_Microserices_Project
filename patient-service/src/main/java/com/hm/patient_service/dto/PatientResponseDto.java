package com.hm.patient_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponseDto {

    private UUID id;
    private String name;
    private String email;
    private String address;
    private LocalDate dateOfBirth;
    private UUID branchId;
    private String branchName;
    private UUID doctorId;
    private UUID nurseId;
    private Instant admittedAt;
    private Instant dischargedAt;
    private String billingAccountMessage;
}
