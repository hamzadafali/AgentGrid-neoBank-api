package io.agentgrid.agentgridneobankapi.web.dto;


import io.agentgrid.agentgridneobankapi.domaine.model.ApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        String clientId,
        BigDecimal amount,
        Integer durationMonths,
        BigDecimal annualRate,
        BigDecimal monthlyIncome,
        BigDecimal monthlyCharges,
        BigDecimal dti,
        boolean preEligible,
        BigDecimal monthlyPayment,
        ApplicationStatus status,
        String rejectionReason,
        LocalDateTime createdAt
) {}

