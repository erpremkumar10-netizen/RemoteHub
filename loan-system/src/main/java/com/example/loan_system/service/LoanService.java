package com.example.loan_system.service;

import com.example.loan_system.dto.LoanRequest;
import com.example.loan_system.model.*;
import com.example.loan_system.repository.AgentRepository;
import com.example.loan_system.repository.LoanRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final AgentRepository agentRepository = null;

    public Loan createLoan(LoanRequest request) {

    boolean exists = loanRepository.existsByCustomerPhoneAndLoanType(
        request.getCustomerPhone(),
        request.getLoanType()
    );

    if (exists) {
        throw new IllegalStateException("Loan already exists for this customer and type");
    }

    // proceed to save
     Loan loan = Loan.builder()
                .customerName(request.getCustomerName())
                .customerPhone(request.getCustomerPhone())
                .loanAmount(request.getLoanAmount())
                .loanType(request.getLoanType())
                .applicationStatus(LoanStatus.APPLIED)
                .createdAt(LocalDateTime.now())
                .build();

        return loanRepository.save(loan);
    }

    public Map<String, Long> getLoanStatusCount() {
    List<Object[]> results = loanRepository.countLoansByStatus();

    Map<String, Long> map = new HashMap<>();

    for (Object[] row : results) {
        map.put(row[0].toString(), (Long) row[1]);
    }

    return map;
}
        public List<Map<String, Object>> getTopCustomers() {
            Pageable topThree = PageRequest.of(0, 3);

            List<Object[]> results = loanRepository.findTopCustomers(
            List.of(LoanStatus.APPROVED_BY_SYSTEM),
            topThree);

            List<Map<String, Object>> response = new ArrayList<>();

            for (Object[] row : results) {
                Map<String, Object> map = new HashMap<>();
                map.put("customerName", row[0]);
                map.put("approvedLoans", row[1]);
                response.add(map);
            }

            return response;
        }
            public Page<Loan> getLoansByStatus(String status, int page, int size) {
            LoanStatus loanStatus;
            try {
            loanStatus = LoanStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid loan status: " + status);
            }
            Pageable pageable = PageRequest.of(page, size);
            return loanRepository.findByApplicationStatusIn(
            List.of(loanStatus),
            pageable
            );
        }
public void assignLoanToAgent(Long loanId, Long agentId) {

    Loan loan = loanRepository.findById(loanId)
        .orElseThrow(() -> new RuntimeException("Loan not found"));

    Agent agent = agentRepository.findById(agentId)
        .orElseThrow(() -> new RuntimeException("Agent not found"));

    loan.setAssignedAgent(agent);

    loanRepository.save(loan);
}
}