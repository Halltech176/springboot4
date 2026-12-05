package com.learningspringboot4.ch12;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationService {

    private final Set<Long> processedEvents = ConcurrentHashMap.newKeySet();
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final MeterRegistry meterRegistry;

    public NotificationService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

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

    private void recordNotificationMetric(String outcome){
        meterRegistry.counter("employee.notification.count", "outcome", outcome).increment();
    }
}
