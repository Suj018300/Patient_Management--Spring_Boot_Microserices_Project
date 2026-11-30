package com.hm.analytics_service.repository;
import com.hm.analytics_service.entity.BillingDailyStats;
import com.hm.analytics_service.entity.BillingDailyStatsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.UUID;
public interface BillingDailyStatsRepository extends JpaRepository<BillingDailyStats,BillingDailyStatsId> {
 @Query("select coalesce(sum(s.paidCount),0),coalesce(sum(s.unpaidCount),0),coalesce(sum(s.totalBilled),0),coalesce(sum(s.totalPaid),0) from BillingDailyStats s where s.id.branchId=:branchId and s.id.statDate between :from and :to")
 Object[] aggregate(@Param("branchId") UUID branchId,@Param("from") LocalDate from,@Param("to") LocalDate to);
}
