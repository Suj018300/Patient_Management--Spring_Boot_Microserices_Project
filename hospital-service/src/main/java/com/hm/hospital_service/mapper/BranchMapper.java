package com.hm.hospital_service.mapper;

import com.hm.hospital_service.dto.BranchRequestDto;
import com.hm.hospital_service.dto.BranchResponseDto;
import com.hm.hospital_service.entity.Branch;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {
    public BranchResponseDto toDto(Branch entity) {
        return new BranchResponseDto(entity.getBranchId(), entity.getHospital().getHospitalId(), entity.getBranchName(),
                entity.getAddress(), entity.getCity(), entity.getState(), entity.getCountry(), entity.getPostalCode(),
                entity.getPhone(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
