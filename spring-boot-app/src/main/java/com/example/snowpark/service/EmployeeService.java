package com.example.snowpark.service;

import com.example.snowpark.model.Employee;
import com.example.snowpark.model.FhirBundle;
import com.example.snowpark.udf.SampleUDF;
import com.snowflake.snowpark_java.DataFrame;
import com.snowflake.snowpark_java.Row;
import com.snowflake.snowpark_java.SaveMode;
import com.snowflake.snowpark_java.Session;
import com.snowflake.snowpark_java.types.DataTypes;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

import static com.snowflake.snowpark_java.Functions.*;

@Service
public class EmployeeService {

    private final Session snowflakeSession;

    public EmployeeService(Session snowflakeSession) {
        this.snowflakeSession = snowflakeSession;
    }

    public Mono<FhirBundle> generateFhirBundle(List<String> traceIds) {
        return Mono.fromCallable(() -> {
            // Convert list of trace IDs to a comma-separated string with quotes for SQL IN clause
            String traceIdsString = traceIds.stream()
                    .map(id -> String.format("'%s'", id.replace("'", "''")))
                    .collect(Collectors.joining(","));

            // Query the Test_table for the given trace IDs
            DataFrame df = snowflakeSession.sql(
                String.format("SELECT * FROM Test_table WHERE trace_id IN (%s)", traceIdsString)
            );

            // Convert DataFrame rows to FHIR Bundle entries
            List<FhirBundle.Entry> entries = Arrays.stream(df.collect())
                    .map(row -> {
                        // Convert row to a map of column name to value
                        Map<String, Object> resource = new HashMap<>();
                        for (int i = 0; i < row.size(); i++) {
                            resource.put(df.schema().get(i).name(), row.get(i));
                        }
                        
                        // Create a unique ID for the resource
                        String resourceId = UUID.randomUUID().toString();
                        
                        return FhirBundle.Entry.builder()
                                .fullUrl(String.format("urn:uuid:%s", resourceId))
                                .resource(resource)
                                .build();
                    })
                    .collect(Collectors.toList());

            // Build the FHIR Bundle
            return FhirBundle.builder()
                    .resourceType("Bundle")
                    .type("searchset")
                    .entry(entries)
                    .build();
        }).onErrorResume(e -> {
            // Handle any errors
            e.printStackTrace();
            return Mono.error(new RuntimeException("Error generating FHIR bundle: " + e.getMessage()));
        });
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
