package com.hm.patient_service.service;

import com.hm.hospital_service.dto.BranchSummaryDto;
import com.hm.hospital_service.dto.DoctorSummaryDto;
import com.hm.hospital_service.dto.NurseSummaryDto;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DropdownCacheService {
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public List<BranchSummaryDto> getBranches() {
        return readList("branches::all", BranchSummaryDto.class);
    }

    public List<DoctorSummaryDto> getDoctors(UUID branchId) {
        return readList("doctorsByBranch::" + branchId, DoctorSummaryDto.class);
    }

    public List<NurseSummaryDto> getNurses(UUID branchId) {
        return readList("nursesByBranch::" + branchId, NurseSummaryDto.class);
    }

    private <T> List<T> readList(String key, Class<T> dtoType) {
        try {
            String value = redisTemplate.opsForValue().get(key);
            if (value == null || value.isBlank()) {
                return Collections.emptyList();
            }
            return objectMapper.copy()
                    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                    .readValue(value,
                            objectMapper.getTypeFactory().constructCollectionType(List.class, dtoType));
        } catch (RuntimeException | com.fasterxml.jackson.core.JsonProcessingException ex) {
            log.warn("Unable to read dropdown cache key {}: {}", key, ex.getMessage());
            return Collections.emptyList();
        }
    }
}
