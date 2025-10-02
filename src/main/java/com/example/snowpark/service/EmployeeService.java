package com.example.snowpark.service;

import com.example.snowpark.model.Employee;
import com.example.snowpark.udf.SampleUDF;
import com.snowflake.snowpark_java.DataFrame;
import com.snowflake.snowpark_java.Row;
import com.snowflake.snowpark_java.SaveMode;
import com.snowflake.snowpark_java.Session;
import com.snowflake.snowpark_java.types.DataTypes;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

import static com.snowflake.snowpark_java.Functions.*;

@Service
public class EmployeeService {

    private final Session snowflakeSession;

    public EmployeeService(Session snowflakeSession) {
        this.snowflakeSession = snowflakeSession;
    }

    public Mono<List<Employee>> getAndCopyEmployeeData(int employeeId) {
        return Mono.fromCallable(() -> {
            // Fetch employee data
            DataFrame employeeDf = snowflakeSession.table("EMPLOYEES.PUBLIC.employees")
                    .filter(col("emp_no").equal_to(lit(employeeId)))
                    .select(col("emp_no"),col("birth_date"),col("first_name"),col("last_name"),col("gender"),col("hire_date"));

            // Register the UDF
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
