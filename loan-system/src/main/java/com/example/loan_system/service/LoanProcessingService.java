package com.example.loan_system.service;
import java.util.Random;
import com.example.loan_system.model.Agent;
    import lombok.extern.slf4j.Slf4j;
import java.util.List;
import org.springframework.stereotype.Service;
import com.example.loan_system.model.Loan;
import com.example.loan_system.model.LoanStatus;
import com.example.loan_system.repository.AgentRepository;
import com.example.loan_system.repository.LoanRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanProcessingService {

    private final LoanRepository loanRepository;
    private final AgentRepository agentRepository;

    @Transactional
    public void processLoans() {
        // MOVE your entire logic here
        
    log.info("🔥 processLoans started");
    Random random = new Random();

    List<Loan> loans = loanRepository
            .findTop10ByApplicationStatus(LoanStatus.APPLIED);

    log.info("Loans fetched: {}", loans.size());
    for (Loan loan : loans) {

        log.info("Loans fetched: {}", loans.size());

    int updated = loanRepository.claimLoan(loan.getLoanId());
    if (updated == 0) continue;
    log.info("Claim result: {}", updated);

    try {
        Thread.sleep(2000 + random.nextInt(3000));

        // ✅ ALWAYS FETCH FRESH ENTITY
        Loan freshLoan = loanRepository.findById(loan.getLoanId())
                .orElseThrow();

        double amount = freshLoan.getLoanAmount();
        log.info("Loan amount: {}", amount);

        if (amount < 50000) {
            freshLoan.setApplicationStatus(LoanStatus.APPROVED_BY_SYSTEM);

        } else if (amount < 100000) {
            log.info("Assigning agent...");
            freshLoan.setApplicationStatus(LoanStatus.UNDER_REVIEW);

            Agent agent = agentRepository.findById(1L)
                    .orElseThrow(() -> new RuntimeException("Agent not found"));

            freshLoan.setAssignedAgent(agent);

        } else {
            freshLoan.setApplicationStatus(LoanStatus.REJECTED_BY_SYSTEM);
        }

        loanRepository.save(freshLoan);
        log.info("✅ Loan updated successfully");

    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.error("❌ ERROR processing loan", e);
    }
    }
}
}