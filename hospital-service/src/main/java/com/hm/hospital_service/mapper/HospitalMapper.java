package com.hm.hospital_service.mapper;

import com.hm.hospital_service.dto.HospitalRequestDto;
import com.hm.hospital_service.dto.HospitalResponseDto;
import com.hm.hospital_service.entity.Hospital;
import org.springframework.stereotype.Component;

@Component
public class HospitalMapper {
    public Hospital toEntity(HospitalRequestDto dto) {
        Hospital entity = new Hospital();
        entity.setName(dto.getName());
        entity.setAddress(dto.getAddress());
        entity.setCity(dto.getCity());
        entity.setState(dto.getState());
        entity.setCountry(dto.getCountry());
        entity.setPostalCode(dto.getPostalCode());
        entity.setPhone(dto.getPhone());
        entity.setEmail(dto.getEmail());
        entity.setRegisteredByAdminId(dto.getRegisteredByAdminId());
        return entity;
    }

    public HospitalResponseDto toDto(Hospital entity) {
        return new HospitalResponseDto(entity.getHospitalId(), entity.getName(), entity.getAddress(), entity.getCity(),
                entity.getState(), entity.getCountry(), entity.getPostalCode(), entity.getPhone(), entity.getEmail(),
                entity.getRegisteredByAdminId(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
