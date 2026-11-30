package com.hm.analytics_service.repository;
import com.hm.analytics_service.entity.BranchDailyStats;
import com.hm.analytics_service.entity.BranchDailyStatsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
public interface BranchDailyStatsRepository extends JpaRepository<BranchDailyStats,BranchDailyStatsId> {
 @Query("select s from BranchDailyStats s where s.id.branchId=:branchId and s.id.statDate between :from and :to order by s.id.statDate")
 List<BranchDailyStats> findRange(@Param("branchId") UUID branchId,@Param("from") LocalDate from,@Param("to") LocalDate to);
}
