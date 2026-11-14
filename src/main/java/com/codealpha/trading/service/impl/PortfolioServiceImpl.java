package com.codealpha.trading.service.impl;

import com.codealpha.trading.dto.response.PortfolioEntryResponse;
import com.codealpha.trading.exception.StockNotFoundException;
import com.codealpha.trading.exception.UserNotFoundException;
import com.codealpha.trading.model.PortfolioEntry;
import com.codealpha.trading.model.Stock;
import com.codealpha.trading.repository.PortfolioRepository;
import com.codealpha.trading.repository.StockRepository;
import com.codealpha.trading.repository.UserRepository;
import com.codealpha.trading.service.PortfolioService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class PortfolioServiceImpl implements PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final StockRepository stockRepository;
    private final UserRepository userRepository;

    public PortfolioServiceImpl(PortfolioRepository portfolioRepository,
                                StockRepository stockRepository,
                                UserRepository userRepository) {
        this.portfolioRepository = portfolioRepository;
        this.stockRepository = stockRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<PortfolioEntryResponse> getPortfolio(String userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        List<PortfolioEntry> entries = portfolioRepository.findByUserId(userId);
        List<PortfolioEntryResponse> responses = new ArrayList<>();

        for (PortfolioEntry entry : entries) {
            Stock stock = stockRepository.findByTicker(entry.getTicker())
                    .orElseThrow(() -> new StockNotFoundException("Stock not found: " + entry.getTicker()));

            BigDecimal currentValue = stock.getCurrentPrice()
                    .multiply(new BigDecimal(entry.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal unrealisedPnL = stock.getCurrentPrice()
                    .subtract(entry.getAverageCostBasis())
                    .multiply(new BigDecimal(entry.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal priceChangePercent = BigDecimal.ZERO;
            if (stock.getOpeningPrice().compareTo(BigDecimal.ZERO) != 0) {
                priceChangePercent = stock.getCurrentPrice()
                        .subtract(stock.getOpeningPrice())
                        .divide(stock.getOpeningPrice(), 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"))
                        .setScale(2, RoundingMode.HALF_UP);
            }

            PortfolioEntryResponse response = new PortfolioEntryResponse();
            response.setTicker(entry.getTicker());
            response.setCompanyName(stock.getCompanyName());
            response.setQuantity(entry.getQuantity());
            response.setAverageCostBasis(entry.getAverageCostBasis());
            response.setCurrentPrice(stock.getCurrentPrice());
            response.setCurrentValue(currentValue);
            response.setUnrealisedPnL(unrealisedPnL);
            response.setPriceChangePercent(priceChangePercent);
            responses.add(response);
        }

        return responses;
    }
}
