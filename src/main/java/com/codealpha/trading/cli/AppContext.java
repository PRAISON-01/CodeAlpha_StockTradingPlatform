package com.codealpha.trading.cli;

import com.codealpha.trading.repository.PortfolioRepository;
import com.codealpha.trading.repository.StockRepository;
import com.codealpha.trading.repository.TransactionRepository;
import com.codealpha.trading.repository.UserRepository;
import com.codealpha.trading.repository.impl.FilePortfolioRepository;
import com.codealpha.trading.repository.impl.FileStockRepository;
import com.codealpha.trading.repository.impl.FileTransactionRepository;
import com.codealpha.trading.repository.impl.FileUserRepository;
import com.codealpha.trading.service.MarketService;
import com.codealpha.trading.service.PortfolioService;
import com.codealpha.trading.service.TradingService;
import com.codealpha.trading.service.UserService;
import com.codealpha.trading.service.impl.MarketServiceImpl;
import com.codealpha.trading.service.impl.PortfolioServiceImpl;
import com.codealpha.trading.service.impl.TradingServiceImpl;
import com.codealpha.trading.service.impl.UserServiceImpl;

import java.nio.file.Path;
import java.nio.file.Paths;

public class AppContext {

    private final UserService userService;
    private final MarketService marketService;
    private final TradingService tradingService;
    private final PortfolioService portfolioService;

    public AppContext() {
        Path dataDir = Paths.get("data");

        UserRepository userRepository = new FileUserRepository(dataDir.resolve("users.csv"));
        StockRepository stockRepository = new FileStockRepository(dataDir.resolve("stocks.csv"));
        PortfolioRepository portfolioRepository = new FilePortfolioRepository(dataDir.resolve("portfolio.csv"));
        TransactionRepository transactionRepository = new FileTransactionRepository(dataDir.resolve("transactions.csv"));

        this.userService = new UserServiceImpl(userRepository);
        this.marketService = new MarketServiceImpl(stockRepository);
        this.tradingService = new TradingServiceImpl(userRepository, stockRepository, portfolioRepository, transactionRepository);
        this.portfolioService = new PortfolioServiceImpl(portfolioRepository, stockRepository, userRepository);
    }

    public UserService getUserService() { return userService; }
    public MarketService getMarketService() { return marketService; }
    public TradingService getTradingService() { return tradingService; }
    public PortfolioService getPortfolioService() { return portfolioService; }
}
