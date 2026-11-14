package com.codealpha.trading.service;

import com.codealpha.trading.dto.request.TradeRequest;
import com.codealpha.trading.dto.response.TradeResponse;
import com.codealpha.trading.dto.response.TransactionResponse;
import com.codealpha.trading.exception.InsufficientFundsException;
import com.codealpha.trading.exception.InsufficientSharesException;
import com.codealpha.trading.exception.InvalidQuantityException;
import com.codealpha.trading.exception.StockNotFoundException;
import com.codealpha.trading.exception.UserNotFoundException;
import com.codealpha.trading.model.*;
import com.codealpha.trading.repository.*;
import com.codealpha.trading.service.impl.TradingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

class TradingServiceTest {

    private TradingService tradingService;
    private InMemoryUserRepository userRepository;
    private InMemoryStockRepository stockRepository;
    private InMemoryPortfolioRepository portfolioRepository;
    private InMemoryTransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        stockRepository = new InMemoryStockRepository();
        portfolioRepository = new InMemoryPortfolioRepository();
        transactionRepository = new InMemoryTransactionRepository();
        tradingService = new TradingServiceImpl(userRepository, stockRepository, portfolioRepository, transactionRepository);

        userRepository.save(new User("u1", "alice", "hash", new BigDecimal("10000.00")));
        stockRepository.save(new Stock("AAPL", "Apple Inc.", new BigDecimal("200.00"), new BigDecimal("200.00")));
    }

    @Test
    void testThat_userCanBuyStockWithSufficientFunds() {
        TradeResponse response = tradingService.buy(new TradeRequest("u1", "AAPL", 5));

        assertThat(response.getQuantity()).isEqualTo(5);
        assertThat(response.getTotalValue()).isEqualByComparingTo("1000.00");
        assertThat(response.getRemainingBalance()).isEqualByComparingTo("9000.00");
    }

    @Test
    void testThat_buyingReducesUserBalance() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 10));

        User user = userRepository.findById("u1").orElseThrow();
        assertThat(user.getBalance()).isEqualByComparingTo("8000.00");
    }

    @Test
    void testThat_buyingCreatesPortfolioEntry() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 5));

        Optional<PortfolioEntry> entry = portfolioRepository.findByUserIdAndTicker("u1", "AAPL");
        assertThat(entry).isPresent();
        assertThat(entry.get().getQuantity()).isEqualTo(5);
    }

    @Test
    void testThat_buyingMoreSharesUpdatesAverageCostBasis() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 5));

        stockRepository.save(new Stock("AAPL", "Apple Inc.", new BigDecimal("400.00"), new BigDecimal("200.00")));
        tradingService.buy(new TradeRequest("u1", "AAPL", 5));

        PortfolioEntry entry = portfolioRepository.findByUserIdAndTicker("u1", "AAPL").orElseThrow();
        assertThat(entry.getQuantity()).isEqualTo(10);
        assertThat(entry.getAverageCostBasis()).isEqualByComparingTo("300.00");
    }

    @Test
    void testThat_buyingFailsWhenFundsAreInsufficient() {
        assertThatThrownBy(() -> tradingService.buy(new TradeRequest("u1", "AAPL", 100)))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void testThat_balanceIsNotChangedAfterFailedBuy() {
        assertThatThrownBy(() -> tradingService.buy(new TradeRequest("u1", "AAPL", 100)));

        User user = userRepository.findById("u1").orElseThrow();
        assertThat(user.getBalance()).isEqualByComparingTo("10000.00");
    }

    @Test
    void testThat_buyingFailsForUnknownStock() {
        assertThatThrownBy(() -> tradingService.buy(new TradeRequest("u1", "FAKE", 1)))
                .isInstanceOf(StockNotFoundException.class);
    }

    @Test
    void testThat_buyingFailsForUnknownUser() {
        assertThatThrownBy(() -> tradingService.buy(new TradeRequest("ghost", "AAPL", 1)))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void testThat_invalidQuantityIsRejectedOnBuy() {
        assertThatThrownBy(() -> tradingService.buy(new TradeRequest("u1", "AAPL", 0)))
                .isInstanceOf(InvalidQuantityException.class);
    }

    @Test
    void testThat_userCanSellOwnedShares() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 10));
        TradeResponse response = tradingService.sell(new TradeRequest("u1", "AAPL", 5));

        assertThat(response.getQuantity()).isEqualTo(5);
        assertThat(response.getTotalValue()).isEqualByComparingTo("1000.00");
    }

    @Test
    void testThat_sellingIncreasesUserBalance() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 10));
        BigDecimal balanceAfterBuy = userRepository.findById("u1").orElseThrow().getBalance();

        tradingService.sell(new TradeRequest("u1", "AAPL", 5));
        BigDecimal balanceAfterSell = userRepository.findById("u1").orElseThrow().getBalance();

        assertThat(balanceAfterSell).isGreaterThan(balanceAfterBuy);
    }

    @Test
    void testThat_sellingAllSharesRemovesPortfolioEntry() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 5));
        tradingService.sell(new TradeRequest("u1", "AAPL", 5));

        Optional<PortfolioEntry> entry = portfolioRepository.findByUserIdAndTicker("u1", "AAPL");
        assertThat(entry).isEmpty();
    }

    @Test
    void testThat_userCannotSellMoreSharesThanOwned() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 5));

        assertThatThrownBy(() -> tradingService.sell(new TradeRequest("u1", "AAPL", 10)))
                .isInstanceOf(InsufficientSharesException.class);
    }

    @Test
    void testThat_portfolioIsUnchangedAfterFailedSell() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 5));
        assertThatThrownBy(() -> tradingService.sell(new TradeRequest("u1", "AAPL", 10)));

        PortfolioEntry entry = portfolioRepository.findByUserIdAndTicker("u1", "AAPL").orElseThrow();
        assertThat(entry.getQuantity()).isEqualTo(5);
    }

    @Test
    void testThat_sellingStockNotOwnedThrowsInsufficientSharesException() {
        assertThatThrownBy(() -> tradingService.sell(new TradeRequest("u1", "AAPL", 1)))
                .isInstanceOf(InsufficientSharesException.class);
    }

    @Test
    void testThat_invalidQuantityIsRejectedOnSell() {
        assertThatThrownBy(() -> tradingService.sell(new TradeRequest("u1", "AAPL", -1)))
                .isInstanceOf(InvalidQuantityException.class);
    }

    @Test
    void testThat_transactionIsPersistedAfterSuccessfulBuy() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 3));

        List<TransactionResponse> history = tradingService.getTransactionHistory("u1");
        assertThat(history).hasSize(1);
        assertThat(history.get(0).getType()).isEqualTo(TransactionType.BUY);
        assertThat(history.get(0).getStatus()).isEqualTo(TransactionStatus.COMPLETED);
    }

    @Test
    void testThat_transactionIsPersistedAfterSuccessfulSell() {
        tradingService.buy(new TradeRequest("u1", "AAPL", 5));
        tradingService.sell(new TradeRequest("u1", "AAPL", 3));

        List<TransactionResponse> history = tradingService.getTransactionHistory("u1");
        assertThat(history).hasSize(2);
        assertThat(history.get(1).getType()).isEqualTo(TransactionType.SELL);
    }

    @Test
    void testThat_noTransactionIsRecordedAfterFailedBuy() {
        assertThatThrownBy(() -> tradingService.buy(new TradeRequest("u1", "AAPL", 999)));

        List<TransactionResponse> history = tradingService.getTransactionHistory("u1");
        assertThat(history).isEmpty();
    }

    @Test
    void testThat_missingStockThrowsStockNotFoundException() {
        assertThatThrownBy(() -> tradingService.buy(new TradeRequest("u1", "ZZZZ", 1)))
                .isInstanceOf(StockNotFoundException.class);
    }

    static class InMemoryUserRepository implements UserRepository {
        private final Map<String, User> store = new LinkedHashMap<>();
        public void save(User u) { store.put(u.getUserId(), u); }
        public void update(User u) { store.put(u.getUserId(), u); }
        public Optional<User> findById(String id) { return Optional.ofNullable(store.get(id)); }
        public Optional<User> findByUsername(String name) {
            return store.values().stream().filter(u -> u.getUsername().equals(name)).findFirst();
        }
        public List<User> findAll() { return new ArrayList<>(store.values()); }
        public boolean existsByUsername(String name) { return findByUsername(name).isPresent(); }
    }

    static class InMemoryStockRepository implements StockRepository {
        private final Map<String, Stock> store = new LinkedHashMap<>();
        public void save(Stock s) { store.put(s.getTicker(), s); }
        public void update(Stock s) { store.put(s.getTicker(), s); }
        public Optional<Stock> findByTicker(String ticker) {
            return Optional.ofNullable(store.get(ticker.toUpperCase()));
        }
        public List<Stock> findAll() { return new ArrayList<>(store.values()); }
        public boolean existsByTicker(String ticker) { return store.containsKey(ticker.toUpperCase()); }
    }

    static class InMemoryPortfolioRepository implements PortfolioRepository {
        private final List<PortfolioEntry> store = new ArrayList<>();
        public void save(PortfolioEntry e) { store.add(e); }
        public void update(PortfolioEntry e) {
            store.removeIf(x -> x.getUserId().equals(e.getUserId()) && x.getTicker().equals(e.getTicker()));
            store.add(e);
        }
        public Optional<PortfolioEntry> findByUserIdAndTicker(String userId, String ticker) {
            return store.stream().filter(e -> e.getUserId().equals(userId) && e.getTicker().equalsIgnoreCase(ticker)).findFirst();
        }
        public List<PortfolioEntry> findByUserId(String userId) {
            return store.stream().filter(e -> e.getUserId().equals(userId)).toList();
        }
        public void delete(String userId, String ticker) {
            store.removeIf(e -> e.getUserId().equals(userId) && e.getTicker().equalsIgnoreCase(ticker));
        }
    }

    static class InMemoryTransactionRepository implements TransactionRepository {
        private final List<Transaction> store = new ArrayList<>();
        public void save(Transaction t) { store.add(t); }
        public List<Transaction> findByUserId(String userId) {
            return store.stream().filter(t -> t.getUserId().equals(userId)).toList();
        }
        public List<Transaction> findAll() { return new ArrayList<>(store); }
    }
}
