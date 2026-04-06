package com.example.loan_system.controller;

import com.example.loan_system.dto.LoanRequest;
import com.example.loan_system.model.Loan;
import com.example.loan_system.service.LoanService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<Loan> createLoan(@Valid @RequestBody LoanRequest request) {

        log.info("Creating loan for customer: {}", request.getCustomerName());

        Loan loan = loanService.createLoan(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(loan);}

        @GetMapping("/status-count")
        public ResponseEntity<Map<String, Long>> getStatusCount() {
        return ResponseEntity.ok(loanService.getLoanStatusCount());
        }

        @GetMapping("/customers/top")
        public ResponseEntity<List<Map<String, Object>>> getTopCustomers() {
        return ResponseEntity.ok(loanService.getTopCustomers());
        }

        @GetMapping
public ResponseEntity<Page<Loan>> getLoans(
        @RequestParam String status,
        @RequestParam int page,
        @RequestParam int size) {

    return ResponseEntity.ok(
            loanService.getLoansByStatus(status, page, size)
    );
}
}