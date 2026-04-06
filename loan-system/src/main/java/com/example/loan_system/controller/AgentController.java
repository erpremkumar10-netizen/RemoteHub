package com.example.loan_system.controller;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.loan_system.model.Agent;
import com.example.loan_system.model.Loan;
import com.example.loan_system.model.LoanStatus;
import com.example.loan_system.repository.AgentRepository;
import com.example.loan_system.repository.LoanRepository;
import com.example.loan_system.service.AgentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
@Slf4j
public class AgentController {


    private final LoanRepository loanRepository;
    private final AgentService agentService;
    private final AgentRepository agentRepository;

    @PutMapping("/{agentId}/loans/{loanId}/decision")
    public ResponseEntity<?> decideLoan(
            @PathVariable Long agentId,
            @PathVariable Long loanId,
            @RequestBody Map<String, String> request
    ) {
        Agent agent = agentRepository.findById(agentId)
        .orElseThrow(() -> new RuntimeException("Agent not found"));

        String decision = request.get("decision");

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        Agent assignedAgent = loan.getAssignedAgent();

            if (assignedAgent == null || agent == null || 
            !java.util.Objects.equals(assignedAgent.getId(), agent.getId())) {
            throw new RuntimeException("Loan not assigned to this agent");
        }

        if ("APPROVE".equalsIgnoreCase(decision)) {
            loan.setApplicationStatus(LoanStatus.APPROVED_BY_AGENT);
        } else {
            loan.setApplicationStatus(LoanStatus.REJECTED_BY_AGENT);
        }

        loanRepository.save(loan);

        log.info("Agent {} decided {} for loan {}", agentId, decision, loanId);

        return ResponseEntity.ok("Decision recorded");
    }
}