# Trading Portfolio API

A REST API for managing user-owned investment portfolios and recording trades. Built with Java 17 and Spring Boot, the application persists portfolio and trade data with JPA and PostgreSQL, and derives each portfolio's net positions from its trade history.

The project demonstrates a layered Spring application, authenticated resource access, relational persistence, request validation, and domain-level aggregation. It can retrieve cryptocurrency quotes from the companion Python market-data service to calculate current position values.

## Features

- **Portfolio management:** Create, list, retrieve, update, and delete portfolios.
- **Trade management:** Record, list, retrieve, update, and delete BUY and SELL trades associated with a portfolio.
- **Position aggregation:** Calculate net quantity by symbol from the selected portfolio's trades. BUY quantities are added and SELL quantities are subtracted; positions are calculated on request rather than stored separately.
- **Crypto valuation:** Fetch current cryptocurrency quotes from the market-data service and calculate each position's value in its quote currency.
- **User accounts and access control:** Persist users, encode passwords with BCrypt, and protect portfolio and trade endpoints with Spring Security. Portfolio and trade queries are scoped to the authenticated user.
- **Request validation:** Trade creation rejects blank symbols and non-positive quantities or prices.
- **Persistence and local deployment:** Use PostgreSQL for application data. Docker Compose starts the API and database together, with a named volume for database data.

## Technology

| Area | Technologies |
| --- | --- |
| Language and framework | Java 17, Spring Boot 3.5.15 |
| Web and security | Spring Web MVC, Spring Security |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL |
| Build and tests | Maven, JUnit 5, Spring Boot Test |
| Other dependencies | Jakarta Validation, Lombok, H2 (runtime), Spring Data Redis |

Spring Data Redis is currently a dependency only; the application does not yet use Redis-backed caching or session storage.

## API

All application endpoints require authentication under the current security configuration. Spring Security provides form login and HTTP Basic authentication. Users created through the user endpoint receive the `basic` authority; the admin sample endpoint requires the `admin` authority.

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/portfolios` | List portfolios owned by the signed-in user |
| `POST` | `/portfolios` | Create a portfolio |
| `GET` | `/portfolios/{id}` | Get an owned portfolio |
| `PUT` | `/portfolios/{id}` | Update an owned portfolio's name |
| `DELETE` | `/portfolios/{id}` | Delete an owned portfolio |
| `GET` | `/portfolios/{id}/positions` | Calculate net positions for an owned portfolio |
| `GET` | `/portfolios/{id}/positions/valuation` | Return net crypto positions with market prices and values |
| `GET` | `/trades` | List trades belonging to the signed-in user's portfolios |
| `POST` | `/trades` | Create a trade in an owned portfolio |
| `GET` | `/trades/{id}` | Get a trade belonging to the signed-in user |
| `PUT` | `/trades/{id}` | Update an owned trade's symbol, quantity, price, or side |
| `DELETE` | `/trades/{id}` | Delete an owned trade |
| `POST` | `/users/create` | Create a user with the `basic` authority |
| `GET` | `/users/home` | Basic-authority example endpoint |
| `GET` | `/users/basic` | Basic-authority example endpoint |
| `GET` | `/users/admin` | Admin-authority example endpoint |

`/users/create` accepts `username` and `password` request parameters. It is not public registration: the current security configuration requires authentication for application endpoints other than `/login`. User provisioning for a fresh deployment is not automated.

### Example requests

Create a portfolio:

```http
POST /portfolios
Content-Type: application/json

{
  "name": "Long-term investments"
}
```

Create a trade by including the ID of an existing portfolio owned by the authenticated user:

```http
POST /trades
Content-Type: application/json

{
  "portfolio": { "id": 1 },
  "symbol": "BTC-USD",
  "quantity": 0.5,
  "price": 60000,
  "side": "BUY"
}
```

Get positions with `GET /portfolios/1/positions`:

```json
[
  {
    "symbol": "BTC-USD",
    "quantity": 0.5
  }
]
```

For example, a trade symbol must use the crypto pair format expected by the market-data service, such as `BTC-USD`. Get current valuations with `GET /portfolios/1/positions/valuation`:

```json
[
  {
    "symbol": "BTC-USD",
    "quantity": 0.5,
    "marketPrice": 60000.0,
    "marketValue": 30000.0,
    "currency": "USD",
    "source": "kraken",
    "asOf": "2026-12-02T15:00:00+00:00"
  }
]
```

The existing positions endpoint remains unchanged. The valuation endpoint calls the market-data service once per distinct position; its current crypto quotes are cached for 30 seconds. Set `MARKET_DATA_SERVICE_BASE_URL` if the Python service is not running at `http://localhost:8000`.

## Architecture

The application separates HTTP handling, business operations, persistence, and domain data:

- **Controllers** expose portfolio, trade, and user endpoints.
- **Services** implement CRUD workflows, ownership checks, account creation, and position aggregation.
- **Repositories** use Spring Data JPA to access PostgreSQL-backed entities.
- **Domain model** includes `User`, `Portfolio`, and `Trade` entities, plus a `Position` response model derived from trades.

## Run Locally

### Docker Compose

With Docker and the Compose plugin installed, start PostgreSQL and the API from the repository root:

```powershell
docker compose up --build
```

The API listens on `http://localhost:8080`; PostgreSQL is exposed on port `5432`. Compose uses development credentials from `docker-compose.yml` and persists database files in the `postgres-data` volume. Do not reuse the sample credentials in a deployed environment.

The Compose stack does not start the Python market-data service. The portfolio container must be configured with `MARKET_DATA_SERVICE_BASE_URL` pointing to an address it can reach; `localhost:8000` inside the portfolio container is not the host machine.

Stop the containers with `Ctrl+C`, or run `docker compose down`. The named database volume is retained when stopping the stack.

### Run the application with a local PostgreSQL database

1. Install Java 17 and ensure PostgreSQL is running.
2. Configure the connection settings in `src/main/resources/application-local.properties` for your local database.
3. From the repository root, run:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

The API is available at `http://localhost:8080`.

To use crypto valuation locally, start the market-data service in a second terminal from the portfolio repository root:

```powershell
Set-Location ..\market-data-service
uv run market-data-service
```

The portfolio uses `http://localhost:8000` by default. Override `MARKET_DATA_SERVICE_BASE_URL` if you run the market-data service elsewhere.

## Build and Test

Run the test suite with the Maven wrapper:

```powershell
.\mvnw.cmd test
```

Or on macOS/Linux:

```bash
./mvnw test
```

The tests cover application startup, market-data response mapping, upstream quote errors, and position valuation calculations.

## Current Scope

Implemented: user accounts and authorization, portfolio and trade CRUD, ownership checks, PostgreSQL persistence, position aggregation, and per-position crypto valuation through the Python market-data service.

Not yet implemented: validation that every trade symbol is a supported crypto pair, public sign-up, Redis-backed features, cloud deployment, asynchronous/event-driven processing, and CI/CD automation. Trades intended for valuation must use a pair such as `BTC-USD`; existing arbitrary symbols remain accepted by the trade API but cannot be valued.

Trade prices, quantities, and position calculations use decimal arithmetic. For existing PostgreSQL databases, back up the database and apply `src/main/resources/db/manual/postgresql/001_trade_decimal_precision.sql` before deploying this change. The migration rounds existing floating-point values to 18 fractional digits; it cannot recover precision already lost by prior floating-point storage.