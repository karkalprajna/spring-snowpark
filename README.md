# Spring WebFlux with Snowpark

This is a Spring Boot WebFlux application that demonstrates integration with Snowflake using Snowpark for data operations.

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Snowflake account with appropriate permissions
- Employee table in your Snowflake database
- Employee_temp table in your Snowflake database (will be created if not exists)

## Setup

1. Clone the repository
2. Configure the Snowflake connection in `src/main/resources/application.yml` or set the following environment variables:
   - `SNOWFLAKE_URL`: Your Snowflake account URL
   - `SNOWFLAKE_USER`: Your Snowflake username
   - `SNOWFLAKE_PASSWORD`: Your Snowflake password
   - `SNOWFLAKE_WAREHOUSE`: Your Snowflake warehouse (default: COMPUTE_WH)
   - `SNOWFLAKE_DATABASE`: Your Snowflake database
   - `SNOWFLAKE_SCHEMA`: Your Snowflake schema (default: PUBLIC)

## Database Setup

Make sure you have the following tables in your Snowflake database:

```sql
create database EMPLOYEES;
use database EMPLOYEES;
select current_schema(); --PUBLIC

drop table if exists employees;
CREATE TABLE employees (
    emp_no      INT             NOT NULL,
    birth_date  DATE            NOT NULL,
    first_name  VARCHAR(14)     NOT NULL,
    last_name   VARCHAR(16)     NOT NULL,
    gender      VARCHAR(10)     NOT NULL,    
    hire_date   DATE            NOT NULL,
    PRIMARY KEY (emp_no)
);
drop table if exists employees_temp;
CREATE TABLE employees_temp (
    emp_no      INT             ,
    birth_date  DATE            ,
    first_name  VARCHAR(14)     ,
    last_name   VARCHAR(16)    ,
    gender      VARCHAR(10)     ,    
    hire_date   DATE            
   
);

select * from EMPLOYEES.PUBLIC.employees;
select * from EMPLOYEES.PUBLIC.employees_temp;

insert into employees (emp_no,birth_date,first_name,last_name,gender,hire_date) values (110022,'07/14/1985','Manzoor','Ali','M','02/01/2017');
insert into employees (emp_no,birth_date,first_name,last_name,gender,hire_date) values (10001,'06/19/1990','Eva','Wadson','F','08/01/2019');    
```

## Running the Application

1. Build the application:
   ```bash
   mvn clean install
   ```

2. Run the application:
   ```bash
   mvn spring-boot:run
   ```
## Add the below configuration while running the application
click on modify options and select VM arguments and add the below configuration 
--add-opens=java.base/java.nio=ALL-UNNAMED
![img.png](img.png)
## API Endpoint

- `GET /api/employees/transfer?id={employeeId}`: Fetches employee data by ID and copies it to the employee_temp table

## Example Request

```bash
curl "http://localhost:8080/api/employees/transfer?id=1"
```

## Response

```json
[
  {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com",
    "department": "Engineering",
    "salary": 85000.0
  }
]
```
