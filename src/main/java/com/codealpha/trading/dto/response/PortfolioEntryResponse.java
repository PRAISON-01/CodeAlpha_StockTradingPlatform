package com.codealpha.trading.dto.response;

import java.math.BigDecimal;

public class PortfolioEntryResponse {

    private String ticker;
    private String companyName;
    private int quantity;
    private BigDecimal averageCostBasis;
    private BigDecimal currentPrice;
    private BigDecimal currentValue;
    private BigDecimal unrealisedPnL;
    private BigDecimal priceChangePercent;

    public PortfolioEntryResponse() {}

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getAverageCostBasis() { return averageCostBasis; }
    public void setAverageCostBasis(BigDecimal averageCostBasis) { this.averageCostBasis = averageCostBasis; }

    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }

    public BigDecimal getCurrentValue() { return currentValue; }
    public void setCurrentValue(BigDecimal currentValue) { this.currentValue = currentValue; }

    public BigDecimal getUnrealisedPnL() { return unrealisedPnL; }
    public void setUnrealisedPnL(BigDecimal unrealisedPnL) { this.unrealisedPnL = unrealisedPnL; }

    public BigDecimal getPriceChangePercent() { return priceChangePercent; }
    public void setPriceChangePercent(BigDecimal priceChangePercent) { this.priceChangePercent = priceChangePercent; }
}
