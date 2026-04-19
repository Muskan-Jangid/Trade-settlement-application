package com.fintech.settlement.exception;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String accountId, java.math.BigDecimal required, java.math.BigDecimal available) {
        super("Account %s has insufficient funds: required %.4f, available %.4f"
                .formatted(accountId, required, available));
    }
}
