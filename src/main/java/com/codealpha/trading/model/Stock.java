package com.codealpha.trading.model;

import java.math.BigDecimal;

public class Stock {

    private String ticker;
    private String companyName;
    private BigDecimal currentPrice;
    private BigDecimal openingPrice;

    public Stock() {}

    public Stock(String ticker, String companyName, BigDecimal currentPrice, BigDecimal openingPrice) {
        this.ticker = ticker;
        this.companyName = companyName;
        this.currentPrice = currentPrice;
        this.openingPrice = openingPrice;
    }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }

    public BigDecimal getOpeningPrice() { return openingPrice; }
    public void setOpeningPrice(BigDecimal openingPrice) { this.openingPrice = openingPrice; }
}
