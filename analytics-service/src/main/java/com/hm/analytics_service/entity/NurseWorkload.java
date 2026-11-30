package com.hm.analytics_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name="nurse_workload")
public class NurseWorkload {
    @Id private UUID nurseId;
    @Column(nullable=false) private String nurseName;
    @Column(nullable=false) private UUID branchId;
    @Column(nullable=false) private long activePatientCount;
    @Column(nullable=false) private long totalPatientsHandled;
    public NurseWorkload(){}
    public UUID getNurseId(){return nurseId;} public void setNurseId(UUID v){nurseId=v;} public String getNurseName(){return nurseName;} public void setNurseName(String v){nurseName=v;} public UUID getBranchId(){return branchId;} public void setBranchId(UUID v){branchId=v;} public long getActivePatientCount(){return activePatientCount;} public void setActivePatientCount(long v){activePatientCount=v;} public long getTotalPatientsHandled(){return totalPatientsHandled;} public void setTotalPatientsHandled(long v){totalPatientsHandled=v;}
}
