package io.agentgrid.agentgridneobankapi.web.api;


import io.agentgrid.agentgridneobankapi.domaine.services.CreditService;
import io.agentgrid.agentgridneobankapi.web.dto.ApplicationResponse;
import io.agentgrid.agentgridneobankapi.web.dto.DecisionRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/applications")
@RequiredArgsConstructor
@Tag(name = "Admin Operations", description = "Endpoints for back-office decision making")
public class AdminController {
    private final CreditService creditService;

    @GetMapping
    @Operation(summary = "List all applications for admin review")
    public Page<ApplicationResponse> list(Pageable pageable) {
        return creditService.listApplications(null, pageable);
    }

    @PostMapping("/{id}/decision")
    @Operation(summary = "Approve or reject a credit application")
    public ApplicationResponse decision(@PathVariable UUID id, @RequestBody @Valid DecisionRequest request) {
        return creditService.decide(id, request);
    }
}

