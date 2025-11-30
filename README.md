# Candle Aggregation Service

## Project Overview
This project implements a high-performance, real-time candle aggregation service.
It aggregates bid/ask updates into candlestick data across multiple time intervals (e.g., 1 minute, 5 minutes) and stores completed candles in a database.
The service also exposes a REST API for retrieving historical candle data.

**Key features:**
- Real-time candle aggregation per symbol and interval.
- Thread-safe handling of active candles using virtual threads.
- Persistent storage of completed candles in a relational database.
- REST API to query historical candle data.
- Validation and error handling for API requests.

---

## Assumptions and Trade-offs
- **Data Source:** Market updates are provided by a simulated event generator ('MarketDataEventSimulator') that produces random bid/ask events for multiple symbols. This allows testing and demonstration of the aggregation service without connecting to a live market feed. The architecture supports plugging in a real ingestion service in place of the simulator if needed.
- **Intervals:** Predefined intervals (1m, 5m, etc.) are supported; adding new intervals is straightforward.
- **Database Choice:** Any relational database compatible with Spring Data JPA can be used. Primary key is a combination of 'symbol', 'interval', and 'timestamp'.
- **Concurrency:** Virtual threads are used for candle completion tasks to allow non-blocking, scalable processing.
- **Latency vs. Simplicity:** A single virtual thread is used for completion to simplify scheduling; this could be scaled to multiple threads for extremely high-frequency updates.

---
## Docker Compose

The project includes a `docker-compose.yml` file for easy PostgreSQL setup:

### Services Included:
- **PostgreSQL 15**: Database server
  - Container name: `spring-candles-pg`
  - Port: `5433`
  - Database: `candles`
  - Username/Password: `postgres/postgres`

### Docker Commands:
```bash
# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# View logs
docker-compose logs postgres

# Restart database
docker-compose restart postgres
```

## Build and Test

### Building the Application
```bash
# Clean and compile
mvn clean compile

# Package the application
mvn clean package

# Skip tests during packaging
mvn clean package -DskipTests
```


## Running the Project

### Prerequisites
- Java 21+
- Maven 3.8+
- PostgreSQL (or any supported relational database)

### Setup
1. Configure your database connection in application.yml
2. Run the application: mvn spring-boot:run

### Running Tests
The project includes both unit tests and integration tests.
- 
- Unit Tests

**Unit tests cover**:
-Candle aggregation service logic
-Candle completion service logic
-Candle history fetch service logic
-REST API validation
-Controller behavior with mocked services

```bash
# Run all unit tests (excludes integration tests)
mvn test

# Run specific unit test class
mvn test -Dtest=CandleAggregationServiceTest
```

- Integration Tests
  Integration tests run with an in-memory database (H2) and test the full flow from repository to REST API.
```bash
  # Run only integration tests
 mvn failsafe:integration-test

```

## API Endpoints
GET /history – Fetch candle history.

**Query Parameters:**
- symbol (required): e.g., BTC-USD
- interval (required): e.g., 1m
- from (required): UNIX timestamp (seconds)
- to (required): UNIX timestamp (seconds)

**Responses**:
200 OK – returns candle history.
400 Bad Request – for validation errors.
404 Not Found – if no candles exist for the requested input params.

---

## Notes on Bonus Features

Virtual Thread Executor: Enables non-blocking aggregation for multiple symbols without creating excessive OS threads.
Graceful Shutdown: On application shutdown, all active candles are completed and persisted.
Validation & Exception Handling: REST API validates input parameters and returns meaningful error responses.
Extensibility: Adding new intervals or symbols is straightforward. Candle calculation logic is decoupled from ingestion.