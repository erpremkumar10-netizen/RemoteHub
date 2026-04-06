package com.example.loan_system.worker;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.loan_system.model.Loan;
import com.example.loan_system.model.LoanStatus;
import com.example.loan_system.model.Agent;
import com.example.loan_system.repository.AgentRepository;
import com.example.loan_system.repository.LoanRepository;
import com.example.loan_system.service.LoanProcessingService;
import com.example.loan_system.service.NotificationService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@RequiredArgsConstructor
@Slf4j
@Component
public class LoanProcessor {

    @Autowired
    private final LoanProcessingService loanProcessingService;

    private final LoanRepository loanRepository;
    private final NotificationService notificationService;
    private final ExecutorService executorService;
    private final AgentRepository agentRepository;


    //  Scheduler ONLY triggers threads
    @Scheduled(fixedDelay = 5000)
    public void triggerProcessing() {
        for (int i = 0; i < 5; i++) {
            executorService.submit(() -> loanProcessingService.processLoans());
        }
    }
}