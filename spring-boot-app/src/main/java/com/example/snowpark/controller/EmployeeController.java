package com.example.snowpark.controller;

import com.example.snowpark.model.Employee;
import com.example.snowpark.model.FhirBundle;
import com.example.snowpark.model.TraceRequest;
import com.example.snowpark.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/transfer")
    public Mono<ResponseEntity<List<Employee>>> transferEmployeeData(@RequestParam("id") int employeeId) {
        return employeeService.getAndCopyEmployeeData(employeeId)
                .map(employees -> {
                    if (employees.isEmpty()) {
                        return ResponseEntity.notFound().build();
                    }
                    return ResponseEntity.ok(employees);
                });
    }

    @PostMapping("/generate-fhir-bundle")
    public Mono<ResponseEntity<FhirBundle>> generateFhirBundle(@Valid @RequestBody TraceRequest request) {
        if (request.getTraceIds() == null || request.getTraceIds().isEmpty()) {
            return Mono.just(ResponseEntity.badRequest().build());
        }
        
        return employeeService.generateFhirBundle(request.getTraceIds())
                .map(ResponseEntity::ok)
                .onErrorResume(e -> {
                    e.printStackTrace();
                    return Mono.just(ResponseEntity.internalServerError().build());
                });
    }
}
