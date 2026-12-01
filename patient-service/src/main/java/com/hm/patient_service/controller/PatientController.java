package com.hm.patient_service.controller;


import com.hm.patient_service.dto.CreatePatientValidationGroup;
import com.hm.patient_service.dto.PatientRequestDto;
import com.hm.patient_service.dto.PatientResponseDto;
import com.hm.patient_service.dto.BranchSummaryDto;
import com.hm.patient_service.dto.DoctorSummaryDto;
import com.hm.patient_service.dto.NurseSummaryDto;
import com.hm.patient_service.service.DropdownCacheService;
import com.hm.patient_service.service.PatientService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
@Tag(name = "Patient", description = "API for managing Patients.")
@PreAuthorize("hasAnyRole('ADMIN','STAFF')")
public class PatientController {

//    @Autowired
    private final PatientService patientService;
    private final DropdownCacheService dropdownCacheService;

    @GetMapping("/form-data/branches")
    public ResponseEntity<List<BranchSummaryDto>> getBranches() {
        return ResponseEntity.ok(dropdownCacheService.getBranches());
    }

    @GetMapping("/form-data/branches/{branchId}/doctors")
    public ResponseEntity<List<DoctorSummaryDto>> getDoctors(@PathVariable UUID branchId) {
        return ResponseEntity.ok(dropdownCacheService.getDoctors(branchId));
    }

    @GetMapping("/form-data/branches/{branchId}/nurses")
    public ResponseEntity<List<NurseSummaryDto>> getNurses(@PathVariable UUID branchId) {
        return ResponseEntity.ok(dropdownCacheService.getNurses(branchId));
    }

    @GetMapping
    public ResponseEntity<List<PatientResponseDto>> getPatients() {
        List<PatientResponseDto> patients = patientService.getPatients();
        return ResponseEntity.ok().body(patients);
    }

    @PostMapping
    public ResponseEntity<PatientResponseDto> createPatient(
            @Validated({CreatePatientValidationGroup.class})
            @RequestBody PatientRequestDto patientRequestDto
    ) {
        PatientResponseDto patientResponseDto = patientService.createPatient(patientRequestDto);
        return ResponseEntity.ok().body(patientResponseDto);
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<PatientResponseDto> getPatientById(
            @PathVariable UUID id
    ) {
        PatientResponseDto patientResponseDto = patientService.getPatientById(id);
        return ResponseEntity.ok().body(patientResponseDto);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<PatientResponseDto> updatePatient(
            @PathVariable UUID id,
            @Valid @RequestBody PatientRequestDto patientRequestDto
    ) {
        PatientResponseDto patientResponseDto = patientService.updatePatient(id, patientRequestDto);
        return ResponseEntity.ok().body(patientResponseDto);
    }

    @PatchMapping(path = "/{id}/discharge")
    public ResponseEntity<PatientResponseDto> dischargePatient(@PathVariable UUID id) {
        return ResponseEntity.ok(patientService.dischargePatient(id));
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable UUID id) {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }


}

