# Purchase Service

A Spring Boot REST API for storing purchase transactions and retrieving them with currency conversion using U.S. Treasury exchange rates.

## Tech Stack

- Java 17+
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

The currency conversion endpoint integrates with the U.S. Treasury Rates of Exchange API.

In some local environments, HTTPS requests may fail due to JVM certificate validation (`PKIX path building failed`). This is an environment-specific SSL truststore issue rather than an application logic issue.

The conversion flow, exchange-rate selection rule, and error handling are implemented in the application. If SSL validation blocks execution locally, the application may not complete the external API call until the local Java truststore is properly configured.
