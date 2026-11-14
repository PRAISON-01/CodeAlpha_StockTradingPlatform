package com.codealpha.trading.service;

import com.codealpha.trading.dto.response.StockResponse;

import java.util.List;

public interface MarketService {

    List<StockResponse> getAllStocks();

    StockResponse getStock(String ticker);

    void simulatePriceMovements();
}
