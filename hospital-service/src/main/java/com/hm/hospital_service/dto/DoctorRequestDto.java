package com.hm.hospital_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DoctorRequestDto {
    @NotNull(message = "Branch ID is required")
    private UUID branchId;

    @NotBlank(message = "Name is required")
    @Size(max = 150, message = "Name cannot exceed 150 characters")
    private String name;

    @NotBlank(message = "Specialization is required")
    @Size(max = 150, message = "Specialization cannot exceed 150 characters")
    private String specialization;

    @Email(message = "Email should be valid")
    private String email;

    private String phone;
}
