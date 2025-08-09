package com.smartbank.models;

public class CurrentAccount extends Account {
    private final double overdraftLimit;

    public CurrentAccount(String accountNumber, String customerName, double balance, double overdraftLimit) {
        super(accountNumber, customerName, balance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public double calculateMonthlyInterest() {
        double annual = AccountType.CURRENT.getInterestRate();
        return (balance * annual / 100.0) / 12.0;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }
}
