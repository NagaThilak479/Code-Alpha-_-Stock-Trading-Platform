package com.trading.simulator;

import java.time.LocalDateTime;

/** Polymorphic transaction subtype representing a sale. */
public class SellTransaction extends Transaction {
    public SellTransaction(String symbol, int quantity, double price, LocalDateTime timestamp) {
        super(symbol, quantity, price, timestamp);
    }
    @Override public String getType() { return "SELL"; }
}
