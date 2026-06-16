package com.example.moneytransfer.dto.account;

import java.math.BigDecimal;

public class BalanceResponseDto {

    private Long accountId;
    private BigDecimal balance;
    private String currency;

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
