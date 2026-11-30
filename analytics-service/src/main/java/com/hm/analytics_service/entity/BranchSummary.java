package com.hm.analytics_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name="branch_summary")
public class BranchSummary {
    @Id private UUID branchId;
    @Column(nullable=false) private String branchName;
    @Column(nullable=false) private long doctorCount;
    @Column(nullable=false) private long nurseCount;
    @Column(nullable=false) private long activePatientCount;
    @Column(nullable=false) private long totalPatientsHandled;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal revenueCollected=BigDecimal.ZERO;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal pendingAmount=BigDecimal.ZERO;
    public BranchSummary(){}
    public UUID getBranchId(){return branchId;} public void setBranchId(UUID v){branchId=v;}
    public String getBranchName(){return branchName;} public void setBranchName(String v){branchName=v;}
    public long getDoctorCount(){return doctorCount;} public void setDoctorCount(long v){doctorCount=v;}
    public long getNurseCount(){return nurseCount;} public void setNurseCount(long v){nurseCount=v;}
    public long getActivePatientCount(){return activePatientCount;} public void setActivePatientCount(long v){activePatientCount=v;}
    public long getTotalPatientsHandled(){return totalPatientsHandled;} public void setTotalPatientsHandled(long v){totalPatientsHandled=v;}
    public BigDecimal getRevenueCollected(){return revenueCollected;} public void setRevenueCollected(BigDecimal v){revenueCollected=v;}
    public BigDecimal getPendingAmount(){return pendingAmount;} public void setPendingAmount(BigDecimal v){pendingAmount=v;}
}
