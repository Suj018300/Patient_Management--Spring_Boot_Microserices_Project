package com.hm.hospital_service.service;

import com.hm.hospital_service.dto.HospitalRequestDto;
import com.hm.hospital_service.dto.HospitalResponseDto;
import com.hm.hospital_service.entity.Hospital;
import com.hm.hospital_service.exception.HospitalAlreadyExistsException;
import com.hm.hospital_service.mapper.HospitalMapper;
import com.hm.hospital_service.repository.HospitalRepository;
import com.hm.hospital_service.service.impl.HospitalServiceImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HospitalServiceImplTest {
    @Mock
    private HospitalRepository repository;

    @Mock
    private HospitalMapper mapper;

    @InjectMocks
    private HospitalServiceImpl service;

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
        Hospital hospital = new Hospital();
        HospitalResponseDto response = mock(HospitalResponseDto.class);
        when(mapper.toEntity(request)).thenReturn(hospital);
        when(repository.save(hospital)).thenReturn(hospital);
        when(mapper.toDto(hospital)).thenReturn(response);

        assertSame(response, service.create(request));

        verify(repository).save(hospital);
        verify(mapper).toEntity(request);
    }
}
