package com.hm.analytics_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="patient_admission")
public class PatientAdmission {
    @Id private UUID patientId;
    @Column(nullable=false) private UUID branchId;
    @Column(nullable=false) private Instant admittedAt;
    public PatientAdmission(){}
    public PatientAdmission(UUID patientId,UUID branchId,Instant admittedAt){this.patientId=patientId;this.branchId=branchId;this.admittedAt=admittedAt;}
    public UUID getPatientId(){return patientId;} public void setPatientId(UUID v){patientId=v;}
    public UUID getBranchId(){return branchId;} public void setBranchId(UUID v){branchId=v;}
    public Instant getAdmittedAt(){return admittedAt;} public void setAdmittedAt(Instant v){admittedAt=v;}
}
