package com.trading.simulator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/** Loads static stocks and persists the user, holdings, and trade history as CSV files. */
public class DataStore {
    private final Path storageDirectory;
    private static final String USER_FILE = "user.csv";
    private static final String HOLDINGS_FILE = "holdings.csv";
    private static final String TRANSACTIONS_FILE = "transactions.csv";

    public DataStore(String storageDirectory) { this.storageDirectory = Path.of(storageDirectory); }

    public Market loadMarket(String stockFile) {
        Market market = new Market();
        try {
            List<String> lines = Files.readAllLines(Path.of(stockFile), StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String[] columns = lines.get(i).split(",", -1);
                if (columns.length == 3) market.addStock(new Stock(columns[0].trim(), columns[1].trim(), Double.parseDouble(columns[2].trim())));
            }
        } catch (IOException | NumberFormatException exception) {
            System.err.println("Could not load stock dataset: " + exception.getMessage());
            addFallbackStocks(market);
        }
        return market;
    }

    /** Loads the last saved profile, or creates a useful demo account on first launch. */
    public TradingPlatform loadOrCreate(Market market) {
        try {
            Files.createDirectories(storageDirectory);
            Path userPath = storageDirectory.resolve(USER_FILE);
            if (!Files.exists(userPath)) return createDemoAccount(market);
            String[] userParts = Files.readString(userPath, StandardCharsets.UTF_8).trim().split(",");
            User user = new User(userParts[0], Double.parseDouble(userParts[1]));
            loadHoldings(user);
            TradingPlatform platform = new TradingPlatform(market, user);
            loadTransactions(platform);
            return platform;
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Could not load saved account: " + exception.getMessage());
            return createDemoAccount(market);
        }
    }

    /** Saves all mutable user state. It is called automatically when the GUI closes. */
    public void save(TradingPlatform platform) throws IOException {
        Files.createDirectories(storageDirectory);
        User user = platform.getUser();
        Files.writeString(storageDirectory.resolve(USER_FILE), user.getUsername() + "," + user.getBalance() + System.lineSeparator(), StandardCharsets.UTF_8);
        StringBuilder holdings = new StringBuilder("symbol,quantity,averagePurchasePrice\n");
        for (Portfolio.Holding holding : user.getPortfolio().getHoldings())
            holdings.append(holding.getSymbol()).append(',').append(holding.getQuantity()).append(',').append(holding.getAveragePurchasePrice()).append('\n');
        Files.writeString(storageDirectory.resolve(HOLDINGS_FILE), holdings.toString(), StandardCharsets.UTF_8);
        StringBuilder transactions = new StringBuilder("type,symbol,quantity,price,timestamp\n");
        for (Transaction transaction : platform.getTransactions())
            transactions.append(transaction.getType()).append(',').append(transaction.getSymbol()).append(',').append(transaction.getQuantity()).append(',')
                .append(transaction.getPrice()).append(',').append(transaction.getTimestamp()).append('\n');
        Files.writeString(storageDirectory.resolve(TRANSACTIONS_FILE), transactions.toString(), StandardCharsets.UTF_8);
    }

    private void loadHoldings(User user) throws IOException {
        Path path = storageDirectory.resolve(HOLDINGS_FILE);
        if (!Files.exists(path)) return;
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String[] c = lines.get(i).split(",");
            if (c.length == 3) user.getPortfolio().addLoadedHolding(c[0], Integer.parseInt(c[1]), Double.parseDouble(c[2]));
        }
    }

    private void loadTransactions(TradingPlatform platform) throws IOException {
        Path path = storageDirectory.resolve(TRANSACTIONS_FILE);
        if (!Files.exists(path)) return;
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String[] c = lines.get(i).split(",");
            if (c.length != 5) continue;
            Transaction transaction = "BUY".equals(c[0])
                ? new BuyTransaction(c[1], Integer.parseInt(c[2]), Double.parseDouble(c[3]), LocalDateTime.parse(c[4]))
                : new SellTransaction(c[1], Integer.parseInt(c[2]), Double.parseDouble(c[3]), LocalDateTime.parse(c[4]));
            platform.addLoadedTransaction(transaction);
        }
    }

    private TradingPlatform createDemoAccount(Market market) {
        // ₹100,000 initial balance; the demo then makes two sample purchases.
        User user = new User("demo_trader", 33_400.00);
        user.getPortfolio().addLoadedHolding("TCS", 12, 3800.00);
        user.getPortfolio().addLoadedHolding("INFY", 15, 1400.00);
        TradingPlatform platform = new TradingPlatform(market, user);
        platform.addLoadedTransaction(new BuyTransaction("TCS", 12, 3800.00, LocalDateTime.now().minusDays(3)));
        platform.addLoadedTransaction(new BuyTransaction("INFY", 15, 1400.00, LocalDateTime.now().minusDays(2)));
        return platform;
    }

    private void addFallbackStocks(Market market) {
        market.addStock(new Stock("TCS", "Tata Consultancy Services", 3950.00));
        market.addStock(new Stock("INFY", "Infosys Limited", 1450.00));
        market.addStock(new Stock("RELIANCE", "Reliance Industries", 2910.00));
    }
}
