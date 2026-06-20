package com.trading.simulator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Owns market stocks and performs simulated price updates. */
public class Market {
    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random random = new Random();

    public void addStock(Stock stock) { stocks.put(stock.getSymbol(), stock); }
    public Stock findStock(String symbol) { return symbol == null ? null : stocks.get(symbol.toUpperCase()); }
    public Collection<Stock> getStocks() { return stocks.values(); }
    public List<Stock> getStocksSortedByPrice() {
        List<Stock> sorted = new ArrayList<>(stocks.values());
        sorted.sort(Comparator.comparingDouble(Stock::getCurrentPrice));
        return sorted;
    }
    public void refreshPrices() { for (Stock stock : stocks.values()) stock.refreshPrice(random); }
    public Stock getTopGainer() { return stocks.values().stream().max(Comparator.comparingDouble(Stock::getDailyChangePercent)).orElse(null); }
    public Stock getTopLoser() { return stocks.values().stream().min(Comparator.comparingDouble(Stock::getDailyChangePercent)).orElse(null); }
}
