package io.agentgrid.agentgridneobankapi.domaine.services;

import io.agentgrid.agentgridneobankapi.domaine.model.Loan;
import io.agentgrid.agentgridneobankapi.domaine.model.LoanStatus;
import io.agentgrid.agentgridneobankapi.domaine.model.Payment;
import io.agentgrid.agentgridneobankapi.infrastrecture.repository.LoanRepository;
import io.agentgrid.agentgridneobankapi.infrastrecture.repository.PaymentRepository;
import io.agentgrid.agentgridneobankapi.web.dto.LoanResponse;
import io.agentgrid.agentgridneobankapi.web.dto.PaymentRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoanService {
    private final LoanRepository loanRepository;
    private final PaymentRepository paymentRepository;

    public Page<LoanResponse> listLoans(String clientId, Pageable pageable) {
        Page<Loan> page = clientId != null
                ? loanRepository.findByClientId(clientId, pageable)
                : loanRepository.findAll(pageable);
        return page.map(this::mapToResponse);
    }

    public LoanResponse getLoan(UUID id) {
        return loanRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));
    }

    @Transactional
    public void registerPayment(UUID loanId, PaymentRequest request) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));

        if (loan.getStatus() == LoanStatus.CLOSED) {
            throw new IllegalArgumentException("Loan is already closed");
        }

        Payment payment = Payment.builder()
                .loanId(loanId)
                .amount(request.amount())
                .paymentDate(request.paymentDate())
                .build();
        paymentRepository.save(payment);

        BigDecimal newBalance = loan.getRemainingBalance().subtract(request.amount());
        if (newBalance.compareTo(BigDecimal.ZERO) <= 0) {
            loan.setRemainingBalance(BigDecimal.ZERO);
            loan.setStatus(LoanStatus.CLOSED);
        } else {
            loan.setRemainingBalance(newBalance);
        }
        loanRepository.save(loan);
    }

    public List<Payment> getPayments(UUID loanId) {
        return paymentRepository.findByLoanId(loanId);
    }

    private LoanResponse mapToResponse(Loan entity) {
        return new LoanResponse(
                entity.getId(), entity.getClientId(), entity.getApplicationId(),
                entity.getPrincipal(), entity.getAnnualRate(), entity.getDurationMonths(),
                entity.getMonthlyPayment(), entity.getRemainingBalance(), entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}

