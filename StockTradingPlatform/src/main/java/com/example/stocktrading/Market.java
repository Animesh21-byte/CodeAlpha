package com.example.stocktrading;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class Market {
    private final Map<String, Stock> stocks;
    private final Random random;

    public Market() {
        stocks = new LinkedHashMap<>();
        random = new Random();
        addStock(new Stock("AAPL", "Apple Inc.", 198.25, 196.80));
        addStock(new Stock("MSFT", "Microsoft Corp.", 442.10, 438.50));
        addStock(new Stock("GOOGL", "Alphabet Inc.", 176.70, 174.95));
        addStock(new Stock("AMZN", "Amazon.com Inc.", 183.35, 181.20));
        addStock(new Stock("TSLA", "Tesla Inc.", 184.90, 187.40));
        addStock(new Stock("NVDA", "NVIDIA Corp.", 121.80, 119.65));
    }

    public Collection<Stock> getStocks() {
        return stocks.values();
    }

    public Stock findStock(String symbol) {
        if (symbol == null) {
            return null;
        }
        return stocks.get(symbol.toUpperCase());
    }

    public void refreshPrices() {
        for (Stock stock : stocks.values()) {
            double movement = -0.035 + (random.nextDouble() * 0.07);
            double newPrice = stock.getPrice() * (1 + movement);
            stock.updatePrice(Math.max(1, roundMoney(newPrice)));
        }
    }

    private void addStock(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }

    private double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
