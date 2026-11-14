package com.codealpha.trading.service;

import com.codealpha.trading.dto.request.TradeRequest;
import com.codealpha.trading.dto.response.TradeResponse;
import com.codealpha.trading.dto.response.TransactionResponse;

import java.util.List;

public interface TradingService {

    TradeResponse buy(TradeRequest request);

    TradeResponse sell(TradeRequest request);

    List<TransactionResponse> getTransactionHistory(String userId);
}
