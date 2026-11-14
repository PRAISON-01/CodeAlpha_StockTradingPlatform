package com.codealpha.trading.dto.response;

import java.math.BigDecimal;

public class TradeResponse {

    private String transactionId;
    private String ticker;
    private int quantity;
    private BigDecimal pricePerShare;
    private BigDecimal totalValue;
    private BigDecimal remainingBalance;

    public TradeResponse() {}

    public TradeResponse(String transactionId, String ticker, int quantity,
                         BigDecimal pricePerShare, BigDecimal totalValue, BigDecimal remainingBalance) {
        this.transactionId = transactionId;
        this.ticker = ticker;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalValue = totalValue;
        this.remainingBalance = remainingBalance;
    }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPricePerShare() { return pricePerShare; }
    public void setPricePerShare(BigDecimal pricePerShare) { this.pricePerShare = pricePerShare; }

    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }

    public BigDecimal getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(BigDecimal remainingBalance) { this.remainingBalance = remainingBalance; }
}
