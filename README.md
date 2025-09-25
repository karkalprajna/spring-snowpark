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
CREATE TABLE IF NOT EXISTS employee (
    id INTEGER,
    name STRING,
    email STRING,
    department STRING,
    salary FLOAT
);

CREATE TABLE IF NOT EXISTS employee_temp (
    id INTEGER,
    name STRING,
    email STRING,
    department STRING,
    salary FLOAT
);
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
