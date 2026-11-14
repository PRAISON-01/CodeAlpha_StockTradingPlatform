package com.codealpha.trading.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private String transactionId;
    private String userId;
    private String ticker;
    private TransactionType type;
    private int quantity;
    private BigDecimal pricePerShare;
    private BigDecimal totalValue;
    private LocalDateTime timestamp;
    private TransactionStatus status;

    public Transaction() {}

    public Transaction(String transactionId, String userId, String ticker,
                       TransactionType type, int quantity, BigDecimal pricePerShare,
                       BigDecimal totalValue, LocalDateTime timestamp, TransactionStatus status) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.ticker = ticker;
        this.type = type;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalValue = totalValue;
        this.timestamp = timestamp;
        this.status = status;
    }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getPricePerShare() { return pricePerShare; }
    public void setPricePerShare(BigDecimal pricePerShare) { this.pricePerShare = pricePerShare; }

    public BigDecimal getTotalValue() { return totalValue; }
    public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }
}
