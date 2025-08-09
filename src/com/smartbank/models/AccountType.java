package com.smartbank.models;

public enum AccountType {
    SAVINGS(4.0),
    CURRENT(3.0),
    LOAN(10.0);

    private final double interestRate;

    AccountType(double interestRate) {
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }
}

