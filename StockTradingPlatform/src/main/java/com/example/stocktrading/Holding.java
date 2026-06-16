package com.example.stocktrading;

public class Holding {
    private final String symbol;
    private int quantity;
    private double averageCost;

    public Holding(String symbol, int quantity, double averageCost) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.averageCost = averageCost;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAverageCost() {
        return averageCost;
    }

    public void buy(int shares, double price) {
        double currentCost = averageCost * quantity;
        double newCost = price * shares;
        quantity += shares;
        averageCost = (currentCost + newCost) / quantity;
    }

    public void sell(int shares) {
        quantity -= shares;
        if (quantity == 0) {
            averageCost = 0;
        }
    }

    public double getCostBasis() {
        return averageCost * quantity;
    }

    public double getMarketValue(double marketPrice) {
        return marketPrice * quantity;
    }

    public double getUnrealizedGain(double marketPrice) {
        return getMarketValue(marketPrice) - getCostBasis();
    }
}
