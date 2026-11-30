package com.hm.analytics_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="length_of_stay_record")
public class LengthOfStayRecord {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false) private UUID branchId;
    @Column(nullable=false) private UUID patientId;
    @Column(nullable=false) private Instant admittedAt;
    @Column(nullable=false) private Instant dischargedAt;
    @Column(nullable=false) private double durationHours;
    public LengthOfStayRecord(){}
    public LengthOfStayRecord(UUID branchId,UUID patientId,Instant admittedAt,Instant dischargedAt,double durationHours){this.branchId=branchId;this.patientId=patientId;this.admittedAt=admittedAt;this.dischargedAt=dischargedAt;this.durationHours=durationHours;}
    public UUID getId(){return id;} public UUID getBranchId(){return branchId;} public UUID getPatientId(){return patientId;} public Instant getAdmittedAt(){return admittedAt;} public Instant getDischargedAt(){return dischargedAt;} public double getDurationHours(){return durationHours;}
}
