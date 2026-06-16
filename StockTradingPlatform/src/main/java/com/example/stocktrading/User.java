package com.example.stocktrading;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class User {
    private final String name;
    private double cashBalance;
    private final Map<String, Holding> holdings;
    private final List<Transaction> transactions;
    private final List<PortfolioSnapshot> performanceHistory;

    public User(String name, double cashBalance) {
        this.name = name;
        this.cashBalance = cashBalance;
        this.holdings = new LinkedHashMap<>();
        this.transactions = new ArrayList<>();
        this.performanceHistory = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public Collection<Holding> getHoldings() {
        return Collections.unmodifiableCollection(holdings.values());
    }

    public Holding getHolding(String symbol) {
        return holdings.get(symbol);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public List<PortfolioSnapshot> getPerformanceHistory() {
        return Collections.unmodifiableList(performanceHistory);
    }

    public void buy(Stock stock, int quantity) {
        double totalCost = stock.getPrice() * quantity;
        if (totalCost > cashBalance) {
            throw new IllegalArgumentException("Not enough cash for this purchase.");
        }

        Holding holding = holdings.get(stock.getSymbol());
        if (holding == null) {
            holdings.put(stock.getSymbol(), new Holding(stock.getSymbol(), quantity, stock.getPrice()));
        } else {
            holding.buy(quantity, stock.getPrice());
        }

        cashBalance -= totalCost;
        transactions.add(new Transaction(LocalDateTime.now(), TransactionType.BUY,
                stock.getSymbol(), quantity, stock.getPrice()));
    }

    public void sell(Stock stock, int quantity) {
        Holding holding = holdings.get(stock.getSymbol());
        if (holding == null || holding.getQuantity() < quantity) {
            throw new IllegalArgumentException("Not enough shares to sell.");
        }

        holding.sell(quantity);
        if (holding.getQuantity() == 0) {
            holdings.remove(stock.getSymbol());
        }

        cashBalance += stock.getPrice() * quantity;
        transactions.add(new Transaction(LocalDateTime.now(), TransactionType.SELL,
                stock.getSymbol(), quantity, stock.getPrice()));
    }

    public double getPortfolioValue(Market market) {
        double value = cashBalance;
        for (Holding holding : holdings.values()) {
            Stock stock = market.findStock(holding.getSymbol());
            if (stock != null) {
                value += holding.getMarketValue(stock.getPrice());
            }
        }
        return value;
    }

    public void recordSnapshot(Market market) {
        performanceHistory.add(new PortfolioSnapshot(LocalDateTime.now(), getPortfolioValue(market)));
    }

    public void restoreHolding(Holding holding) {
        holdings.put(holding.getSymbol(), holding);
    }

    public void restoreTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public void restoreSnapshot(PortfolioSnapshot snapshot) {
        performanceHistory.add(snapshot);
    }
}
