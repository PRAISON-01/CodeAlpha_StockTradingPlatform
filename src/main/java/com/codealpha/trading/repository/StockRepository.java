package com.codealpha.trading.repository;

import com.codealpha.trading.model.Stock;

import java.util.List;
import java.util.Optional;

public interface StockRepository {

    void save(Stock stock);

    void update(Stock stock);

    Optional<Stock> findByTicker(String ticker);

    List<Stock> findAll();

    boolean existsByTicker(String ticker);
}
