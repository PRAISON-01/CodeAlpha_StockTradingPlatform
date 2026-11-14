package com.codealpha.trading.service.impl;

import com.codealpha.trading.dto.request.TradeRequest;
import com.codealpha.trading.dto.response.TradeResponse;
import com.codealpha.trading.dto.response.TransactionResponse;
import com.codealpha.trading.exception.InsufficientFundsException;
import com.codealpha.trading.exception.InsufficientSharesException;
import com.codealpha.trading.exception.InvalidQuantityException;
import com.codealpha.trading.exception.StockNotFoundException;
import com.codealpha.trading.exception.UserNotFoundException;
import com.codealpha.trading.model.PortfolioEntry;
import com.codealpha.trading.model.Stock;
import com.codealpha.trading.model.Transaction;
import com.codealpha.trading.model.TransactionStatus;
import com.codealpha.trading.model.TransactionType;
import com.codealpha.trading.model.User;
import com.codealpha.trading.repository.PortfolioRepository;
import com.codealpha.trading.repository.StockRepository;
import com.codealpha.trading.repository.TransactionRepository;
import com.codealpha.trading.repository.UserRepository;
import com.codealpha.trading.service.TradingService;
import com.codealpha.trading.util.IdGenerator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TradingServiceImpl implements TradingService {

    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final PortfolioRepository portfolioRepository;
    private final TransactionRepository transactionRepository;

    public TradingServiceImpl(UserRepository userRepository,
                              StockRepository stockRepository,
                              PortfolioRepository portfolioRepository,
                              TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.portfolioRepository = portfolioRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public TradeResponse buy(TradeRequest request) {
        validateTradeRequest(request);

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.getUserId()));

        Stock stock = stockRepository.findByTicker(request.getTicker().toUpperCase())
                .orElseThrow(() -> new StockNotFoundException("Stock not found: " + request.getTicker()));

        BigDecimal totalCost = stock.getCurrentPrice()
                .multiply(new BigDecimal(request.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);

        if (user.getBalance().compareTo(totalCost) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds. Required: $" + totalCost + ", Available: $" + user.getBalance());
        }

        BigDecimal newBalance = user.getBalance().subtract(totalCost).setScale(2, RoundingMode.HALF_UP);
        user.setBalance(newBalance);
        userRepository.update(user);

        Optional<PortfolioEntry> existing = portfolioRepository.findByUserIdAndTicker(
                request.getUserId(), request.getTicker().toUpperCase());

        if (existing.isPresent()) {
            PortfolioEntry entry = existing.get();
            BigDecimal currentTotal = entry.getAverageCostBasis()
                    .multiply(new BigDecimal(entry.getQuantity()));
            BigDecimal newTotal = stock.getCurrentPrice()
                    .multiply(new BigDecimal(request.getQuantity()));
            int newQuantity = entry.getQuantity() + request.getQuantity();
            BigDecimal newAvg = currentTotal.add(newTotal)
                    .divide(new BigDecimal(newQuantity), 2, RoundingMode.HALF_UP);
            entry.setQuantity(newQuantity);
            entry.setAverageCostBasis(newAvg);
            portfolioRepository.update(entry);
        } else {
            PortfolioEntry entry = new PortfolioEntry(
                    request.getUserId(),
                    request.getTicker().toUpperCase(),
                    request.getQuantity(),
                    stock.getCurrentPrice());
            portfolioRepository.save(entry);
        }

        Transaction transaction = new Transaction(
                IdGenerator.generateTransactionId(),
                request.getUserId(),
                request.getTicker().toUpperCase(),
                TransactionType.BUY,
                request.getQuantity(),
                stock.getCurrentPrice(),
                totalCost,
                LocalDateTime.now(),
                TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);

        return new TradeResponse(
                transaction.getTransactionId(),
                stock.getTicker(),
                request.getQuantity(),
                stock.getCurrentPrice(),
                totalCost,
                user.getBalance());
    }

    @Override
    public TradeResponse sell(TradeRequest request) {
        validateTradeRequest(request);

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.getUserId()));

        Stock stock = stockRepository.findByTicker(request.getTicker().toUpperCase())
                .orElseThrow(() -> new StockNotFoundException("Stock not found: " + request.getTicker()));

        PortfolioEntry entry = portfolioRepository
                .findByUserIdAndTicker(request.getUserId(), request.getTicker().toUpperCase())
                .orElseThrow(() -> new InsufficientSharesException(
                        "You do not own any shares of " + request.getTicker()));

        if (entry.getQuantity() < request.getQuantity()) {
            throw new InsufficientSharesException(
                    "Insufficient shares. Owned: " + entry.getQuantity()
                            + ", Requested: " + request.getQuantity());
        }

        BigDecimal proceeds = stock.getCurrentPrice()
                .multiply(new BigDecimal(request.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal newBalance = user.getBalance().add(proceeds).setScale(2, RoundingMode.HALF_UP);
        user.setBalance(newBalance);
        userRepository.update(user);

        int remainingQuantity = entry.getQuantity() - request.getQuantity();
        if (remainingQuantity == 0) {
            portfolioRepository.delete(request.getUserId(), request.getTicker().toUpperCase());
        } else {
            entry.setQuantity(remainingQuantity);
            portfolioRepository.update(entry);
        }

        Transaction transaction = new Transaction(
                IdGenerator.generateTransactionId(),
                request.getUserId(),
                request.getTicker().toUpperCase(),
                TransactionType.SELL,
                request.getQuantity(),
                stock.getCurrentPrice(),
                proceeds,
                LocalDateTime.now(),
                TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);

        return new TradeResponse(
                transaction.getTransactionId(),
                stock.getTicker(),
                request.getQuantity(),
                stock.getCurrentPrice(),
                proceeds,
                user.getBalance());
    }

    @Override
    public List<TransactionResponse> getTransactionHistory(String userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        List<Transaction> transactions = transactionRepository.findByUserId(userId);
        List<TransactionResponse> responses = new ArrayList<>();
        for (Transaction t : transactions) {
            TransactionResponse response = new TransactionResponse();
            response.setTransactionId(t.getTransactionId());
            response.setTicker(t.getTicker());
            response.setType(t.getType());
            response.setQuantity(t.getQuantity());
            response.setPricePerShare(t.getPricePerShare());
            response.setTotalValue(t.getTotalValue());
            response.setTimestamp(t.getTimestamp());
            response.setStatus(t.getStatus());
            responses.add(response);
        }
        return responses;
    }

    private void validateTradeRequest(TradeRequest request) {
        if (request.getTicker() == null || request.getTicker().isBlank()) {
            throw new IllegalArgumentException("Ticker must not be blank");
        }
        if (request.getQuantity() <= 0) {
            throw new InvalidQuantityException("Quantity must be greater than zero");
        }
    }
}
