package com.hm.auth_service.repositories;

import com.hm.auth_service.entities.InviteCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InviteCodeRepository extends JpaRepository<InviteCode, UUID> {
    Optional<InviteCode> findByCodeAndActiveTrue(String code);
    List<InviteCode> findByActiveTrue();
    boolean existsByCode(String code);
}
