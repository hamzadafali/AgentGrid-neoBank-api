package io.agentgrid.agentgridneobankapi.infrastructure.repository;

import io.agentgrid.agentgridneobankapi.domaine.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findByLoanId(UUID loanId);
}
