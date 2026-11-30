package com.hm.analytics_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name="billing_daily_stats")
public class BillingDailyStats {
    @EmbeddedId private BillingDailyStatsId id;
    @Column(nullable=false) private long paidCount;
    @Column(nullable=false) private long unpaidCount;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal totalBilled=BigDecimal.ZERO;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal totalPaid=BigDecimal.ZERO;
    public BillingDailyStats(){} public BillingDailyStats(BillingDailyStatsId id){this.id=id;}
    public BillingDailyStatsId getId(){return id;} public void setId(BillingDailyStatsId id){this.id=id;}
    public long getPaidCount(){return paidCount;} public void setPaidCount(long v){paidCount=v;} public long getUnpaidCount(){return unpaidCount;} public void setUnpaidCount(long v){unpaidCount=v;}
    public BigDecimal getTotalBilled(){return totalBilled;} public void setTotalBilled(BigDecimal v){totalBilled=v;} public BigDecimal getTotalPaid(){return totalPaid;} public void setTotalPaid(BigDecimal v){totalPaid=v;}
}
