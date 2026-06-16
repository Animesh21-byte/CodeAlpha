package com.example.stocktrading;

import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class StockTradingPlatform {
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Scanner scanner;
    private final Market market;
    private final PortfolioStorage storage;
    private final User user;

    public StockTradingPlatform() {
        scanner = new Scanner(System.in);
        market = new Market();
        storage = new PortfolioStorage(Paths.get("StockTradingPlatform", "data", "portfolio.txt"));
        user = storage.loadOrCreate();
        user.recordSnapshot(market);
    }

    public static void main(String[] args) {
        new StockTradingPlatform().run();
    }

    private void run() {
        System.out.println("Welcome to Stock Trading Platform, " + user.getName() + "!");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    displayMarketData();
                    break;
                case 2:
                    buyStock();
                    break;
                case 3:
                    sellStock();
                    break;
                case 4:
                    displayPortfolio();
                    break;
                case 5:
                    displayPerformanceHistory();
                    break;
                case 6:
                    displayTransactions();
                    break;
                case 7:
                    market.refreshPrices();
                    user.recordSnapshot(market);
                    storage.save(user);
                    System.out.println("Market prices refreshed and portfolio snapshot recorded.");
                    break;
                case 8:
                    user.recordSnapshot(market);
                    storage.save(user);
                    System.out.println("Portfolio saved. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. View market data");
        System.out.println("2. Buy stock");
        System.out.println("3. Sell stock");
        System.out.println("4. View portfolio");
        System.out.println("5. View portfolio performance");
        System.out.println("6. View transaction history");
        System.out.println("7. Refresh market prices");
        System.out.println("8. Save and exit");
    }

    private void displayMarketData() {
        System.out.println();
        System.out.printf("%-8s %-22s %10s %10s %10s%n", "Symbol", "Company", "Price", "Change", "Change %");
        System.out.println("----------------------------------------------------------------");
        for (Stock stock : market.getStocks()) {
            System.out.printf("%-8s %-22s $%9.2f %+10.2f %+9.2f%%%n",
                    stock.getSymbol(),
                    stock.getCompanyName(),
                    stock.getPrice(),
                    stock.getChangeAmount(),
                    stock.getChangePercent());
        }
    }

    private void buyStock() {
        Stock stock = readStock("Enter symbol to buy: ");
        if (stock == null) {
            return;
        }

        int quantity = readPositiveInt("Enter quantity: ");
        try {
            user.buy(stock, quantity);
            user.recordSnapshot(market);
            storage.save(user);
            System.out.printf("Bought %d share(s) of %s at $%.2f.%n", quantity, stock.getSymbol(), stock.getPrice());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void sellStock() {
        Stock stock = readStock("Enter symbol to sell: ");
        if (stock == null) {
            return;
        }

        int quantity = readPositiveInt("Enter quantity: ");
        try {
            user.sell(stock, quantity);
            user.recordSnapshot(market);
            storage.save(user);
            System.out.printf("Sold %d share(s) of %s at $%.2f.%n", quantity, stock.getSymbol(), stock.getPrice());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void displayPortfolio() {
        System.out.println();
        System.out.printf("Cash balance: $%.2f%n", user.getCashBalance());
        System.out.printf("Total account value: $%.2f%n", user.getPortfolioValue(market));

        if (user.getHoldings().isEmpty()) {
            System.out.println("No stock holdings yet.");
            return;
        }

        System.out.println();
        System.out.printf("%-8s %8s %12s %12s %12s %12s%n",
                "Symbol", "Shares", "Avg Cost", "Price", "Value", "Gain/Loss");
        System.out.println("------------------------------------------------------------------------");
        for (Holding holding : user.getHoldings()) {
            Stock stock = market.findStock(holding.getSymbol());
            if (stock == null) {
                continue;
            }
            System.out.printf("%-8s %8d $%11.2f $%11.2f $%11.2f $%+11.2f%n",
                    holding.getSymbol(),
                    holding.getQuantity(),
                    holding.getAverageCost(),
                    stock.getPrice(),
                    holding.getMarketValue(stock.getPrice()),
                    holding.getUnrealizedGain(stock.getPrice()));
        }
    }

    private void displayPerformanceHistory() {
        System.out.println();
        if (user.getPerformanceHistory().isEmpty()) {
            System.out.println("No performance snapshots recorded yet.");
            return;
        }

        System.out.printf("%-18s %14s %14s%n", "Snapshot Time", "Value", "Change");
        System.out.println("------------------------------------------------");
        Double previousValue = null;
        for (PortfolioSnapshot snapshot : user.getPerformanceHistory()) {
            double change = previousValue == null ? 0 : snapshot.getTotalValue() - previousValue;
            System.out.printf("%-18s $%13.2f $%+13.2f%n",
                    snapshot.getTimestamp().format(DISPLAY_DATE),
                    snapshot.getTotalValue(),
                    change);
            previousValue = snapshot.getTotalValue();
        }
    }

    private void displayTransactions() {
        System.out.println();
        if (user.getTransactions().isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }

        System.out.printf("%-18s %-6s %-8s %8s %10s %12s%n",
                "Time", "Type", "Symbol", "Shares", "Price", "Total");
        System.out.println("---------------------------------------------------------------------");
        for (Transaction transaction : user.getTransactions()) {
            System.out.printf("%-18s %-6s %-8s %8d $%9.2f $%11.2f%n",
                    transaction.getTimestamp().format(DISPLAY_DATE),
                    transaction.getType(),
                    transaction.getSymbol(),
                    transaction.getQuantity(),
                    transaction.getPrice(),
                    transaction.getTotalValue());
        }
    }

    private Stock readStock(String prompt) {
        System.out.print(prompt);
        String symbol = scanner.nextLine().trim().toUpperCase();
        Stock stock = market.findStock(symbol);
        if (stock == null) {
            System.out.println("Unknown stock symbol.");
        }
        return stock;
    }

    private int readPositiveInt(String prompt) {
        int value;
        do {
            value = readInt(prompt);
            if (value <= 0) {
                System.out.println("Please enter a positive number.");
            }
        } while (value <= 0);
        return value;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
