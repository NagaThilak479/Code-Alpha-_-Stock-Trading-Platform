package com.trading.simulator;

import java.time.LocalDateTime;

/** Polymorphic transaction subtype representing a purchase. */
public class BuyTransaction extends Transaction {
    public BuyTransaction(String symbol, int quantity, double price, LocalDateTime timestamp) {
        super(symbol, quantity, price, timestamp);
    }
    @Override public String getType() { return "BUY"; }
}
