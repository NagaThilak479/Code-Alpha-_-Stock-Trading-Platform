package com.trading.simulator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Abstract base class for an immutable completed trade. */
public abstract class Transaction {
    private final String symbol;
    private final int quantity;
    private final double price;
    private final LocalDateTime timestamp;

    protected Transaction(String symbol, int quantity, double price, LocalDateTime timestamp) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = timestamp;
    }
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getTotal() { return quantity * price; }
    public String getFormattedTimestamp() { return timestamp.format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")); }
    public abstract String getType();
}
