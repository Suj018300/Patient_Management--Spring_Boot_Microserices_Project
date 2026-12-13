package com.hm.hospital_service.service;

import com.hm.hospital_service.entity.Branch;
import com.hm.hospital_service.entity.Hospital;
import com.hm.hospital_service.dto.BranchRequestDto;
import com.hm.hospital_service.dto.BranchResponseDto;
import com.hm.hospital_service.mapper.BranchMapper;
import com.hm.hospital_service.repository.BranchRepository;
import com.hm.hospital_service.repository.HospitalRepository;
import com.hm.hospital_service.service.impl.BranchServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.AnnotationCacheOperationSource;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.interceptor.CacheInterceptor;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchServiceImplTest {
    @Mock
    private BranchRepository branchRepository;

    @Mock
    private HospitalRepository hospitalRepository;

    @Mock
    private BranchMapper branchMapper;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Mock
    private CacheManager cacheManager;

    @Mock
    private Cache cache;

    @InjectMocks
    private BranchServiceImpl service;

    @Test
    void softDeleteMarksBranchDeletedAndSetsDeletedAt() {
        UUID branchId = UUID.randomUUID();
        Branch branch = new Branch();
        branch.setBranchId(branchId);
        when(branchRepository.findById(branchId)).thenReturn(Optional.of(branch));

        service.softDelete(branchId);

        assertTrue(branch.isDeleted());
        assertNotNull(branch.getDeletedAt());
        verify(branchRepository).save(branch);
    }

    @Test
    void softDeleteEvictsTheBranchesCacheEntryThroughMockCacheManager() {
        UUID branchId = UUID.randomUUID();
        Branch branch = new Branch();
        when(branchRepository.findById(branchId)).thenReturn(Optional.of(branch));
        when(cacheManager.getCache("branches")).thenReturn(cache);
        CacheInterceptor cacheInterceptor = new CacheInterceptor();
        cacheInterceptor.setCacheManager(cacheManager);
        cacheInterceptor.setCacheOperationSource(new AnnotationCacheOperationSource());
        cacheInterceptor.afterPropertiesSet();
        cacheInterceptor.afterSingletonsInstantiated();
        ProxyFactory proxyFactory = new ProxyFactory(service);
        proxyFactory.setProxyTargetClass(true);
        proxyFactory.addAdvice(cacheInterceptor);
        BranchService proxiedService = (BranchService) proxyFactory.getProxy();

        proxiedService.softDelete(branchId);

        verify(cacheManager).getCache("branches");
        verify(cache).evict("all");
    }

    @Test
    void createSavesBranchAndPublishesCreatedEvent() {
        UUID hospitalId = UUID.randomUUID();
        Hospital hospital = new Hospital();
        BranchRequestDto request = new BranchRequestDto(hospitalId, "North", "Main St", null, null, null, null, null);
        Branch branch = new Branch();
        BranchResponseDto response = mock(BranchResponseDto.class);
        when(hospitalRepository.findById(hospitalId)).thenReturn(Optional.of(hospital));
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> {
            Branch saved = invocation.getArgument(0);
            saved.setBranchId(UUID.randomUUID());
            return saved;
        });
        when(branchMapper.toDto(any(Branch.class))).thenReturn(response);

        assertSame(response, service.create(request));

        verify(branchRepository).save(argThat(saved -> saved.getHospital() == hospital
                && "North".equals(saved.getBranchName())));
        verify(kafkaTemplate).send(eq("hospital-service-events"), anyString(), any());
    }

    @Test
    void updateSavesChangesAndPublishesOnlyWhenBranchNameChanges() {
        UUID branchId = UUID.randomUUID();
        UUID hospitalId = UUID.randomUUID();
        Branch branch = new Branch();
        branch.setBranchId(branchId);
        branch.setBranchName("Old name");
        Hospital hospital = new Hospital();
        BranchRequestDto request = new BranchRequestDto(hospitalId, "New name", "New address",
                "City", "State", "Country", "12345", "555");
        BranchResponseDto response = mock(BranchResponseDto.class);
        when(branchRepository.findById(branchId)).thenReturn(Optional.of(branch));
        when(hospitalRepository.findById(hospitalId)).thenReturn(Optional.of(hospital));
        when(branchRepository.save(branch)).thenReturn(branch);
        when(branchMapper.toDto(branch)).thenReturn(response);

        assertSame(response, service.update(branchId, request));

        assertEquals("New name", branch.getBranchName());
        assertEquals("New address", branch.getAddress());
        verify(kafkaTemplate).send(eq("hospital-service-events"), eq(branchId.toString()), any());
    }

    @Test
    void branchMutationsEvictTheAllBranchesCacheEntry() throws NoSuchMethodException {
        assertBranchCacheEviction(BranchServiceImpl.class.getMethod("create", BranchRequestDto.class));
        assertBranchCacheEviction(BranchServiceImpl.class.getMethod("update", UUID.class, BranchRequestDto.class));
        assertBranchCacheEviction(BranchServiceImpl.class.getMethod("softDelete", UUID.class));
    }

    private void assertBranchCacheEviction(java.lang.reflect.Method method) {
        CacheEvict cacheEvict = method.getAnnotation(CacheEvict.class);
        assertNotNull(cacheEvict);
        assertEquals("branches", cacheEvict.value()[0]);
        assertEquals("'all'", cacheEvict.key());
    }
}
