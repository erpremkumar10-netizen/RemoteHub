package com.example.loan_system.service;
import com.example.loan_system.model.Agent;
import org.springframework.stereotype.Service;

import com.example.loan_system.repository.AgentRepository;

@Service
public class AgentService {

    private final AgentRepository agentRepository;

    public AgentService(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    // Simple logic: pick first available agent
    public Agent assignAgent() {
        return agentRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No agents available"));
    }

    public Agent getAgent(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
    }
}