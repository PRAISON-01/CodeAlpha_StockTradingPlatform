package com.codealpha.trading.service.impl;

import com.codealpha.trading.dto.response.StockResponse;
import com.codealpha.trading.exception.StockNotFoundException;
import com.codealpha.trading.model.Stock;
import com.codealpha.trading.repository.StockRepository;
import com.codealpha.trading.service.MarketService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MarketServiceImpl implements MarketService {

    private static final double MAX_PRICE_CHANGE = 0.05;
    private final StockRepository stockRepository;
    private final Random random;

    public MarketServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
        this.random = new Random();
    }

    @Override
    public List<StockResponse> getAllStocks() {
        List<Stock> stocks = stockRepository.findAll();
        List<StockResponse> responses = new ArrayList<>();
        for (Stock stock : stocks) {
            responses.add(toResponse(stock));
        }
        return responses;
    }

    @Override
    public StockResponse getStock(String ticker) {
        Stock stock = stockRepository.findByTicker(ticker.toUpperCase())
                .orElseThrow(() -> new StockNotFoundException("Stock not found: " + ticker));
        return toResponse(stock);
    }

    @Override
    public void simulatePriceMovements() {
        List<Stock> stocks = stockRepository.findAll();
        for (Stock stock : stocks) {
            double delta = (random.nextDouble() * 2 * MAX_PRICE_CHANGE) - MAX_PRICE_CHANGE;
            BigDecimal multiplier = BigDecimal.ONE.add(new BigDecimal(delta));
            BigDecimal newPrice = stock.getCurrentPrice()
                    .multiply(multiplier)
                    .setScale(2, RoundingMode.HALF_UP);
            if (newPrice.compareTo(new BigDecimal("0.01")) < 0) {
                newPrice = new BigDecimal("0.01");
            }
            stock.setCurrentPrice(newPrice);
            stockRepository.update(stock);
        }
    }

    private StockResponse toResponse(Stock stock) {
        StockResponse response = new StockResponse();
        response.setTicker(stock.getTicker());
        response.setCompanyName(stock.getCompanyName());
        response.setCurrentPrice(stock.getCurrentPrice());
        response.setOpeningPrice(stock.getOpeningPrice());

        BigDecimal changePercent = BigDecimal.ZERO;
        if (stock.getOpeningPrice().compareTo(BigDecimal.ZERO) != 0) {
            changePercent = stock.getCurrentPrice()
                    .subtract(stock.getOpeningPrice())
                    .divide(stock.getOpeningPrice(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        response.setPriceChangePercent(changePercent);
        return response;
    }
}
