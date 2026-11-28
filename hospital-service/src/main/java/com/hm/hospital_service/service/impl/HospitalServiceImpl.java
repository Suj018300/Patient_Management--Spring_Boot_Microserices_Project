package com.hm.hospital_service.service.impl;

import com.hm.hospital_service.dto.HospitalRequestDto;
import com.hm.hospital_service.dto.HospitalResponseDto;
import com.hm.hospital_service.entity.Hospital;
import com.hm.hospital_service.exception.HospitalAlreadyExistsException;
import com.hm.hospital_service.exception.ResourceNotFoundException;
import com.hm.hospital_service.mapper.HospitalMapper;
import com.hm.hospital_service.repository.HospitalRepository;
import com.hm.hospital_service.service.HospitalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HospitalServiceImpl implements HospitalService {
    private final HospitalRepository hospitalRepository;
    private final HospitalMapper hospitalMapper;

    @Override
    public HospitalResponseDto create(HospitalRequestDto request) {
        if (hospitalRepository.count() > 0) {
            throw new HospitalAlreadyExistsException("A hospital is already registered in the system.");
        }
        return hospitalMapper.toDto(hospitalRepository.save(hospitalMapper.toEntity(request)));
    }

    @Override
    public List<HospitalResponseDto> getAll() {
        return hospitalRepository.findAll().stream().map(hospitalMapper::toDto).toList();
    }

    @Override
    public HospitalResponseDto getById(UUID id) {
        return hospitalMapper.toDto(findById(id));
    }

    @Override
    public HospitalResponseDto update(UUID id, HospitalRequestDto request) {
        Hospital hospital = findById(id);
        hospital.setName(request.getName());
        hospital.setAddress(request.getAddress());
        hospital.setCity(request.getCity());
        hospital.setState(request.getState());
        hospital.setCountry(request.getCountry());
        hospital.setPostalCode(request.getPostalCode());
        hospital.setPhone(request.getPhone());
        hospital.setEmail(request.getEmail());
        hospital.setRegisteredByAdminId(request.getRegisteredByAdminId());
        return hospitalMapper.toDto(hospitalRepository.save(hospital));
    }

    @Override
    public void delete(UUID id) {
        hospitalRepository.delete(findById(id));
    }

    private Hospital findById(UUID id) {
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found: " + id));
    }
}
