# Drools Microservice

A Spring Boot microservice that integrates with Drools for business rule processing, supporting both DRL files and Excel-based decision tables.

## Features

- **DRL Rules Processing**: Process business rules written in Drools Rule Language
- **Excel Decision Tables**: Upload and process Excel files as decision tables
- **REST APIs**: Complete REST API for rule processing
- **Loan Evaluation**: Sample implementation for loan approval decisions
- **Custom Rule Processing**: Support for custom rule groups and dynamic rule processing
- **Excel Data Reading**: Read and process structured data from Excel files

## Technologies Used

- **Spring Boot 3.2.1**
- **Drools 8.44.0.Final**
- **Apache POI 5.2.4** (for Excel processing)
- **Java 17**
- **Maven**

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/drools/
│   │       ├── config/
│   │       │   └── DroolsConfig.java          # Drools configuration
│   │       ├── controller/
│   │       │   ├── DroolsController.java      # DRL rules REST endpoints
│   │       │   └── ExcelDecisionController.java # Excel decision REST endpoints
│   │       ├── model/
│   │       │   ├── Person.java                # Domain model
│   │       │   └── DecisionResponse.java      # Response model
│   │       ├── service/
│   │       │   ├── DroolsService.java         # DRL processing service
│   │       │   └── ExcelDecisionService.java  # Excel processing service
│   │       └── DroolsMicroserviceApplication.java
│   └── resources/
│       ├── rules/
│       │   ├── loan-evaluation.drl            # Loan approval rules
│       │   └── business-rules.drl             # General business rules
│       ├── decision-tables/
│       │   └── loan-decision-table.csv        # Sample decision table
│       └── application.yml                    # Application configuration
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. **Clone and navigate to the project directory**

2. **Build the project**:
   ```bash
   mvn clean compile
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **The application will start on**: `http://localhost:8080/api/v1`

## API Endpoints

### Drools DRL Rules

#### Evaluate Loan Application
```http
POST /api/v1/drools/loan/evaluate
Content-Type: application/json

{
    "name": "John Doe",
    "age": 30,
    "income": 75000.0
}
```

**Response**:
```json
{
    "approved": true,
    "reason": "Approved - Good credit score with sufficient income",
    "decisionType": "DRL_RULES",
    "timestamp": "2026-01-14T10:30:00",
    "processedData": {
        "name": "John Doe",
        "age": 30,
        "income": 75000.0,
        "creditScore": "GOOD",
        "approved": true,
        "reason": "Approved - Good credit score with sufficient income"
    }
}
```

#### Process Custom Rules
```http
POST /api/v1/drools/custom/process?ruleName=customer-segmentation
Content-Type: application/json

{
    "name": "Jane Smith",
    "age": 28,
    "income": 95000.0
}
```

### Excel Decision Tables

#### Evaluate with Excel Decision Table
```http
POST /api/v1/excel/decision/evaluate
Content-Type: multipart/form-data

file: [Excel file]
name: "John Doe"
age: 35
income: 80000
```

#### Read Excel Data
```http
POST /api/v1/excel/read
Content-Type: multipart/form-data

file: [Excel file]
```

**Response**:
```json
{
    "headers": ["Name", "Age", "Income", "Department"],
    "data": [
        {
            "Name": "John Doe",
            "Age": 30.0,
            "Income": 75000.0,
            "Department": "Engineering"
        }
    ],
    "totalRows": 1
}
```

### Health Check
```http
GET /api/v1/drools/health
GET /api/v1/excel/health
```

## Business Rules Examples

### Loan Evaluation Rules

The system includes comprehensive loan evaluation rules:

1. **Credit Score Determination**:
   - Excellent: Income > 80K, Age 25-65
   - Good: Income 50K-80K, Age 21-70
   - Fair: Income 30K-50K, Age ≥ 18
   - Poor: Income ≤ 30K or Age < 18 or > 70

2. **Loan Approval Logic**:
   - Excellent credit: Automatically approved
   - Good credit with high income: Approved
   - Good credit with lower income: Conditionally approved
   - Fair credit: Under review
   - Poor credit: Rejected

3. **Age Restrictions**:
   - Must be between 18-75 years old

### Excel Decision Tables

You can create Excel decision tables with the following structure:

| RuleTable | LoanDecisionTable |
|-----------|-------------------|
| CONDITION | CONDITION | CONDITION | ACTION | ACTION | ACTION |
| age       | income    | creditScore | approved | reason |
| > $1      | > $2      | $3        | $4     | $5     |
| 25        | 50000     | FAIR      | true   | Approved - Fair credit with adequate income |

## Testing

Run the tests:
```bash
mvn test
```

## Sample Requests

### Using curl

**Loan Evaluation**:
```bash
curl -X POST http://localhost:8080/api/v1/drools/loan/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Johnson",
    "age": 32,
    "income": 85000.0
  }'
```

**Excel Decision**:
```bash
curl -X POST http://localhost:8080/api/v1/excel/decision/evaluate \
  -F "file=@decision-table.xls" \
  -F "name=Bob Wilson" \
  -F "age=45" \
  -F "income=95000"
```

## Customization

### Adding New Rules

1. Create new `.drl` files in `src/main/resources/rules/`
2. Define your domain objects in the `model` package
3. The rules will be automatically loaded by the DroolsConfig

### Adding New Decision Tables

1. Create Excel files with proper decision table format
2. Place them in `src/main/resources/decision-tables/`
3. Use the Excel endpoints to process them dynamically

### Custom Domain Models

1. Create new model classes in the `model` package
2. Update the service classes to handle the new models
3. Add corresponding REST endpoints

## Configuration

Key configuration in `application.yml`:

```yaml
server:
  port: 8080
  servlet:
    context-path: /api/v1

logging:
  level:
    com.example.drools: DEBUG
    org.drools: INFO
```

## Error Handling

The application includes comprehensive error handling:
- Validation errors for invalid input
- Drools compilation errors
- Excel processing errors
- Generic exception handling with proper HTTP status codes

## Production Considerations

1. **Performance**: Consider rule session pooling for high-throughput scenarios
2. **Security**: Add authentication and authorization as needed
3. **Monitoring**: Use Spring Boot Actuator endpoints for monitoring
4. **Logging**: Configure appropriate logging levels for production
5. **Caching**: Consider caching compiled rule bases for better performance

## Contributing

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Submit a pull request

## License

This project is licensed under the MIT License.