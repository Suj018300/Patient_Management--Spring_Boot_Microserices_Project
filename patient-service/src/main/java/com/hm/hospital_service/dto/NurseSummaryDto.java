package com.hm.hospital_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NurseSummaryDto {
    private UUID nurseId;
    private String name;
}
