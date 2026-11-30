package com.hm.analytics_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name="doctor_workload")
public class DoctorWorkload {
    @Id private UUID doctorId;
    @Column(nullable=false) private String doctorName;
    @Column(nullable=false) private UUID branchId;
    @Column(nullable=false) private long activePatientCount;
    @Column(nullable=false) private long totalPatientsHandled;
    public DoctorWorkload(){}
    public UUID getDoctorId(){return doctorId;} public void setDoctorId(UUID v){doctorId=v;} public String getDoctorName(){return doctorName;} public void setDoctorName(String v){doctorName=v;} public UUID getBranchId(){return branchId;} public void setBranchId(UUID v){branchId=v;} public long getActivePatientCount(){return activePatientCount;} public void setActivePatientCount(long v){activePatientCount=v;} public long getTotalPatientsHandled(){return totalPatientsHandled;} public void setTotalPatientsHandled(long v){totalPatientsHandled=v;}
}
