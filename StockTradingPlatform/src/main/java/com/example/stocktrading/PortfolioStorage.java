package com.example.stocktrading;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PortfolioStorage {
    private final Path filePath;

    public PortfolioStorage(Path filePath) {
        this.filePath = filePath;
    }

    public User loadOrCreate() {
        if (!Files.exists(filePath)) {
            return new User("Demo Trader", 10000.00);
        }

        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            User user = null;
            String section = "";

            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                if (line.startsWith("[") && line.endsWith("]")) {
                    section = line;
                    continue;
                }

                if ("[USER]".equals(section)) {
                    String[] parts = line.split(",", 2);
                    user = new User(parts[0], Double.parseDouble(parts[1]));
                } else if (user != null && "[HOLDINGS]".equals(section)) {
                    String[] parts = line.split(",");
                    user.restoreHolding(new Holding(parts[0], Integer.parseInt(parts[1]), Double.parseDouble(parts[2])));
                } else if (user != null && "[TRANSACTIONS]".equals(section)) {
                    user.restoreTransaction(Transaction.fromDataLine(line));
                } else if (user != null && "[PERFORMANCE]".equals(section)) {
                    user.restoreSnapshot(PortfolioSnapshot.fromDataLine(line));
                }
            }

            return user == null ? new User("Demo Trader", 10000.00) : user;
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not load saved portfolio. Starting fresh.");
            return new User("Demo Trader", 10000.00);
        }
    }

    public void save(User user) {
        StringBuilder builder = new StringBuilder();
        builder.append("[USER]\n");
        builder.append(user.getName()).append(",").append(user.getCashBalance()).append("\n\n");

        builder.append("[HOLDINGS]\n");
        for (Holding holding : user.getHoldings()) {
            builder.append(holding.getSymbol()).append(",")
                    .append(holding.getQuantity()).append(",")
                    .append(holding.getAverageCost()).append("\n");
        }

        builder.append("\n[TRANSACTIONS]\n");
        for (Transaction transaction : user.getTransactions()) {
            builder.append(transaction.toDataLine()).append("\n");
        }

        builder.append("\n[PERFORMANCE]\n");
        for (PortfolioSnapshot snapshot : user.getPerformanceHistory()) {
            builder.append(snapshot.toDataLine()).append("\n");
        }

        try {
            Files.createDirectories(filePath.getParent());
            Files.writeString(filePath, builder.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Could not save portfolio data: " + e.getMessage());
        }
    }
}
