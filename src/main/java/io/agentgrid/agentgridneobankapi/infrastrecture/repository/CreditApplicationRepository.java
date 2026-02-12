package io.agentgrid.agentgridneobankapi.infrastrecture.repository;



import io.agentgrid.agentgridneobankapi.domaine.model.CreditApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CreditApplicationRepository extends JpaRepository<CreditApplication, UUID> {
    Page<CreditApplication> findByClientId(String clientId, Pageable pageable);
}

