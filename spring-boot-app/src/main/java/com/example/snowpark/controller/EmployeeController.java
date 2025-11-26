package com.example.snowpark.controller;

import com.example.snowpark.model.Employee;
import com.example.snowpark.model.FhirBundle;
import com.example.snowpark.model.TraceRequest;
import com.example.snowpark.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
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

    @PostMapping(value = "/generate-fhir-bundle", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Mono<Void> streamFhirBundle(@Valid @RequestBody TraceRequest request, ServerHttpResponse response) {
        if (request.getTraceIds() == null || request.getTraceIds().isEmpty()) {
            response.setStatusCode(org.springframework.http.HttpStatus.BAD_REQUEST);
            return Mono.empty();
        }

        // Set content type to application/json for proper FHIR bundle response
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        // Stream the FHIR bundle
        return response.writeWith(employeeService.streamFhirBundle(request.getTraceIds()));
    }
    
    @Deprecated
    @PostMapping("/generate-fhir-bundle/deprecated")
    public Mono<ResponseEntity<FhirBundle>> generateFhirBundle(@Valid @RequestBody TraceRequest request) {
        return Mono.just(ResponseEntity.status(410) // 410 Gone
            .body(null));
    }
}
