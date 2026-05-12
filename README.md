# Customer Rewards Program API
A Spring Boot RESTful API that calculates reward points for customers based on their purchase transactions.
## Rewards Calculation Rules
- **2 points** for every dollar spent **over $100** in each transaction
- **1 point** for every dollar spent **between $50 and $100** in each transaction
### Example
A $120 purchase earns: 2 × $20 + 1 × $50 = **90 points**
## Technology Stack
- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 In-Memory Database
- Maven
- JUnit 5 & Mockito
## Project Structure
src/
├── main/java/com/retailer/rewards/
│ ├── RewardsApplication.java # Application entry point
│ ├── controller/ # REST controllers
│ ├── service/ # Business logic
│ ├── repository/ # Data access layer
│ ├── model/ # JPA entities
│ ├── dto/ # Data transfer objects
│ ├── exception/ # Custom exceptions & handlers
│ └── config/ # Configuration & data initialization
└── test/java/com/retailer/rewards/
├── service/ # Unit tests for services
├── controller/ # Controller tests
└── integration/ # Integration tests

## API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/rewards` | Get rewards for all customers |
| GET | `/api/rewards?months=N` | Get rewards for last N months |
| GET | `/api/rewards/customer/{id}` | Get rewards for specific customer |
| GET | `/api/rewards/calculate?amount=N` | Calculate points for an amount |
## Running the Application
```bash
# Clone the repository
git clone <repository-url>
cd rewards-program
# Build the project
mvn clean install
# Run the application
mvn spring-boot:run
The application starts at http://localhost:8080
Running Tests
# Run all tests
mvn test
# Run with coverage report
mvn test jacoco:report
Sample API Responses
Get All Rewards
GET /api/rewards
{
  "startDate": "2024-01-01",
  "endDate": "2024-03-31",
  "customerRewards": [
    {
      "customerId": 1,
      "customerName": "John Smith",
      "monthlyRewards": [
        {"month": "January", "year": 2024, "points": 90, "transactionCount": 2},
        {"month": "February", "year": 2024, "points": 250, "transactionCount": 2}
      ],
      "totalPoints": 340
    }
  ]
}
Get Customer Rewards
GET /api/rewards/customer/1
{
  "customerId": 1,
  "customerName": "John Smith",
  "monthlyRewards": [...],
  "totalPoints": 340
}
H2 Console
Access the H2 database console at: http://localhost:8080/h2-console
•	JDBC URL: jdbc:h2:mem:rewardsdb
•	Username: sa
•	Password: (empty)
Design Decisions
1.	Dynamic Date Handling: Months are not hardcoded; the API accepts a months parameter to specify the lookback period.
2.	BigDecimal for Money: Used BigDecimal for transaction amounts to avoid floating-point precision issues.
3.	Points Truncation: Decimal cents are truncated (not rounded) when calculating points.
4.	Comprehensive Error Handling: Global exception handler provides consistent error responses.
5.	Sample Data: DataInitializer populates the database with realistic test data on startup.
