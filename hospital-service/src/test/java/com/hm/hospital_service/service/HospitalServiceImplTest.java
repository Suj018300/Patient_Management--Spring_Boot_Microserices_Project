package com.hm.hospital_service.service;

import com.hm.hospital_service.dto.HospitalRequestDto;
import com.hm.hospital_service.entity.Hospital;
import com.hm.hospital_service.exception.HospitalAlreadyExistsException;
import com.hm.hospital_service.mapper.HospitalMapper;
import com.hm.hospital_service.repository.HospitalRepository;
import com.hm.hospital_service.service.impl.HospitalServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class HospitalServiceImplTest {
    private HospitalRepository repository;
    private HospitalServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(HospitalRepository.class);
        service = new HospitalServiceImpl(repository, new HospitalMapper());
    }

    @Test
    void rejectCreationWhenHospitalAlreadyExists() {
        when(repository.count()).thenReturn(1L);

        assertThrows(HospitalAlreadyExistsException.class,
                () -> service.create(new HospitalRequestDto()));
        verify(repository, never()).save(any(Hospital.class));
    }

    @Test
    void allowCreationWhenNoHospitalExists() {
        when(repository.count()).thenReturn(0L);
        UUID adminId = UUID.randomUUID();
        HospitalRequestDto request = new HospitalRequestDto("City Hospital", "Main Road", "City", "State",
                "Country", "123456", "555-0100", "hospital@example.com", adminId);
        when(repository.save(any(Hospital.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.create(request);

        verify(repository).save(any(Hospital.class));
    }
}
