package com.hm.analytics_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name="branch_daily_stats")
public class BranchDailyStats {
    @EmbeddedId private BranchDailyStatsId id;
    @Column(nullable=false) private long patientsAdmitted;
    @Column(nullable=false) private long patientsDischarged;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal revenueCollected=BigDecimal.ZERO;
    public BranchDailyStats(){}
    public BranchDailyStats(BranchDailyStatsId id){this.id=id;}
    public BranchDailyStatsId getId(){return id;} public void setId(BranchDailyStatsId id){this.id=id;}
    public long getPatientsAdmitted(){return patientsAdmitted;} public void setPatientsAdmitted(long v){patientsAdmitted=v;}
    public long getPatientsDischarged(){return patientsDischarged;} public void setPatientsDischarged(long v){patientsDischarged=v;}
    public BigDecimal getRevenueCollected(){return revenueCollected;} public void setRevenueCollected(BigDecimal v){revenueCollected=v;}
}
