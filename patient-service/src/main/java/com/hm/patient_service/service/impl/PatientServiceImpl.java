package com.hm.patient_service.service.impl;

import com.hm.patient_service.dto.PatientRequestDto;
import com.hm.patient_service.dto.PatientResponseDto;
import com.hm.patient_service.entity.Patient;
import com.hm.patient_service.exception.EmailAlreadyExistsException;
import com.hm.patient_service.exception.PatientDoesNotExistsException;
import com.hm.patient_service.grpc.BillingServiceGrpcClient;
import billing.BillingResponse;
import com.hm.patient_service.event.PatientDischargedEvent;
import com.hm.patient_service.event.PatientRegisteredEvent;
import io.grpc.StatusRuntimeException;
import org.springframework.kafka.core.KafkaTemplate;
import com.hm.patient_service.mapper.PatientMapper;
import com.hm.patient_service.repository.PatientRepository;
import com.hm.patient_service.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public List<PatientResponseDto> getPatients() {
        return patientRepository.findAll()
                .stream()
                .map(patient -> patientMapper.toDto(patient))
                .toList();
    }

    @Override
    public PatientResponseDto createPatient(PatientRequestDto patientRequestDto) {
        if(patientRepository.existsByEmail(patientRequestDto.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "A patient with this email"
                            + patientRequestDto.getEmail()
                            + "already exists."
            );
        }
        Patient patient = patientMapper.toEntity(patientRequestDto);
        Patient savedPatient = patientRepository.save(patient);
        String billingAccountMessage;
        try {
            BillingResponse billingResponse = billingServiceGrpcClient.createBillingAccount(
                    savedPatient.getId().toString(),
                    savedPatient.getName(),
                    savedPatient.getEmail(),
                    savedPatient.getBranchId().toString(),
                    savedPatient.getBranchName());
            if (billingResponse.getStatus().startsWith("ERROR")) {
                billingAccountMessage = "Patient registered, but the billing account could not be created automatically — please create it manually.";
            } else {
                billingAccountMessage = savedPatient.getName()
                        + "'s billing account is created and status is "
                        + billingResponse.getStatus();
            }
        } catch (StatusRuntimeException ex) {
            log.warn("Billing account creation failed for patient {}: {}",
                    savedPatient.getId(), ex.getMessage(), ex);
            billingAccountMessage = "Patient registered, but the billing account could not be created automatically — please create it manually.";
        }
        PatientRegisteredEvent event = new PatientRegisteredEvent(
                UUID.randomUUID(),
                "PATIENT_REGISTERED",
                Instant.now(),
                savedPatient.getId(),
                savedPatient.getName(),
                savedPatient.getBranchId(),
                savedPatient.getBranchName(),
                savedPatient.getDoctorId(),
                savedPatient.getNurseId());
        kafkaTemplate.send("patient-service-events", savedPatient.getId().toString(), event);
        PatientResponseDto response = patientMapper.toDto(savedPatient);
        response.setBillingAccountMessage(billingAccountMessage);
        return response;
    }

    @Override
    public PatientResponseDto getPatientById(
            UUID id
//            PatientRequestDto patientRequestDto
    ) {
        Patient patient = patientRepository.findById(id).orElseThrow(() ->
            new PatientDoesNotExistsException(
                    "A patient with this id" + id + "does not exists."
            )
        );
        return patientMapper.toDto(patient);
    }

    @Override
    public PatientResponseDto updatePatient(
            UUID id,
            PatientRequestDto patientRequestDto
    )  {
        if(patientRepository.existsByEmailAndIdNot(patientRequestDto.getEmail(), id)) {
            throw new EmailAlreadyExistsException(
                    "A patient with this email" + patientRequestDto.getEmail() + "already exists."
            );
        }

        Patient existingPatient = patientRepository.findById(id).orElseThrow(
                () -> new PatientDoesNotExistsException(
                        "A patient with this id" + id + "does not exists."
                )
        );
        if (patientRequestDto.getName() != null) existingPatient.setName(patientRequestDto.getName());
        if (patientRequestDto.getEmail() != null) existingPatient.setEmail(patientRequestDto.getEmail());
        if (patientRequestDto.getAddress() != null) existingPatient.setAddress(patientRequestDto.getAddress());
        if (patientRequestDto.getDateOfBirth() != null) existingPatient.setDateOfBirth(patientRequestDto.getDateOfBirth());
        if (patientRequestDto.getBranchId() != null) existingPatient.setBranchId(patientRequestDto.getBranchId());
        if (patientRequestDto.getBranchName() != null) existingPatient.setBranchName(patientRequestDto.getBranchName());
        if (patientRequestDto.getDoctorId() != null) existingPatient.setDoctorId(patientRequestDto.getDoctorId());
        if (patientRequestDto.getNurseId() != null) existingPatient.setNurseId(patientRequestDto.getNurseId());

        return patientMapper.toDto(patientRepository.save(existingPatient));
    }

    @Override
    public PatientResponseDto dischargePatient(UUID id) {
        Patient patient = patientRepository.findById(id).orElseThrow(() ->
                new PatientDoesNotExistsException("A patient with this id " + id + " does not exist."));
        patient.setDischargedAt(Instant.now());
        Patient dischargedPatient = patientRepository.save(patient);
        PatientDischargedEvent event = new PatientDischargedEvent(
                UUID.randomUUID(),
                "PATIENT_DISCHARGED",
                Instant.now(),
                dischargedPatient.getId(),
                dischargedPatient.getName(),
                dischargedPatient.getBranchId(),
                dischargedPatient.getDischargedAt(),
                dischargedPatient.getDoctorId(),
                dischargedPatient.getNurseId());
        kafkaTemplate.send("patient-service-events", dischargedPatient.getId().toString(), event);
        return patientMapper.toDto(dischargedPatient);
    }

    @Override
    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }


}
