package com.trading.simulator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Application service: validates and completes simulated stock trades. */
public class TradingPlatform {
    private final Market market;
    private final User user;
    private final List<Transaction> transactions = new ArrayList<>();

    public TradingPlatform(Market market, User user) {
        this.market = market;
        this.user = user;
    }
    public Market getMarket() { return market; }
    public User getUser() { return user; }
    public List<Transaction> getTransactions() { return Collections.unmodifiableList(transactions); }
    public void addLoadedTransaction(Transaction transaction) { transactions.add(transaction); }

    /** Executes a validated purchase at the current simulated market price. */
    public String buyStock(String symbol, int quantity) {
        Stock stock = market.findStock(symbol);
        if (stock == null) return "Stock symbol not found.";
        if (quantity <= 0) return "Enter a quantity greater than zero.";
        double total = stock.getCurrentPrice() * quantity;
        if (!user.debit(total)) return "Insufficient balance. Required: " + Money.format(total) + ".";
        user.getPortfolio().buy(stock, quantity);
        transactions.add(new BuyTransaction(stock.getSymbol(), quantity, stock.getCurrentPrice(), LocalDateTime.now()));
        return "BUY confirmed: " + quantity + " shares of " + stock.getSymbol() + " for " + Money.format(total) + ".";
    }

    /** Executes a validated sale using the current market price. */
    public String sellStock(String symbol, int quantity) {
        Stock stock = market.findStock(symbol);
        if (stock == null) return "Stock symbol not found.";
        if (quantity <= 0) return "Enter a quantity greater than zero.";
        if (!user.getPortfolio().sell(stock.getSymbol(), quantity))
            return "Insufficient shares. You own " + user.getPortfolio().getQuantity(stock.getSymbol()) + " shares of " + stock.getSymbol() + ".";
        double total = stock.getCurrentPrice() * quantity;
        user.credit(total);
        transactions.add(new SellTransaction(stock.getSymbol(), quantity, stock.getCurrentPrice(), LocalDateTime.now()));
        return "SELL confirmed: " + quantity + " shares of " + stock.getSymbol() + " for " + Money.format(total) + ".";
    }
    public double getNetWorth() { return user.getBalance() + user.getPortfolio().getMarketValue(market); }
}
