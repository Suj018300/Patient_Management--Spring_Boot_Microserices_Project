package com.hm.analytics_service.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class BillingDailyStatsId implements Serializable {
    private UUID branchId; private LocalDate statDate;
    public BillingDailyStatsId(){} public BillingDailyStatsId(UUID branchId,LocalDate statDate){this.branchId=branchId;this.statDate=statDate;}
    public UUID getBranchId(){return branchId;} public void setBranchId(UUID v){branchId=v;} public LocalDate getStatDate(){return statDate;} public void setStatDate(LocalDate v){statDate=v;}
    @Override public boolean equals(Object o){if(this==o)return true;if(!(o instanceof BillingDailyStatsId x))return false;return Objects.equals(branchId,x.branchId)&&Objects.equals(statDate,x.statDate);} 
    @Override public int hashCode(){return Objects.hash(branchId,statDate);}
}
