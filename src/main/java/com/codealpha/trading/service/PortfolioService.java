package com.codealpha.trading.service;

import com.codealpha.trading.dto.response.PortfolioEntryResponse;

import java.util.List;

public interface PortfolioService {

    List<PortfolioEntryResponse> getPortfolio(String userId);
}
