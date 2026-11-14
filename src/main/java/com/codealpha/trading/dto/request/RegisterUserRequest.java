package com.codealpha.trading.dto.request;

public class RegisterUserRequest {

    private String username;
    private String password;
    private String initialBalance;

    public RegisterUserRequest() {}

    public RegisterUserRequest(String username, String password, String initialBalance) {
        this.username = username;
        this.password = password;
        this.initialBalance = initialBalance;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getInitialBalance() { return initialBalance; }
    public void setInitialBalance(String initialBalance) { this.initialBalance = initialBalance; }
}
