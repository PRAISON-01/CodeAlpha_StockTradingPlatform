package com.codealpha.trading.cli;

import com.codealpha.trading.dto.request.LoginRequest;
import com.codealpha.trading.dto.request.RegisterUserRequest;
import com.codealpha.trading.dto.request.TradeRequest;
import com.codealpha.trading.dto.response.PortfolioEntryResponse;
import com.codealpha.trading.dto.response.StockResponse;
import com.codealpha.trading.dto.response.TradeResponse;
import com.codealpha.trading.dto.response.TransactionResponse;
import com.codealpha.trading.dto.response.UserResponse;
import com.codealpha.trading.exception.AuthenticationException;
import com.codealpha.trading.exception.InsufficientFundsException;
import com.codealpha.trading.exception.InsufficientSharesException;
import com.codealpha.trading.exception.InvalidQuantityException;
import com.codealpha.trading.exception.StockNotFoundException;
import com.codealpha.trading.exception.UserAlreadyExistsException;
import com.codealpha.trading.service.MarketService;
import com.codealpha.trading.service.PortfolioService;
import com.codealpha.trading.service.TradingService;
import com.codealpha.trading.service.UserService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private static final String DIVIDER = "═".repeat(60);
    private static final String THIN    = "─".repeat(60);

    private final UserService userService;
    private final MarketService marketService;
    private final TradingService tradingService;
    private final PortfolioService portfolioService;
    private final Scanner scanner;

    private UserResponse currentUser;

    public ConsoleUI(AppContext context) {
        this.userService      = context.getUserService();
        this.marketService    = context.getMarketService();
        this.tradingService   = context.getTradingService();
        this.portfolioService = context.getPortfolioService();
        this.scanner          = new Scanner(System.in);
    }

    public void start() {
        printBanner();
        marketService.simulatePriceMovements();
        authMenu();
    }

    private void authMenu() {
        while (true) {
            System.out.println("\n" + DIVIDER);
            System.out.println("  WELCOME — Please choose an option");
            System.out.println(DIVIDER);
            System.out.println("  1. Login");
            System.out.println("  2. Register");
            System.out.println("  0. Exit");
            System.out.println(THIN);
            String choice = prompt("Enter choice");

            switch (choice) {
                case "1" -> handleLogin();
                case "2" -> handleRegister();
                case "0" -> {
                    System.out.println("\n  Goodbye!\n");
                    return;
                }
                default -> System.out.println("  Invalid option. Try again.");
            }
        }
    }

    private void handleLogin() {
        System.out.println("\n" + THIN + "\n  LOGIN\n" + THIN);
        String username = prompt("Username");
        String password = prompt("Password");

        try {
            currentUser = userService.login(new LoginRequest(username, password));
            System.out.println("\n  Welcome back, " + currentUser.getUsername() + "!");
            mainMenu();
        } catch (AuthenticationException e) {
            System.out.println("  Error: " + e.getMessage());
        }
    }

    private void handleRegister() {
        System.out.println("\n" + THIN + "\n  REGISTER\n" + THIN);
        String username = prompt("Choose a username");
        String password = prompt("Choose a password");
        String balance  = prompt("Starting balance (e.g. 10000.00)");

        try {
            currentUser = userService.register(new RegisterUserRequest(username, password, balance));
            System.out.println("\n  Account created! Welcome, " + currentUser.getUsername() + "!");
            mainMenu();
        } catch (UserAlreadyExistsException | IllegalArgumentException e) {
            System.out.println("  Error: " + e.getMessage());
        }
    }

    private void mainMenu() {
        while (true) {
            currentUser = userService.getProfile(currentUser.getUserId());
            System.out.println("\n" + DIVIDER);
            System.out.printf("  %s   |   Balance: $%s%n",
                    currentUser.getUsername(), currentUser.getBalance());
            System.out.println(DIVIDER);
            System.out.println("  1. View Market");
            System.out.println("  2. Buy Stock");
            System.out.println("  3. Sell Stock");
            System.out.println("  4. My Portfolio");
            System.out.println("  5. Transaction History");
            System.out.println("  6. Refresh Market Prices");
            System.out.println("  0. Logout");
            System.out.println(THIN);
            String choice = prompt("Enter choice");

            switch (choice) {
                case "1" -> showMarket();
                case "2" -> handleBuy();
                case "3" -> handleSell();
                case "4" -> showPortfolio();
                case "5" -> showTransactionHistory();
                case "6" -> refreshMarket();
                case "0" -> {
                    currentUser = null;
                    System.out.println("\n  Logged out.");
                    return;
                }
                default -> System.out.println("  Invalid option. Try again.");
            }
        }
    }

    private void showMarket() {
        List<StockResponse> stocks = marketService.getAllStocks();
        System.out.println("\n" + DIVIDER);
        System.out.println("  MARKET DATA");
        System.out.println(DIVIDER);
        System.out.printf("  %-6s %-28s %10s %10s %8s%n",
                "TICKER", "COMPANY", "PRICE", "OPEN", "CHANGE");
        System.out.println(THIN);
        for (StockResponse s : stocks) {
            String arrow = s.getPriceChangePercent().compareTo(BigDecimal.ZERO) >= 0 ? "▲" : "▼";
            System.out.printf("  %-6s %-28s %10s %10s %7s%%%n",
                    s.getTicker(),
                    s.getCompanyName(),
                    "$" + s.getCurrentPrice(),
                    "$" + s.getOpeningPrice(),
                    arrow + s.getPriceChangePercent().abs());
        }
        System.out.println(THIN);
    }

    private void handleBuy() {
        System.out.println("\n" + THIN + "\n  BUY STOCK\n" + THIN);
        String ticker = prompt("Ticker symbol").toUpperCase();
        String qtyStr = prompt("Quantity");

        try {
            int quantity = Integer.parseInt(qtyStr);
            TradeResponse response = tradingService.buy(new TradeRequest(currentUser.getUserId(), ticker, quantity));
            System.out.println("\n  ✔ BUY ORDER EXECUTED");
            System.out.println(THIN);
            System.out.printf("  Transaction ID : %s%n", response.getTransactionId());
            System.out.printf("  Stock          : %s%n", response.getTicker());
            System.out.printf("  Quantity       : %d shares%n", response.getQuantity());
            System.out.printf("  Price/Share    : $%s%n", response.getPricePerShare());
            System.out.printf("  Total Cost     : $%s%n", response.getTotalValue());
            System.out.printf("  Remaining Cash : $%s%n", response.getRemainingBalance());
            System.out.println(THIN);
        } catch (NumberFormatException e) {
            System.out.println("  Error: Quantity must be a whole number.");
        } catch (InsufficientFundsException | StockNotFoundException | InvalidQuantityException | IllegalArgumentException e) {
            System.out.println("  Error: " + e.getMessage());
        }
    }

    private void handleSell() {
        System.out.println("\n" + THIN + "\n  SELL STOCK\n" + THIN);
        String ticker = prompt("Ticker symbol").toUpperCase();
        String qtyStr = prompt("Quantity");

        try {
            int quantity = Integer.parseInt(qtyStr);
            TradeResponse response = tradingService.sell(new TradeRequest(currentUser.getUserId(), ticker, quantity));
            System.out.println("\n  ✔ SELL ORDER EXECUTED");
            System.out.println(THIN);
            System.out.printf("  Transaction ID : %s%n", response.getTransactionId());
            System.out.printf("  Stock          : %s%n", response.getTicker());
            System.out.printf("  Quantity       : %d shares%n", response.getQuantity());
            System.out.printf("  Price/Share    : $%s%n", response.getPricePerShare());
            System.out.printf("  Proceeds       : $%s%n", response.getTotalValue());
            System.out.printf("  New Balance    : $%s%n", response.getRemainingBalance());
            System.out.println(THIN);
        } catch (NumberFormatException e) {
            System.out.println("  Error: Quantity must be a whole number.");
        } catch (InsufficientSharesException | StockNotFoundException | InvalidQuantityException | IllegalArgumentException e) {
            System.out.println("  Error: " + e.getMessage());
        }
    }

    private void showPortfolio() {
        List<PortfolioEntryResponse> entries = portfolioService.getPortfolio(currentUser.getUserId());
        System.out.println("\n" + DIVIDER);
        System.out.println("  MY PORTFOLIO");
        System.out.println(DIVIDER);

        if (entries.isEmpty()) {
            System.out.println("  No holdings yet. Buy some stocks!");
            System.out.println(THIN);
            return;
        }

        System.out.printf("  %-6s %-20s %5s %10s %10s %12s %10s%n",
                "TICKER", "COMPANY", "QTY", "AVG COST", "CURR PRICE", "VALUE", "P&L");
        System.out.println(THIN);

        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalPnL   = BigDecimal.ZERO;

        for (PortfolioEntryResponse e : entries) {
            String pnlSign = e.getUnrealisedPnL().compareTo(BigDecimal.ZERO) >= 0 ? "+" : "";
            System.out.printf("  %-6s %-20s %5d %10s %10s %12s %9s%n",
                    e.getTicker(),
                    e.getCompanyName(),
                    e.getQuantity(),
                    "$" + e.getAverageCostBasis(),
                    "$" + e.getCurrentPrice(),
                    "$" + e.getCurrentValue(),
                    pnlSign + "$" + e.getUnrealisedPnL());
            totalValue = totalValue.add(e.getCurrentValue());
            totalPnL   = totalPnL.add(e.getUnrealisedPnL());
        }

        System.out.println(THIN);
        String totalSign = totalPnL.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "";
        System.out.printf("  %-27s %22s %9s%n",
                "TOTAL", "$" + totalValue, totalSign + "$" + totalPnL);
        System.out.println(THIN);
    }

    private void showTransactionHistory() {
        List<TransactionResponse> history = tradingService.getTransactionHistory(currentUser.getUserId());
        System.out.println("\n" + DIVIDER);
        System.out.println("  TRANSACTION HISTORY");
        System.out.println(DIVIDER);

        if (history.isEmpty()) {
            System.out.println("  No transactions yet.");
            System.out.println(THIN);
            return;
        }

        System.out.printf("  %-14s %-6s %-4s %5s %10s %12s  %-9s%n",
                "ID", "TICKER", "TYPE", "QTY", "PRICE", "TOTAL", "STATUS");
        System.out.println(THIN);

        for (TransactionResponse t : history) {
            System.out.printf("  %-14s %-6s %-4s %5d %10s %12s  %-9s%n",
                    t.getTransactionId(),
                    t.getTicker(),
                    t.getType(),
                    t.getQuantity(),
                    "$" + t.getPricePerShare(),
                    "$" + t.getTotalValue(),
                    t.getStatus());
        }
        System.out.println(THIN);
    }

    private void refreshMarket() {
        marketService.simulatePriceMovements();
        System.out.println("  Market prices updated.");
        showMarket();
    }

    private void printBanner() {
        System.out.println("\n" + DIVIDER);
        System.out.println("    ██████╗ ██████╗ ██████╗ ███████╗ █████╗ ");
        System.out.println("   ██╔════╝██╔═══██╗██╔══██╗██╔════╝██╔══██╗");
        System.out.println("   ██║     ██║   ██║██║  ██║█████╗  ███████║");
        System.out.println("   ██║     ██║   ██║██║  ██║██╔══╝  ██╔══██║");
        System.out.println("   ╚██████╗╚██████╔╝██████╔╝███████╗██║  ██║");
        System.out.println("    ╚═════╝ ╚═════╝ ╚═════╝ ╚══════╝╚═╝  ╚═╝");
        System.out.println("         Stock Trading Platform  v1.0.0");
        System.out.println(DIVIDER);
    }

    private String prompt(String label) {
        System.out.print("  " + label + ": ");
        return scanner.nextLine().trim();
    }
}
