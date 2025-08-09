package com.smartbank.models;

public class SavingsAccount extends Account {

    public SavingsAccount(String accountNumber, String customerName, double balance) {
        super(accountNumber, customerName, balance);
    }

    @Override
    public double calculateMonthlyInterest() {
        double annual = AccountType.SAVINGS.getInterestRate();
        return (balance * annual / 100.0) / 12.0;
    }
    public void applyCashback(String type) {
        applyCashback(type, 0.5);
    }

    public void applyCashback(String type, double percent) {
        if (percent <= 0) {
            logInfo("No cashback applied: invalid percent");
            return;
        }
        double cashbackAmount = (balance * percent) / 100.0;
        balance += cashbackAmount;
        logInfo("Applied cashback of " + percent + "% for " + type + ", amount: " + cashbackAmount);
    }
}
