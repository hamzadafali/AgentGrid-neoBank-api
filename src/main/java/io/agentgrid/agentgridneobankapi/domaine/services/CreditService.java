package io.agentgrid.agentgridneobankapi.domaine.services;




import io.agentgrid.agentgridneobankapi.domaine.model.ApplicationStatus;
import io.agentgrid.agentgridneobankapi.domaine.model.CreditApplication;
import io.agentgrid.agentgridneobankapi.domaine.model.Loan;
import io.agentgrid.agentgridneobankapi.domaine.model.LoanStatus;
import io.agentgrid.agentgridneobankapi.infrastructure.repository.CreditApplicationRepository;
import io.agentgrid.agentgridneobankapi.infrastructure.repository.LoanRepository;
import io.agentgrid.agentgridneobankapi.web.dto.ApplicationRequest;
import io.agentgrid.agentgridneobankapi.web.dto.ApplicationResponse;
import io.agentgrid.agentgridneobankapi.web.dto.DecisionRequest;
import io.agentgrid.agentgridneobankapi.web.dto.SimulateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreditService {
    private final CreditApplicationRepository applicationRepository;
    private final LoanRepository loanRepository;

    public ApplicationResponse simulate(SimulateRequest request) {
        BigDecimal dti = calculateDTI(request.monthlyCharges(), request.monthlyIncome());
        BigDecimal monthlyPayment = calculateMonthlyPayment(request.amount(), request.annualRate(), request.durationMonths());
        boolean preEligible = dti.compareTo(new BigDecimal("0.35")) <= 0;

        return new ApplicationResponse(
                null, null, request.amount(), request.durationMonths(), request.annualRate(),
                request.monthlyIncome(), request.monthlyCharges(), dti, preEligible, monthlyPayment,
                null, null, null
        );
    }

    @Transactional
    public ApplicationResponse createApplication(ApplicationRequest request) {
        BigDecimal dti = calculateDTI(request.monthlyCharges(), request.monthlyIncome());
        BigDecimal monthlyPayment = calculateMonthlyPayment(request.amount(), request.annualRate(), request.durationMonths());
        boolean preEligible = dti.compareTo(new BigDecimal("0.35")) <= 0;

        CreditApplication application = CreditApplication.builder()
                .clientId(request.clientId())
                .amount(request.amount())
                .durationMonths(request.durationMonths())
                .annualRate(request.annualRate())
                .monthlyIncome(request.monthlyIncome())
                .monthlyCharges(request.monthlyCharges())
                .dti(dti)
                .preEligible(preEligible)
                .monthlyPayment(monthlyPayment)
                .status(ApplicationStatus.SUBMITTED)
                .build();

        CreditApplication saved = applicationRepository.save(application);
        return mapToResponse(saved);
    }

    public Page<ApplicationResponse> listApplications(String clientId, Pageable pageable) {
        Page<CreditApplication> page = clientId != null
                ? applicationRepository.findByClientId(clientId, pageable)
                : applicationRepository.findAll(pageable);
        return page.map(this::mapToResponse);
    }

    public ApplicationResponse getApplication(UUID id) {
        return applicationRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
    }

    @Transactional
    public ApplicationResponse decide(UUID id, DecisionRequest request) {
        CreditApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new IllegalArgumentException("Decision already made or invalid status");
        }

        if (request.approved()) {
            application.setStatus(ApplicationStatus.APPROVED);

            // Create Loan
            Loan loan = Loan.builder()
                    .clientId(application.getClientId())
                    .applicationId(application.getId())
                    .principal(application.getAmount())
                    .annualRate(application.getAnnualRate())
                    .durationMonths(application.getDurationMonths())
                    .monthlyPayment(application.getMonthlyPayment())
                    .remainingBalance(application.getAmount())
                    .status(LoanStatus.ACTIVE)
                    .build();
            loanRepository.save(loan);
        } else {
            application.setStatus(ApplicationStatus.REJECTED);
            application.setRejectionReason(request.reason());
        }

        return mapToResponse(applicationRepository.save(application));
    }

    private BigDecimal calculateDTI(BigDecimal charges, BigDecimal income) {
        return charges.divide(income, 4, RoundingMode.HALF_UP);
    }

    /**
     * Standard Amortization Formula: M = P [ i(1 + i)^n ] / [ (1 + i)^n – 1]
     * i = periodic interest rate (annual rate / 12)
     */
    private BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal annualRate, int months) {
        BigDecimal periodicRate = annualRate.divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        BigDecimal onePlusI = BigDecimal.ONE.add(periodicRate);
        BigDecimal pow = onePlusI.pow(months, MathContext.DECIMAL128);

        BigDecimal numerator = principal.multiply(periodicRate).multiply(pow);
        BigDecimal denominator = pow.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private ApplicationResponse mapToResponse(CreditApplication entity) {
        return new ApplicationResponse(
                entity.getId(), entity.getClientId(), entity.getAmount(), entity.getDurationMonths(),
                entity.getAnnualRate(), entity.getMonthlyIncome(), entity.getMonthlyCharges(),
                entity.getDti(), entity.isPreEligible(), entity.getMonthlyPayment(),
                entity.getStatus(), entity.getRejectionReason(), entity.getCreatedAt()
        );
    }
}

