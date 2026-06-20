package com.trading.simulator;

import java.util.Random;

/** Represents one listed company in the simulated market. */
public class Stock {
    private final String symbol;
    private final String companyName;
    private double currentPrice;
    private double previousClose;

    public Stock(String symbol, String companyName, double currentPrice) {
        this.symbol = symbol.toUpperCase();
        this.companyName = companyName;
        this.currentPrice = currentPrice;
        this.previousClose = currentPrice;
    }

    public String getSymbol() { return symbol; }
    public String getCompanyName() { return companyName; }
    public double getCurrentPrice() { return currentPrice; }
    public double getPreviousClose() { return previousClose; }

    /** Changes price by a modest random percentage to imitate market movement. */
    public void refreshPrice(Random random) {
        previousClose = currentPrice;
        double percentageMove = -2.5 + random.nextDouble() * 5.0;
        currentPrice = Math.max(1.0, round(currentPrice * (1 + percentageMove / 100)));
    }

    public double getDailyChangePercent() {
        return previousClose == 0 ? 0 : ((currentPrice - previousClose) / previousClose) * 100;
    }

    private double round(double value) { return Math.round(value * 100.0) / 100.0; }
}
