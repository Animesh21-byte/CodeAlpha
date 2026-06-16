package com.example.stocktrading;

public class Stock {
    private final String symbol;
    private final String companyName;
    private double price;
    private double previousClose;

    public Stock(String symbol, String companyName, double price, double previousClose) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.price = price;
        this.previousClose = previousClose;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public double getPrice() {
        return price;
    }

    public double getPreviousClose() {
        return previousClose;
    }

    public void updatePrice(double newPrice) {
        previousClose = price;
        price = newPrice;
    }

    public double getChangeAmount() {
        return price - previousClose;
    }

    public double getChangePercent() {
        if (previousClose == 0) {
            return 0;
        }
        return (getChangeAmount() / previousClose) * 100;
    }
}
