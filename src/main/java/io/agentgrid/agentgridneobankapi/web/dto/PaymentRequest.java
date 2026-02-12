package io.agentgrid.agentgridneobankapi.web.dto;



import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRequest(
        @NotNull @DecimalMin("1.00") BigDecimal amount,
        @NotNull LocalDate paymentDate
) {}

