package com.hm.analytics_service.repository;
import com.hm.analytics_service.entity.LengthOfStayRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.UUID;
public interface LengthOfStayRecordRepository extends JpaRepository<LengthOfStayRecord,UUID> {
 @Query("select coalesce(avg(r.durationHours),0) from LengthOfStayRecord r where r.branchId=:branchId and r.dischargedAt between :from and :to")
 double average(@Param("branchId") UUID branchId,@Param("from") Instant from,@Param("to") Instant to);
}
