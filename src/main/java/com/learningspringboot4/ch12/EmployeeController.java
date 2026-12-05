package com.learningspringboot4.ch12;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmployeeController {

    private EmployeeService service;
    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping("/employees")
    public ResponseEntity<Employee> create(@RequestBody Employee employee){
        log.info("Recieved Request to create employee with role {}", roleForLog(employee));
        Employee saved = service.createEmployee(employee);
        log.info("Returning created employee {}", saved.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    private Throwable roleForLog(Employee employee) {
        return null;
    }

}
