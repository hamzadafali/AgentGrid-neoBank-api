package io.agentgrid.agentgridneobankapi.web.api;



import io.agentgrid.agentgridneobankapi.domaine.services.CreditService;
import io.agentgrid.agentgridneobankapi.web.dto.ApplicationRequest;
import io.agentgrid.agentgridneobankapi.web.dto.ApplicationResponse;
import io.agentgrid.agentgridneobankapi.web.dto.SimulateRequest;
import io.swagger.v3.oas.annotations.Operation;


import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Client Applications", description = "Endpoints for clients to simulate and apply for credit")
public class ApplicationController {
    private final CreditService creditService;

    @PostMapping("/simulate")
    @Operation(summary = "Simulate a credit to see DTI and monthly payment")
    public ApplicationResponse simulate(@RequestBody @Valid SimulateRequest request) {
        return creditService.simulate(request);
    }

    @PostMapping
    @Operation(summary = "Submit a new credit application")
    public ApplicationResponse create(@RequestBody @Valid ApplicationRequest request) {
        return creditService.createApplication(request);
    }

    @GetMapping
    @Operation(summary = "List client applications (simulated clientId required in query)")
    public Page<ApplicationResponse> list(@RequestParam String clientId, Pageable pageable) {
        return creditService.listApplications(clientId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get application details")
    public ApplicationResponse get(@PathVariable UUID id) {
        return creditService.getApplication(id);
    }
}

