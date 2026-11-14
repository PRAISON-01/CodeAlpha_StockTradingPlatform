# CodeAlpha — Stock Trading Platform

A simulated stock trading platform built in Java 17 with a layered OOP architecture, file-based persistence, and an interactive CLI.

---

## Features

- Register and login with username and password (SHA-256 hashed)
- View live simulated market data for 10 stocks
- Buy and sell stocks with real-time price execution
- Track portfolio performance with unrealised P&L per holding
- Full transaction history per user
- Refresh market prices at any time (random ±5% simulation)
- All data persisted to CSV files between sessions

---

## Architecture

```
cli/
  Main.java            Entry point
  AppContext.java       Wires all dependencies (composition root)
  ConsoleUI.java        All user interaction and display

service/
  UserService          Register, login, profile
  MarketService        Market data display and price simulation
  TradingService       Buy and sell operations
  PortfolioService     Portfolio view with P&L

  impl/                One implementation class per interface

repository/
  UserRepository
  StockRepository
  PortfolioRepository
  TransactionRepository

  impl/                File-based implementations using Java NIO

model/                 Pure POJOs: User, Stock, PortfolioEntry, Transaction
dto/
  request/             RegisterUserRequest, LoginRequest, TradeRequest
  response/            UserResponse, StockResponse, TradeResponse,
                       PortfolioEntryResponse, TransactionResponse

exception/             InsufficientFundsException, InsufficientSharesException,
                       StockNotFoundException, InvalidQuantityException,
                       UserNotFoundException, UserAlreadyExistsException,
                       AuthenticationException, PersistenceException

util/                  PasswordUtil (SHA-256), IdGenerator (UUID)
```

---

## Setup

**Requirements:** Java 17+, Maven 3.6+

```bash
# Clone or open the project, then from the project root:
mvn package

# Run the application
java -jar target/stock-trading-platform.jar
```

The `data/` directory is created automatically on first run. `data/stocks.csv` is pre-seeded with 10 stocks (AAPL, MSFT, GOOGL, AMZN, TSLA, NVDA, META, NFLX, JPM, BAC).

---

## Running Tests

```bash
mvn test
```

61 tests covering:
- Repository layer: file I/O, CRUD operations, malformed record handling
- Service layer: all business rules, failure cases, state integrity after failed trades

---

## Usage

After launching, you will see the auth menu:

```
1. Login
2. Register
0. Exit
```

After authenticating, the main menu gives access to:

```
1. View Market          — shows all stocks with price and % change
2. Buy Stock            — enter ticker and quantity
3. Sell Stock           — enter ticker and quantity
4. My Portfolio         — holdings with current value and P&L
5. Transaction History  — all your past trades
6. Refresh Market Prices — simulates a new price tick
0. Logout
```

---

## Data Files

All data is stored as CSV under `data/`:

| File                | Contents                        |
|---------------------|---------------------------------|
| `stocks.csv`        | Ticker, company, price, opening |
| `users.csv`         | ID, username, password hash, balance |
| `portfolio.csv`     | User ID, ticker, quantity, avg cost |
| `transactions.csv`  | Full transaction records         |

---

## Design Decisions

**Models are plain POJOs.** All validation and business logic lives in the service layer, keeping models reusable and simple.

**DTOs separate the API boundary.** `request/` DTOs carry input from the CLI to services. `response/` DTOs carry output back. Neither layer touches model internals directly in the other's context.

**Repository abstractions.** Services depend on interfaces, not file implementations. This makes the service tests fast and independent of I/O — the tests use in-memory fakes.

**Transaction integrity.** The buy and sell operations validate all conditions before modifying any state, so a failure never leaves the user's balance or portfolio in a partial state.
