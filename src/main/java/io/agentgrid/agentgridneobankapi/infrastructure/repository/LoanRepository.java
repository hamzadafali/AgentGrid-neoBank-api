package io.agentgrid.agentgridneobankapi.infrastructure.repository;



import io.agentgrid.agentgridneobankapi.domaine.model.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface LoanRepository extends JpaRepository<Loan, UUID> {
    Page<Loan> findByClientId(String clientId, Pageable pageable);
}
