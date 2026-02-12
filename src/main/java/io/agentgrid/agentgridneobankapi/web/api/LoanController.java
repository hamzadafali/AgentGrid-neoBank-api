package io.agentgrid.agentgridneobankapi.web.api;


import io.agentgrid.agentgridneobankapi.domaine.model.Payment;
import io.agentgrid.agentgridneobankapi.domaine.services.LoanService;
import io.agentgrid.agentgridneobankapi.web.dto.LoanResponse;
import io.agentgrid.agentgridneobankapi.web.dto.PaymentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@Tag(name = "Loans", description = "Endpoints for managing active loans and payments")
public class LoanController {
    private final LoanService loanService;

    @GetMapping
    @Operation(summary = "List client loans")
    public Page<LoanResponse> list(@RequestParam String clientId, Pageable pageable) {
        return loanService.listLoans(clientId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get loan details")
    public LoanResponse get(@PathVariable UUID id) {
        return loanService.getLoan(id);
    }

    @PostMapping("/{id}/payments")
    @Operation(summary = "Register a manual payment")
    public void pay(@PathVariable UUID id, @RequestBody @Valid PaymentRequest request) {
        loanService.registerPayment(id, request);
    }

    @GetMapping("/{id}/payments")
    @Operation(summary = "Get payment history for a loan")
    public List<Payment> getPayments(@PathVariable UUID id) {
        return loanService.getPayments(id);
    }
}

