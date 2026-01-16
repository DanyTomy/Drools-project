# Excel Decision Table Format Guide

## Structure

Excel decision tables for Drools should follow this structure:

### Row 1: RuleTable Declaration
```
RuleTable <TableName>
```

### Row 2: Rule Template Types
```
CONDITION | CONDITION | CONDITION | ACTION | ACTION
```

### Row 3: Empty (used for spacing)
```
(empty cells)
```

### Row 4: Field Names
```
age | income | creditScore | approved | reason
```

### Row 5: Pattern Templates  
```
> $1 | > $2 | $3 | $4 | $5
```

### Row 6+: Data Rows
```
25 | 50000 | FAIR | true | Approved - Fair credit
30 | 80000 | GOOD | true | Approved - Good credit  
18 | 20000 | POOR | false | Rejected - Poor credit
```

## Column Types

- **CONDITION**: Defines conditions to match against facts
- **ACTION**: Defines actions to execute when conditions match
- **PRIORITY**: Sets rule priority (optional)
- **DURATION**: Sets rule duration (optional)
- **TIMER**: Sets rule timer (optional)

## Variable Placeholders

- `$1, $2, $3...` - Replaced with values from data rows
- Variables can be used in both conditions and actions

## Example Decision Table

| A | B | C | D | E | F |
|---|---|---|---|---|---|
| RuleTable | LoanApproval | | | | |
| CONDITION | CONDITION | CONDITION | ACTION | ACTION | ACTION |
| | | | | | |
| age | income | creditScore | approved | reason | priority |
| > $1 | > $2 | == "$3" | $4 | "$5" | $6 |
| 18 | 30000 | POOR | false | Rejected - Poor credit | 1 |
| 25 | 50000 | FAIR | true | Approved conditionally | 2 |
| 30 | 75000 | GOOD | true | Approved - Good credit | 3 |
| 25 | 100000 | EXCELLENT | true | Approved - Excellent | 4 |

## Tips

1. Keep the table format consistent
2. Use quotes for string values in templates  
3. Test with simple data first
4. Validate generated DRL before deployment
5. Consider rule priority for complex scenarios

## Supported Excel Formats

- `.xls` (Excel 97-2003)
- `.xlsx` (Excel 2007+)

The service will automatically convert Excel tables to DRL format for processing.