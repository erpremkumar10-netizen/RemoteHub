package com.example.loan_system.service;

import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Override
    public void notifyCustomer(String message) {
        System.out.println("Mock Notification: " + message);
    }
}