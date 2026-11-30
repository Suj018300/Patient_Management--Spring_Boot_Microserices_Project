package com.hm.analytics_service.dto;
import java.math.BigDecimal;
public record BillingHealthDto(long paidCount,long unpaidCount,BigDecimal totalBilled,BigDecimal totalPaid){}