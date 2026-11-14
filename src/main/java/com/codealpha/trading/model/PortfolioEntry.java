package com.codealpha.trading.model;

import java.math.BigDecimal;

public class PortfolioEntry {

    private String userId;
    private String ticker;
    private int quantity;
    private BigDecimal averageCostBasis;

    public PortfolioEntry() {}

    public PortfolioEntry(String userId, String ticker, int quantity, BigDecimal averageCostBasis) {
        this.userId = userId;
        this.ticker = ticker;
        this.quantity = quantity;
        this.averageCostBasis = averageCostBasis;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getAverageCostBasis() { return averageCostBasis; }
    public void setAverageCostBasis(BigDecimal averageCostBasis) { this.averageCostBasis = averageCostBasis; }
}
