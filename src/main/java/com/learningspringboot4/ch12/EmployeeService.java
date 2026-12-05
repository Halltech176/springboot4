package com.learningspringboot4.ch12;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmployeeService {
    private EmployeeRepository employeeRepository;
    private MeterRegistry meterRegistry;
    private final ObservationRegistry observationRegistry;

    private final KafkaTemplate<String, EmployeeCreatedEvent> kafkaTemplate;

    public EmployeeService(EmployeeRepository employeeRepository, KafkaTemplate<String, EmployeeCreatedEvent> kafkaTemplate, MeterRegistry meterRegistry, ObservationRegistry observationRegistry){
        this.employeeRepository = employeeRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.meterRegistry = meterRegistry;
        this.observationRegistry = observationRegistry;
    }

    public Employee createEmployee(Employee employee){

        String role = roleForMetrics(employee);
        return Observation.createNotStarted("employee-create", observationRegistry)
                .contextualName("create employee")
                .lowCardinalityKeyValue("employee.role", role)
                .observe(() -> Timer
                        .builder("employee.create.time")
                        .description("Time taken to create an employee")
                        .tag("role", role)
                        .register(meterRegistry)
                        .record(() -> createEmployeeAndPublishEvent(employee, role)));
    }

    private Employee createEmployeeAndPublishEvent(Employee employee, String role) {
        Employee saved = employeeRepository.save(employee);
        meterRegistry.counter("employee.created.count",
                "role", role).increment();
        EmployeeCreatedEvent employeeCreatedEvent = new EmployeeCreatedEvent(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                LocalDateTime.now()
        );
        kafkaTemplate.send("employee-events", saved.getId().toString(), employeeCreatedEvent);
        return saved;
    }

    private String roleForMetrics(Employee employee) {
        String role = employee.getRole();
        if (role == null || role.isBlank()) {
            return "unknown";
        }
        return role.trim();
    }
}
