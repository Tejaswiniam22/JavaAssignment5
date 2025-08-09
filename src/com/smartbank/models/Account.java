package com.smartbank.models;


import com.smartbank.util.Logger;
public abstract class Account implements Logger {
    protected String accountNumber;
    protected String customerName;
    protected double balance;

    public Account(String accountNumber, String customerName, double balance) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.balance = balance;
    }

    public abstract double calculateMonthlyInterest();

    public void printAccountDetails() {
        System.out.println(this.toString());
    }

    @Override
    public String toString() {
        return String.format("%s | %s | Balance: %.2f", accountNumber, customerName, balance);
    }

    public synchronized boolean withdraw(double amount) {
        if (amount <= 0) {
            logInfo("Withdraw failed: invalid amount " + amount);
            return false;
        }
        if (balance >= amount) {
            balance -= amount;
            logInfo("Withdrawn " + amount + ", new balance: " + balance);
            return true;
        } else {
            logInfo("Withdraw failed: insufficient funds. Requested: " + amount + " Available: " + balance);
            return false;
        }
    }

    public synchronized void deposit(double amount) {
        if (amount <= 0) {
            logInfo("Deposit failed: invalid amount " + amount);
            return;
        }
        balance += amount;
        logInfo("Deposited " + amount + ", new balance: " + balance);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public double getBalance() { return balance; }
}