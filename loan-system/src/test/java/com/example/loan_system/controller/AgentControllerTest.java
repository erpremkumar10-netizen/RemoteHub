package com.example.loan_system.controller;

import com.example.loan_system.model.*;
import com.example.loan_system.repository.AgentRepository;
import com.example.loan_system.repository.LoanRepository;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AgentControllerTest {

    private final LoanRepository loanRepository = mock(LoanRepository.class);
    private final AgentRepository agentRepository = mock(AgentRepository.class);

    private final AgentController controller =
            new AgentController(loanRepository, null, agentRepository);

    @Test
    void shouldApproveLoan() {

        Loan loan = new Loan();
        loan.setLoanId(1L);
        loan.setApplicationStatus(LoanStatus.UNDER_REVIEW);

        Agent agent = new Agent();
        agent.setId(10L);

        loan.setAssignedAgent(agent);

        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
        when(agentRepository.findById(10L)).thenReturn(Optional.of(agent));

        ResponseEntity<?> response = controller.decideLoan(
                10L,
                1L,
                Map.of("decision", "APPROVE")
        );

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(LoanStatus.APPROVED_BY_AGENT, loan.getApplicationStatus());
    }
}