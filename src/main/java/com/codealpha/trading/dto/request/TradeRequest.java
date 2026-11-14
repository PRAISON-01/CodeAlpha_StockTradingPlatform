package com.codealpha.trading.dto.request;

public class TradeRequest {

    private String userId;
    private String ticker;
    private int quantity;

    public TradeRequest() {}

    public TradeRequest(String userId, String ticker, int quantity) {
        this.userId = userId;
        this.ticker = ticker;
        this.quantity = quantity;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
