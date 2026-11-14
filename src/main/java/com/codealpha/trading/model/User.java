package com.codealpha.trading.model;

import java.math.BigDecimal;

public class User {

    private String userId;
    private String username;
    private String passwordHash;
    private BigDecimal balance;

    public User() {}

    public User(String userId, String username, String passwordHash, BigDecimal balance) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.balance = balance;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
