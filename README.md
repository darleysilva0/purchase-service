# Purchase Service

A Spring Boot REST API for storing purchase transactions and retrieving them with currency conversion using U.S. Treasury exchange rates.

## Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA
- H2 in-memory database
- Maven

## How to Run

```bash
mvn spring-boot:run
```

Application starts at:

```text
http://localhost:8080
```

H2 console:

```text
http://localhost:8080/h2-console
```

JDBC URL:

```text
jdbc:h2:mem:purchases
```

## API Endpoints

### Create purchase

**POST** `/api/purchases`

Request:

```json
{
  "description": "Headphones",
  "transactionDate": "2026-05-03",
  "purchaseAmountUsd": 120.00
}
```

Response:

```json
{
  "id": "uuid",
  "description": "Headphones",
  "transactionDate": "2026-05-03",
  "purchaseAmountUsd": 120.00
}
```

### Get purchase by id

**GET** `/api/purchases/{id}`

### Convert purchase currency

**GET** `/api/purchases/{id}/convert?currency=Brazil-Real`

Response includes:

- purchase id
- description
- transaction date
- original USD amount
- exchange rate
- converted amount

## Validation Rules

- description must not exceed 50 characters
- transaction date must be a valid date
- purchase amount must be positive
- converted values are rounded to two decimal places

## Testing

Run automated tests with:

```bash
mvn test
```

## Notes

Exchange rate lookup uses the U.S. Treasury Reporting Rates of Exchange API.

When converting, the application uses the most recent exchange rate that is less than or equal to the purchase date, within the previous 6 months.

During local development, outbound HTTPS requests to the Treasury API may fail depending on local Java truststore configuration (PKIX certificate validation). This is environment-specific and does not affect the application design.