# Customer Rewards API

A simple Spring Boot service for calculating customer reward points from recent transactions.

## What it does

- Provides a REST API for single-customer and all-customer reward summaries.
- Uses H2 in-memory storage with seed data loaded from `src/main/resources/data.sql`.
- Only counts transactions from the past 3 months.
- Returns monthly totals plus a total reward score.

## How points are calculated

- 1 point per dollar over $50
- 2 points per dollar over $100
- The first $50 does not earn points

Examples:
- $75 -> 25 points
- $120 -> 90 points

## API endpoints

- `GET http://localhost:8080/rewards/getRewardsByCustomer/{customerId}`
- `GET http://localhost:8080/rewards/getAllCustomers`

### Example: single customer

`GET http://localhost:8080/rewards/getRewardsByCustomer/1

```json
{
  "customerId": 1,
  "customerName": "Ankit",
  "monthlyRewards": [
     { "month": "MARCH", "points": 90.0 },
    { "month": "APRIL", "points": 90.0 },
    { "month": "MAY", "points": 115.0 }
  ],
  "totalPoints": 295.0
}
```

### Example: all customers

`GET http://localhost:8080/rewards/getAllCustomers`

```json
[
  {
    "customerId": 1,
    "customerName": "Ankit",
    "monthlyRewards": [
      { "month": "MARCH", "points": 90.0 },
      { "month": "APRIL", "points": 90.0 },
      { "month": "MAY", "points": 115.0 }
    ],
    "totalPoints": 295.0
  },
  {
    "customerId": 2,
    "customerName": "Mohit",
    "monthlyRewards": [
      { "month": "APRIL", "points": 50.0 },
      { "month": "JUNE", "points": 250.0 }
    ],
    "totalPoints": 300.0
  }
]
```

### Example: error response

`GET http://localhost:8080/rewards/getRewardsByCustomer/999`

```json
{
  "timestamp": "2026-06-11T12:34:56.789",
  "status": 404,
  "error": "Not Found",
  "message": "Customer not found with id: 999"
}
```

`GET http://localhost:8080/rewards/getRewardsByCustomer/c`

```json
{
    "timestamp": "2026-06-11T19:10:12.8373729",
    "status": 400,
    "error": "Bad Request",
    "message": "Invalid customer id: c"
}
```

## Project layout

- `src/main/java/com/calculator/rewards`
  - `RewardApiApplication.java` — application entry point
  - `controller/RewardController.java` — REST API handlers
  - `service/RewardService.java` and `serviceImpl/RewardServiceImpl.java` — business logic
  - `repository/*` — JPA access for customers and transactions
  - `entity/*` — JPA entities for customers and transactions
  - `dto/*` — response and error payloads
  - `exception/*` — custom exception handling
  - `util/RewardUtil.java` — points calculation helper

- `src/main/resources`
  - `application.properties` — runtime and database settings
  - `data.sql` — demo data for customers and transactions

## Run it locally

From the project folder:

```bash
mvn spring-boot:run
```

Or package the jar first:

```bash
mvn clean package
java -jar target/reward-point-0.0.1-SNAPSHOT.jar
```

Then open `http://localhost:8080`.

## Notes

- Data is reset on every restart because H2 is in-memory.
- One seeded transaction is older than 90 days, so it is excluded from rewards.
- This is a small example focused on clean API design and straightforward point calculation.
