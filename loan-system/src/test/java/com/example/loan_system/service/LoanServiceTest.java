package com.example.loan_system.service;

import com.example.loan_system.dto.LoanRequest;
import com.example.loan_system.model.*;
import com.example.loan_system.repository.AgentRepository;
import com.example.loan_system.repository.LoanRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private AgentRepository agentRepository;

    @InjectMocks
    private LoanService loanService;

    //  Test 1: Create Loan Success
    @Test
    void shouldCreateLoanSuccessfully() {

        LoanRequest request = new LoanRequest();
        request.setCustomerName("John");
        request.setCustomerPhone("9999999999");
        request.setLoanAmount(50000.0);
        request.setLoanType(LoanType.PERSONAL);

        when(loanRepository.existsByCustomerPhoneAndLoanType(any(), any()))
                .thenReturn(false);

        when(loanRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Loan result = loanService.createLoan(request);

        assertNotNull(result);
        assertEquals(LoanStatus.APPLIED, result.getApplicationStatus());
    }

    // Test 2: Duplicate Loan
    @Test
    void shouldThrowExceptionWhenLoanExists() {

        LoanRequest request = new LoanRequest();
        request.setCustomerPhone("9999999999");
        request.setLoanType(LoanType.PERSONAL);

        when(loanRepository.existsByCustomerPhoneAndLoanType(any(), any()))
                .thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> loanService.createLoan(request));
    }

    //  Test 3: Status Count
    @Test
    void shouldReturnLoanStatusCount() {

        List<Object[]> mockData = List.of(
                new Object[]{"APPLIED", 5L},
                new Object[]{"APPROVED_BY_SYSTEM", 3L}
        );

        when(loanRepository.countLoansByStatus()).thenReturn(mockData);

        Map<String, Long> result = loanService.getLoanStatusCount();

        assertEquals(5L, result.get("APPLIED"));
        assertEquals(3L, result.get("APPROVED_BY_SYSTEM"));
    }
    //Test 4 
    @Test
void shouldThrowExceptionForInvalidStatus() {

    assertThrows(IllegalArgumentException.class, () -> {
        loanService.getLoansByStatus("INVALID", 0, 5);
    });
}
}