package com.codealpha.trading.repository;

import com.codealpha.trading.model.PortfolioEntry;

import java.util.List;
import java.util.Optional;

public interface PortfolioRepository {

    void save(PortfolioEntry entry);

    void update(PortfolioEntry entry);

    Optional<PortfolioEntry> findByUserIdAndTicker(String userId, String ticker);

    List<PortfolioEntry> findByUserId(String userId);

    void delete(String userId, String ticker);
}
