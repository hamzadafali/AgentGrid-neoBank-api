package io.agentgrid.agentgridneobankapi.web.dto;

import jakarta.validation.constraints.NotNull;

public record DecisionRequest(
        @NotNull Boolean approved,
        String reason
) {}