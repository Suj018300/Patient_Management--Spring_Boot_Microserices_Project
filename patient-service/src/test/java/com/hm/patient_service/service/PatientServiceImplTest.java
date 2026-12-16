package com.hm.patient_service.service;

import billing.BillingResponse;
import com.hm.patient_service.dto.PatientRequestDto;
import com.hm.patient_service.dto.PatientResponseDto;
import com.hm.patient_service.entity.Patient;
import com.hm.patient_service.grpc.BillingServiceGrpcClient;
import com.hm.patient_service.mapper.PatientMapper;
import com.hm.patient_service.repository.PatientRepository;
import com.hm.patient_service.service.impl.PatientServiceImpl;
import io.grpc.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTest {
    @Mock private PatientRepository patientRepository;
    @Mock private PatientMapper patientMapper;
    @Mock private BillingServiceGrpcClient billingClient;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;
    @InjectMocks private PatientServiceImpl service;

    private PatientRequestDto request() {
        return new PatientRequestDto("Alice", "alice@example.com", "Main St",
                LocalDate.of(1990, 1, 1), UUID.randomUUID(), "North",
                UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void createSuccessSetsBillingAccountMessageAndPublishesEvent() {
        PatientRequestDto request = request();
        Patient patient = patient(request);
        PatientResponseDto response = new PatientResponseDto();
        when(patientRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(patientMapper.toEntity(request)).thenReturn(patient);
        when(patientRepository.save(patient)).thenAnswer(invocation -> {
            Patient saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            saved.setAdmittedAt(Instant.now());
            return saved;
        });
        when(billingClient.createBillingAccount(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(BillingResponse.newBuilder().setStatus("PENDING").build());
        when(patientMapper.toDto(patient)).thenReturn(response);

        PatientResponseDto result = service.createPatient(request);

        assertEquals("Alice's billing account is created and status is PENDING",
                result.getBillingAccountMessage());
        verify(kafkaTemplate).send(eq("patient-service-events"), eq(patient.getId().toString()), any());
    }

    @Test
    void createTransportFailureUsesManualCreationMessage() {
        PatientRequestDto request = request();
        Patient patient = patient(request);
        PatientResponseDto response = new PatientResponseDto();
        when(patientRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(patientMapper.toEntity(request)).thenReturn(patient);
        when(patientRepository.save(patient)).thenAnswer(invocation -> {
            Patient saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });
        when(billingClient.createBillingAccount(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenThrow(Status.UNAVAILABLE.asRuntimeException());
        when(patientMapper.toDto(patient)).thenReturn(response);

        PatientResponseDto result = service.createPatient(request);

        assertEquals("Patient registered, but the billing account could not be created automatically — please create it manually.",
                result.getBillingAccountMessage());
    }

    @Test
    void createErrorStatusUsesManualCreationMessage() {
        PatientRequestDto request = request();
        Patient patient = patient(request);
        PatientResponseDto response = new PatientResponseDto();
        when(patientRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(patientMapper.toEntity(request)).thenReturn(patient);
        when(patientRepository.save(patient)).thenAnswer(invocation -> {
            Patient saved = invocation.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });
        when(billingClient.createBillingAccount(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(BillingResponse.newBuilder().setStatus("ERROR_PATIENT_CREATE").build());
        when(patientMapper.toDto(patient)).thenReturn(response);

        assertEquals("Patient registered, but the billing account could not be created automatically — please create it manually.",
                service.createPatient(request).getBillingAccountMessage());
    }

    @Test
    void dischargeSetsDischargedAtAndPreservesAdmissionAndStaffFields() {
        UUID id = UUID.randomUUID();
        Patient patient = patient(request());
        patient.setId(id);
        patient.setAdmittedAt(Instant.parse("2025-01-01T00:00:00Z"));
        UUID doctorId = patient.getDoctorId();
        UUID nurseId = patient.getNurseId();
        PatientResponseDto response = new PatientResponseDto();
        when(patientRepository.findById(id)).thenReturn(Optional.of(patient));
        when(patientRepository.save(patient)).thenReturn(patient);
        when(patientMapper.toDto(patient)).thenReturn(response);

        service.dischargePatient(id);

        assertNotNull(patient.getDischargedAt());
        assertEquals(Instant.parse("2025-01-01T00:00:00Z"), patient.getAdmittedAt());
        assertEquals(doctorId, patient.getDoctorId());
        assertEquals(nurseId, patient.getNurseId());
        verify(kafkaTemplate).send(eq("patient-service-events"), eq(id.toString()), any());
    }

    @Test
    void updateChangesEditableFields() {
        UUID id = UUID.randomUUID();
        Patient patient = patient(request());
        PatientRequestDto update = request();
        update.setName("Updated");
        update.setAddress("Updated St");
        when(patientRepository.existsByEmailAndIdNot(update.getEmail(), id)).thenReturn(false);
        when(patientRepository.findById(id)).thenReturn(Optional.of(patient));
        when(patientRepository.save(patient)).thenReturn(patient);
        PatientResponseDto response = new PatientResponseDto();
        when(patientMapper.toDto(patient)).thenReturn(response);

        assertSame(response, service.updatePatient(id, update));
        assertEquals("Updated", patient.getName());
        assertEquals("Updated St", patient.getAddress());
    }

    private Patient patient(PatientRequestDto request) {
        Patient patient = new Patient();
        patient.setName(request.getName());
        patient.setEmail(request.getEmail());
        patient.setAddress(request.getAddress());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setBranchId(request.getBranchId());
        patient.setBranchName(request.getBranchName());
        patient.setDoctorId(request.getDoctorId());
        patient.setNurseId(request.getNurseId());
        return patient;
    }
}
