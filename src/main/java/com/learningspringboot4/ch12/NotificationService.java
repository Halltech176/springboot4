package com.learningspringboot4.ch12;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationService {

    private final Set<Long> processedEvents = ConcurrentHashMap.newKeySet();

    @KafkaListener(topics = "employee-events", groupId = "notification-group")
    public void handleEmployeeCreated(EmployeeCreatedEvent event){
        if(processedEvents.contains(event.employeeId())){
            System.out.println("Skipping Duplicate event");
            return;
        }
        sendNotification(event);
        processedEvents.add(event.employeeId());
    }

    private void sendNotification(EmployeeCreatedEvent event){
        if(event.email() == null || event.email().isBlank()){
            throw new IllegalStateException("Employee email is missing");
        }
        if(Math.random() < 0.5){
            throw new IllegalStateException("Temporary SMTP Server Failure");
        }
        System.out.println("Sending Notification to: " + event.email());
    }
}
