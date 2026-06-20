# UML Class Diagram

```mermaid
classDiagram
    class Stock {
        -String symbol
        -String companyName
        -double currentPrice
        -double previousClose
        +refreshPrice(Random)
        +getDailyChangePercent() double
    }
    class Market {
        -LinkedHashMap~String, Stock~ stocks
        +refreshPrices()
        +findStock(String) Stock
        +getTopGainer() Stock
        +getTopLoser() Stock
    }
    class User {
        -String username
        -double balance
        -Portfolio portfolio
        +credit(double)
        +debit(double)
    }
    class Portfolio {
        -LinkedHashMap~String, Holding~ holdings
        +buy(Stock, int)
        +sell(Stock, int)
        +getMarketValue(Market) double
        +getProfitLoss(Market) double
    }
    class Transaction {
        <<abstract>>
        -String symbol
        -int quantity
        -double price
        -LocalDateTime timestamp
        +getType() String*
    }
    class BuyTransaction { +getType() String }
    class SellTransaction { +getType() String }
    class TradingPlatform {
        -Market market
        -User user
        -List~Transaction~ transactions
        +buyStock(String, int) String
        +sellStock(String, int) String
    }
    class DataStore {
        +loadOrCreate(Market) TradingPlatform
        +save(TradingPlatform)
    }
    class TradingPlatformGUI

    Transaction <|-- BuyTransaction
    Transaction <|-- SellTransaction
    Market *-- Stock
    User *-- Portfolio
    TradingPlatform *-- Market
    TradingPlatform *-- User
    TradingPlatform o-- Transaction
    TradingPlatform --> DataStore
    TradingPlatformGUI --> TradingPlatform
```
