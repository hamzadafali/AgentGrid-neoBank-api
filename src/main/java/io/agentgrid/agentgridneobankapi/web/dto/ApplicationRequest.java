package io.agentgrid.agentgridneobankapi.web.dto;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ApplicationRequest(
        @NotBlank String clientId,
        @NotNull @DecimalMin("1000") BigDecimal amount,
        @NotNull @Min(6) @Max(84) Integer durationMonths,
        @NotNull @DecimalMin("0.01") @DecimalMax("0.20") BigDecimal annualRate,
        @NotNull @DecimalMin("100") BigDecimal monthlyIncome,
        @NotNull @DecimalMin("0") BigDecimal monthlyCharges
) {}

