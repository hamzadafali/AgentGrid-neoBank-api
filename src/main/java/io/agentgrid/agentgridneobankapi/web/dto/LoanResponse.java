package io.agentgrid.agentgridneobankapi.web.dto;


import io.agentgrid.agentgridneobankapi.domaine.model.LoanStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record LoanResponse(
        UUID id,
        String clientId,
        UUID applicationId,
        BigDecimal principal,
        BigDecimal annualRate,
        Integer durationMonths,
        BigDecimal monthlyPayment,
        BigDecimal remainingBalance,
        LoanStatus status,
        LocalDateTime createdAt
) {}

