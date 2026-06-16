package com.example.stocktrading;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PortfolioSnapshot {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final LocalDateTime timestamp;
    private final double totalValue;

    public PortfolioSnapshot(LocalDateTime timestamp, double totalValue) {
        this.timestamp = timestamp;
        this.totalValue = totalValue;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public double getTotalValue() {
        return totalValue;
    }

    public String toDataLine() {
        return timestamp.format(FORMATTER) + "," + totalValue;
    }

    public static PortfolioSnapshot fromDataLine(String line) {
        String[] parts = line.split(",");
        return new PortfolioSnapshot(LocalDateTime.parse(parts[0], FORMATTER), Double.parseDouble(parts[1]));
    }
}
