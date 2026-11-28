package com.hm.hospital_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BranchResponseDto {
    private UUID branchId;
    private UUID hospitalId;
    private String branchName;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String phone;
    private Instant createdAt;
    private Instant updatedAt;
}
