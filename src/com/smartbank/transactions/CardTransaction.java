package com.smartbank.transactions;

import com.smartbank.models.Account;
import com.smartbank.util.Logger;

public class CardTransaction implements TransactionProcessor, Logger {
    private final Account account;
    private final String cardNumber;
    private final double cashbackPercent;

    public CardTransaction(Account account, String cardNumber) {
        this(account, cardNumber, 1.0); // default 1% cashback
    }

    public CardTransaction(Account account, String cardNumber, double cashbackPercent) {
        this.account = account;
        this.cardNumber = cardNumber;
        this.cashbackPercent = cashbackPercent;
    }

    @Override
    public void process(double amount) {
        if (!TransactionProcessor.validate(amount)) {
            logInfo("Card process failed: invalid amount " + amount);
            return;
        }
        logInfo("Processing Card (" + mask(cardNumber) + ") amount " + amount + " for account " + account.getAccountNumber());
        if (account.withdraw(amount)) {
            // apply cashback
            double cb = amount * cashbackPercent / 100.0;
            account.deposit(cb);
            logInfo("Applied cashback " + cashbackPercent + "% => " + cb);
            printReceipt();
        } else {
            logInfo("Card process failed due to insufficient funds.");
        }
    }

    @Override
    public boolean refund(double amount) {
        if (!TransactionProcessor.validate(amount)) {
            logInfo("Card refund invalid amount " + amount);
            return false;
        }
        account.deposit(amount);
        logInfo("Card refund of " + amount + " completed for account " + account.getAccountNumber());
        return true;
    }

    private String mask(String card) {
        if (card == null || card.length() < 4) return "****";
        return "****-****-****-" + card.substring(card.length()-4);
    }
}