package com.hm.analytics_service.repository;
import com.hm.analytics_service.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent,UUID> {}
