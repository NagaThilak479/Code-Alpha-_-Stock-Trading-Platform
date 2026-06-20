package com.trading.simulator;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Manages holdings and all portfolio valuation calculations. */
public class Portfolio {
    /** A holding retains quantity and the weighted average purchase price. */
    public static class Holding {
        private final String symbol;
        private int quantity;
        private double averagePurchasePrice;

        public Holding(String symbol, int quantity, double averagePurchasePrice) {
            this.symbol = symbol;
            this.quantity = quantity;
            this.averagePurchasePrice = averagePurchasePrice;
        }
        public String getSymbol() { return symbol; }
        public int getQuantity() { return quantity; }
        public double getAveragePurchasePrice() { return averagePurchasePrice; }
        private void addShares(int added, double price) {
            averagePurchasePrice = ((quantity * averagePurchasePrice) + (added * price)) / (quantity + added);
            quantity += added;
        }
        private void removeShares(int removed) { quantity -= removed; }
    }

    private final Map<String, Holding> holdings = new LinkedHashMap<>();

    public void buy(Stock stock, int quantity) {
        Holding holding = holdings.get(stock.getSymbol());
        if (holding == null) holdings.put(stock.getSymbol(), new Holding(stock.getSymbol(), quantity, stock.getCurrentPrice()));
        else holding.addShares(quantity, stock.getCurrentPrice());
    }

    public boolean sell(String symbol, int quantity) {
        Holding holding = holdings.get(symbol);
        if (holding == null || quantity <= 0 || holding.getQuantity() < quantity) return false;
        holding.removeShares(quantity);
        if (holding.getQuantity() == 0) holdings.remove(symbol);
        return true;
    }

    public int getQuantity(String symbol) {
        Holding holding = holdings.get(symbol);
        return holding == null ? 0 : holding.getQuantity();
    }
    public Collection<Holding> getHoldings() { return holdings.values(); }
    public void addLoadedHolding(String symbol, int quantity, double averagePrice) {
        if (quantity > 0) holdings.put(symbol, new Holding(symbol, quantity, averagePrice));
    }

    public double getMarketValue(Market market) {
        double total = 0;
        for (Holding h : holdings.values()) {
            Stock stock = market.findStock(h.getSymbol());
            if (stock != null) total += h.getQuantity() * stock.getCurrentPrice();
        }
        return total;
    }

    public double getCostBasis() {
        double total = 0;
        for (Holding h : holdings.values()) total += h.getQuantity() * h.getAveragePurchasePrice();
        return total;
    }
    public double getProfitLoss(Market market) { return getMarketValue(market) - getCostBasis(); }
    public double getDailyProfitLoss(Market market) {
        double total = 0;
        for (Holding h : holdings.values()) {
            Stock stock = market.findStock(h.getSymbol());
            if (stock != null) total += h.getQuantity() * stock.getCurrentPrice() * stock.getDailyChangePercent() / 100.0;
        }
        return total;
    }
}
