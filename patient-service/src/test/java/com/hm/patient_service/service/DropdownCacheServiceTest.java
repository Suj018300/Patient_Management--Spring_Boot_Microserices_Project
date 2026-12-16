package com.hm.patient_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hm.patient_service.dto.BranchSummaryDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DropdownCacheServiceTest {
    @Mock private RedisTemplate<String, String> redisTemplate;
    @Mock private ValueOperations<String, String> valueOperations;
    @InjectMocks private DropdownCacheService service;

    @Test
    void branchesJsonIsParsedSuccessfully() {
        UUID branchId = UUID.randomUUID();
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("branches::all"))
                .thenReturn("[{\"branchId\":\"" + branchId + "\",\"branchName\":\"North\"}]");
        ObjectMapper objectMapper = new ObjectMapper();
        service = new DropdownCacheService(redisTemplate, objectMapper);

        List<BranchSummaryDto> result = service.getBranches();

        assertEquals(1, result.size());
        assertEquals(branchId, result.get(0).getBranchId());
        assertEquals("North", result.get(0).getBranchName());
    }

    @Test
    void missingKeyReturnsEmptyList() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("branches::all")).thenReturn(null);
        service = new DropdownCacheService(redisTemplate, new ObjectMapper());

        assertTrue(service.getBranches().isEmpty());
    }
}
