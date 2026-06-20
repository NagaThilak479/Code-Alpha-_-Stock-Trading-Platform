# Stock Trading Platform Simulator

A self-contained Java Swing application that simulates a stock market with virtual money. It provides price fluctuations, buying and selling, a portfolio, transaction history, CSV persistence, and market dashboards. It uses only the Java Standard Library (JDK 17+).

## Project structure

```
StockTradingPlatformSimulator/
├── data/stocks.csv                    # Sample market dataset
├── storage/                           # Created automatically; saved user data
├── src/
│   └── com/trading/simulator/
│       ├── Main.java
│       ├── Stock.java
│       ├── User.java
│       ├── Portfolio.java
│       ├── Transaction.java
│       ├── BuyTransaction.java
│       ├── SellTransaction.java
│       ├── Market.java
│       ├── DataStore.java
│       ├── TradingPlatform.java
│       └── TradingPlatformGUI.java
├── UML-Class-Diagram.md
└── outputs/stock-platform-mockup.png
```

## Run in VS Code

1. Install JDK 17 or newer and the **Extension Pack for Java**.
2. Open the `StockTradingPlatformSimulator` folder in VS Code.
3. Run the `Main` class, or open the integrated PowerShell terminal and use:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java -cp out com.trading.simulator.Main
```

## Run in IntelliJ IDEA

1. Select **Open** and choose `StockTradingPlatformSimulator`.
2. Set the project SDK to JDK 17+.
3. Mark `src` as a **Sources Root** if IntelliJ does not recognize it.
4. Run `com.trading.simulator.Main`. Set the working directory to the project folder so `data/stocks.csv` is available.

## OOP design

- **Encapsulation:** fields are private and modified through focused methods such as `User.debit()` and `Portfolio.buy()`.
- **Composition:** a `User` owns a `Portfolio`; `Market` owns its `Stock` objects; `TradingPlatform` coordinates them.
- **Inheritance and polymorphism:** `BuyTransaction` and `SellTransaction` extend the abstract `Transaction` type. The application keeps them together in a `List<Transaction>` and calls shared methods polymorphically.
- **Single responsibility:** market pricing, persistence, portfolio calculation, UI presentation, and trade validation each live in a dedicated class.

## Portfolio calculations

For each holding:

```
market value = quantity × current market price
cost basis   = quantity × average purchase price
profit/loss  = market value − cost basis
```

Portfolio value is the sum of each holding's market value. Net worth equals available cash plus portfolio value. Daily P/L uses the daily percentage change reported by the simulated market: `market value × daily change / 100`.

## Persistence and sample data

The first launch seeds the `demo_trader` account with ₹100,000 in virtual funds and two example purchases. Data is then saved automatically in `storage/` when the window closes and reloaded at the next startup. The application uses CSV files for the user, holdings, and transactions; no database setup is needed.

## Features included

- Search market stocks by symbol/company and sort table columns (including price)
- Price refresh with safe random fluctuations, dashboard market summary, top gainer and top loser
- Validated buys and sells with transaction confirmation
- Holdings, average cost, market value, P/L, total portfolio value, cash, and net worth
- Transaction table, daily P/L report, and a saved transaction history

The simulator is educational only and does not use live market data or provide investment advice.
