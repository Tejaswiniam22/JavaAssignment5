package com.smartbank.transactions;

import com.smartbank.models.Account;
import com.smartbank.util.Logger;

public class UPITransaction implements TransactionProcessor, Logger {
    private final Account account;
    private final String upiId;

    public UPITransaction(Account account, String upiId) {
        this.account = account;
        this.upiId = upiId;
    }

    @Override
    public void process(double amount) {
        if (!TransactionProcessor.validate(amount)) {
            logInfo("UPI process failed: invalid amount " + amount);
            return;
        }
        logInfo("Processing UPI (" + upiId + ") amount " + amount + " for account " + account.getAccountNumber());
        if (account.withdraw(amount)) {
            printReceipt();
        } else {
            logInfo("UPI process failed due to insufficient funds.");
        }
    }

    @Override
    public boolean refund(double amount) {
        if (!TransactionProcessor.validate(amount)) {
            logInfo("UPI refund invalid amount " + amount);
            return false;
        }
        account.deposit(amount);
        logInfo("UPI refund of " + amount + " completed for account " + account.getAccountNumber());
        return true;
    }
}
