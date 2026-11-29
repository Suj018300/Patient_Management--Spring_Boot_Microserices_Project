package com.hm.billingservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "billing")
public class Billing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID billingId;

    @Column(nullable = false)
    private UUID patientId;

    @Column
    private UUID branchId;

    @Column
    private String branchName;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal consultationFee;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal roomCharges;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal medicineCharges;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal otherCharges;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalFees;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BillingStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
