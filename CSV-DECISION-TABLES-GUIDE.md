# CSV Decision Tables Implementation Guide

## Overview
This implementation uses Drools CSV decision tables to define business rules for loan processing. The rules are organized into three separate CSV files, each handling a specific aspect of the loan evaluation process.

## CSV Decision Table Structure

### 1. Credit Score Assignment (`credit-score-assignment.csv`)
**Purpose**: Assigns credit scores based on age and income when not provided

**Columns**:
- `age`: Age condition (e.g., `< 30`, `>= 30`)
- `income`: Income condition (e.g., `>= 100000`)
- `setCreditScore`: Action to set credit score (EXCELLENT, GOOD, FAIR, POOR)
- `setReason`: Action to set reason for the credit score assignment

**Logic**:
- Young high earners (< 30, >= $100K) → EXCELLENT
- Adult high earners (>= 30, >= $150K) → EXCELLENT
- Various combinations for GOOD and FAIR ratings
- Low income (< $30K) → POOR

### 2. Loan Approval Decision (`loan-approval-decision.csv`)
**Purpose**: Determines loan approval based on age, income, and credit score

**Columns**:
- `age`: Age condition
- `income`: Income condition
- `creditScore`: Credit score condition
- `setApproved`: Action to set approval status (true/false)
- `setReason`: Action to set approval/rejection reason

**Logic**:
- Multiple approval criteria based on age, income, and credit combinations
- Rejection criteria for poor credit, low income, or young age with insufficient income
- Default rejection case for applications that don't meet any approval criteria

### 3. Interest Rate Decision (`interest-rate-decision.csv`)
**Purpose**: Assigns interest rates for approved loans

**Columns**:
- `age`: Age condition
- `income`: Income condition  
- `creditScore`: Credit score condition
- `setInterestRate`: Action to set interest rate percentage
- `setReason`: Action to set reason for the interest rate

**Logic**:
- Premium rates (2.5-2.75%) for high income with excellent credit
- Excellent rates (3.25-3.5%) for good income with excellent credit
- Good rates (4.25-4.5%) for decent income with good credit
- Standard rates (5.75-6.0%) for fair credit
- High risk rate (8.5%) for poor credit
- Senior discount (3.75%) for seniors with good credit
- Default rate (7.5%) as fallback

## Processing Flow

### Sequential Processing
The `DroolsService` processes each applicant through three sequential stages:

1. **Credit Score Assignment** (if not provided)
   - Creates a new KieSession
   - Inserts the Person object
   - Fires all rules to assign credit score
   - Disposes the session

2. **Loan Approval Determination**
   - Creates a new KieSession
   - Inserts the Person object (now with credit score)
   - Fires all rules to determine approval
   - Disposes the session

3. **Interest Rate Assignment** (if approved)
   - Creates a new KieSession
   - Inserts the Person object (approved with credit score)
   - Fires all rules to assign interest rate
   - Disposes the session

### Why Sequential Processing?
- **Isolation**: Each stage operates independently with its own session
- **Data Flow**: Each stage builds upon the previous stage's results
- **Clarity**: Clear separation of concerns for different business rules
- **Debugging**: Easier to trace and debug each decision stage

## Configuration

### DroolsConfig.java
The configuration loads all CSV decision tables:
```java
kieFileSystem.write(ResourceFactory.newClassPathResource("decision-tables/credit-score-assignment.csv"));
kieFileSystem.write(ResourceFactory.newClassPathResource("decision-tables/loan-approval-decision.csv"));
kieFileSystem.write(ResourceFactory.newClassPathResource("decision-tables/interest-rate-decision.csv"));
```

### Person Object Integration
The CSV rules work directly with the Person object properties:
- **Input Properties**: `age`, `income`, `creditScore`
- **Output Properties**: `approved`, `reason`, `interestRate`, `creditScore`

## Testing

### Test Cases Provided
The `csv-decision-test-requests.http` file contains comprehensive test cases:

1. **Young High Income**: Tests premium rate assignment
2. **Adult Medium Income**: Tests standard approval and rates
3. **Young Low Income**: Tests rejection criteria
4. **Senior Citizen**: Tests senior discount rates
5. **Predefined Credit Score**: Tests when credit score is already provided
6. **High Income Adult**: Tests excellent rate assignment

### Expected Behavior
- Credit scores are assigned automatically if not provided
- Approval decisions consider multiple factors
- Interest rates are assigned only for approved applications
- Each decision includes a descriptive reason

## Advantages of CSV Decision Tables

1. **Business User Friendly**: Non-technical users can modify rules
2. **Version Control**: CSV files can be tracked in git
3. **Performance**: Compiled into optimized rule engines
4. **Maintainability**: Rules are externalized from code
5. **Flexibility**: Easy to add new conditions and actions
6. **Testing**: Rules can be tested independently

## File Locations
```
src/main/resources/decision-tables/
├── credit-score-assignment.csv
├── loan-approval-decision.csv
├── interest-rate-decision.csv
└── validation2.csv (legacy)
```

## Usage Example
```bash
curl -X POST http://localhost:8080/drools/loan/evaluate \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "age": 28,
    "income": 120000
  }'
```

**Expected Response**:
```json
{
  "approved": true,
  "reason": "Approved - Young high earner with excellent credit",
  "processType": "CSV_DECISION_TABLE",
  "processedData": {
    "name": "John Doe",
    "age": 28,
    "income": 120000,
    "creditScore": "EXCELLENT",
    "approved": true,
    "reason": "Approved - Young high earner with excellent credit",
    "interestRate": 3.25
  }
}
```