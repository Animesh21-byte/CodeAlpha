package com.example.stocktrading;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final LocalDateTime timestamp;
    private final TransactionType type;
    private final String symbol;
    private final int quantity;
    private final double price;

    public Transaction(LocalDateTime timestamp, TransactionType type, String symbol, int quantity, double price) {
        this.timestamp = timestamp;
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public TransactionType getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotalValue() {
        return quantity * price;
    }

    public String toDataLine() {
        return timestamp.format(FORMATTER) + "," + type + "," + symbol + "," + quantity + "," + price;
    }

    public static Transaction fromDataLine(String line) {
        String[] parts = line.split(",");
        return new Transaction(
                LocalDateTime.parse(parts[0], FORMATTER),
                TransactionType.valueOf(parts[1]),
                parts[2],
                Integer.parseInt(parts[3]),
                Double.parseDouble(parts[4]));
    }
}
