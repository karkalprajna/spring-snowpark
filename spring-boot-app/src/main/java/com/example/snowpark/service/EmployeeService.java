package com.example.snowpark.service;

import com.example.snowpark.model.Employee;
import com.example.snowpark.model.FhirBundle;
import com.example.snowpark.udf.SampleUDF;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.snowflake.snowpark_java.DataFrame;
import com.snowflake.snowpark_java.Row;
import com.snowflake.snowpark_java.SaveMode;
import com.snowflake.snowpark_java.Session;
import com.snowflake.snowpark_java.types.DataTypes;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import static com.snowflake.snowpark_java.Functions.*;

@Service
public class EmployeeService {
    private static final String BUNDLE_HEADER = "{\"resourceType\":\"Bundle\",\"type\":\"searchset\",\"entry\":[";
    private static final String BUNDLE_FOOTER = "]}";
    private static final String ENTRY_SEPARATOR = ",";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final Session snowflakeSession;

    public EmployeeService(Session snowflakeSession) {
        this.snowflakeSession = snowflakeSession;
    }

    /**
     * Streams FHIR bundle entries as a Flux of DataBuffers
     * @param traceIds List of trace IDs to include in the bundle
     * @return Flux of DataBuffers containing the streaming FHIR bundle
     */
    public Flux<DataBuffer> streamFhirBundle(List<String> traceIds) {
        return Flux.using(
            // Resource supplier - create the DataFrame
            () -> {
                String traceIdsString = traceIds.stream()
                        .map(id -> String.format("'%s'", id.replace("'", "''")))
                        .collect(Collectors.joining(","));
                return snowflakeSession.sql(
                    String.format("SELECT * FROM Test_table WHERE trace_id IN (%s)", traceIdsString)
                );
            },
            // Transformer - convert DataFrame to Flux<DataBuffer>
            df -> {
                // Convert DataFrame to Flux of rows
                Flux<Row> rowFlux = Flux.fromIterable(Arrays.asList(df.collect()));
                
                // Create header
                DataBufferFactory bufferFactory = new DefaultDataBufferFactory();
                DataBuffer headerBuffer = bufferFactory.wrap(BUNDLE_HEADER.getBytes(StandardCharsets.UTF_8));
                
                // Process rows and convert to FHIR entries
                Flux<DataBuffer> entriesFlux = rowFlux.flatMap(row -> {
                    try {
                        // Convert row to a map
                        Map<String, Object> resource = new HashMap<>();
                        for (int i = 0; i < row.size(); i++) {
                            resource.put(df.schema().get(i).name(), row.get(i));
                        }
                        
                        // Create entry
                        FhirBundle.Entry entry = FhirBundle.Entry.builder()
                                .fullUrl(String.format("urn:uuid:%s", UUID.randomUUID().toString()))
                                .resource(resource)
                                .build();
                        
                        // Convert to JSON
                        String entryJson = objectMapper.writeValueAsString(entry);
                        return Flux.just(bufferFactory.wrap((entryJson + ENTRY_SEPARATOR).getBytes(StandardCharsets.UTF_8)));
                    } catch (Exception e) {
                        return Flux.error(e);
                    }
                });
                
                // Create footer
                DataBuffer footerBuffer = bufferFactory.wrap(BUNDLE_FOOTER.getBytes(StandardCharsets.UTF_8));
                
                // Combine header, entries, and footer
                return Flux.concat(
                    Flux.just(headerBuffer),
                    entriesFlux,
                    Flux.just(footerBuffer)
                );
            },
            // Cleanup - close resources if needed
            df -> {}
        ).onErrorResume(e -> {
            e.printStackTrace();
            return Flux.error(new RuntimeException("Error streaming FHIR bundle: " + e.getMessage()));
        });
    }
    
    @Deprecated
    public Mono<FhirBundle> generateFhirBundle(List<String> traceIds) {
        return Mono.error(new UnsupportedOperationException("This method is deprecated. Use streamFhirBundle instead for better memory efficiency."));
    
    }

    public Mono<List<Employee>> getAndCopyEmployeeData(int employeeId) {
        return Mono.fromCallable(() -> {
            // Fetch employee data
            DataFrame employeeDf = snowflakeSession.table("EMPLOYEES.PUBLIC.employees")
                    .filter(col("emp_no").equal_to(lit(employeeId)))
                    .select(col("emp_no"),col("birth_date"),col("first_name"),col("last_name"),col("gender"),col("hire_date"));

            // Register the UDF using a JavaUDF instance
            snowflakeSession.udf().registerTemporary(
                "sample_udf",
                new SampleUDF(),
                DataTypes.StringType
            );

            // Add a new column with UDF result and write to the table
            DataFrame resultDf = employeeDf.withColumn("udf_output", callUDF("sample_udf"));
            resultDf.write().mode(SaveMode.Append).saveAsTable("employees_temp");

            Row[] collectRow = resultDf.collect();
            List<Employee> employeeList = Arrays.stream(collectRow).map(row -> Employee.builder()
                    .empNo(row.getInt(0))
                    .birthDate(row.getDate(1))
                    .firstName(row.getString(2))
                    .lastName(row.getString(3))
                    .gender(row.getString(4))
                    .hireDate(row.getDate(5))
                    .build()
            ).toList();

            // Convert to Employee objects
            /*List<Employee> employees = employeeDf.collect().stream()
                    .map(this::mapRowToEmployee)
                    .collect(Collectors.toList());

            if (!employees.isEmpty()) {
                // Insert into employee_temp table
                for (Employee employee : employees) {
                    snowflakeSession.sql("INSERT INTO employee_temp (id, name, email, department, salary) " +
                                    "VALUES (?, ?, ?, ?, ?)",
                            employee.getId(),
                            employee.getName(),
                            employee.getEmail(),
                            employee.getDepartment(),
                            employee.getSalary()
                    ).collect();
                }
            }*/

            return employeeList;
        });
    }

    /*private Employee mapRowToEmployee(Row row) {
        Employee employee = new Employee();
        employee.setId(row.getInt(0));
        employee.setName(row.getString(1));
        employee.setEmail(row.getString(2));
        employee.setDepartment(row.getString(3));
        employee.setSalary(row.getDouble(4));
        return employee;
    }*/
}
