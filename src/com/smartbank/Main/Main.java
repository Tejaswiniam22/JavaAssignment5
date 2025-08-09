package com.smartbank.Main;

import com.smartbank.models.Account;
import com.smartbank.models.AccountType;
import com.smartbank.models.CurrentAccount;
import com.smartbank.models.SavingsAccount;
import com.smartbank.transactions.CardTransaction;
import com.smartbank.transactions.TransactionProcessor;
import com.smartbank.transactions.UPITransaction;
import com.smartbank.util.InterestCalculator;
import com.smartbank.util.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to " + Utils.BANK_NAME + " (IFSC: " + Utils.IFSC_CODE + ")\n");


        SavingsAccount sav = new SavingsAccount("S001", "Alice", 10000.00);
        CurrentAccount cur = new CurrentAccount("C001", "Bob", 5000.00, 2000.00);
        Account upcasted = new SavingsAccount("S002", "Charlie", 8000.00);

        if (upcasted instanceof SavingsAccount) {
            SavingsAccount down = (SavingsAccount) upcasted;
            down.applyCashback("welcomeCashback", 0.25);
        }

        sav.printAccountDetails();
        cur.printAccountDetails();
        System.out.printf("Savings monthly interest: %.4f%n", sav.calculateMonthlyInterest());
        System.out.printf("Current monthly interest: %.4f%n%n", cur.calculateMonthlyInterest());

        AccountType chosen = AccountType.SAVINGS;
        switch (chosen) {
            case SAVINGS:
                System.out.println("SAVINGS: Good for retail customers; interest on balance.");
                break;
            case CURRENT:
                System.out.println("CURRENT: Good for businesses; overdraft facility.");
                break;
            case LOAN:
                System.out.println("LOAN: Borrowing products; higher interest applied.");
                break;
        }

        System.out.println("\nAvailable account types:");
        for (AccountType t : AccountType.values()) {
            System.out.println(" - " + t + " (annual rate: " + t.getInterestRate() + "%)");
        }
        System.out.println();

        InterestCalculator simple = (p, r, y) -> p * r * y / 100.0;
        InterestCalculator compound = (p, r, y) -> p * (Math.pow(1 + r / 100.0, y) - 1.0);

        double sInterest = simple.calculate(1000, 5, 2);
        double cInterest = compound.calculate(1000, 5, 2);

        System.out.printf("Simple interest on 1000 @5%% for 2y = %.2f%n", sInterest);
        System.out.printf("Compound interest on 1000 @5%% for 2y = %.2f%n%n", cInterest);

        Utils.printMessages("Starting transactions...", "All logs will be printed below.");

        List<TransactionProcessor> txs = new ArrayList<>();
        txs.add(new UPITransaction(sav, "alice@upi"));
        txs.add(new CardTransaction(sav, "4111111111111111"));
        txs.add(new UPITransaction(cur, "bob@upi"));
        txs.add(new CardTransaction(cur, "5500000000000004", 0.75));
        System.out.println("\n--- Processing transactions ---");
        txs.forEach(tp -> tp.process(500)); // process 500 on each

        System.out.println("\n--- Stream queries ---");

        System.out.println("Classes that successfully processed a refund (refund 50):");
        txs.stream()
                .filter(tp -> {
                    try {
                        return tp.refund(50); // performing refund; true => success
                    } catch (Exception e) {
                        return false;
                    }
                })
                .map(tp -> tp.getClass().getSimpleName())
                .distinct()
                .forEach(System.out::println);

        long upiCount = txs.stream().filter(tp -> tp instanceof UPITransaction).count();
        System.out.println("Number of UPITransaction objects: " + upiCount);

        System.out.println("Transaction classes (sorted):");
        txs.stream()
                .map(tp -> tp.getClass().getSimpleName())
                .distinct()
                .sorted()
                .forEach(System.out::println);

        sav.applyCashback("grocery");
        sav.applyCashback("specialPromo", 2.0);

        System.out.println("\nFinal account states:");
        sav.printAccountDetails();
        cur.printAccountDetails();

        handleUserChoice(args);
    }

    private static void handleUserChoice(String[] args) {
        Scanner sc = new Scanner(System.in);
        String accountChoice = null;
        String txMode = null;

        if (args != null && args.length >= 2) {
            accountChoice = args[0];
            txMode = args[1];
            System.out.println("\n(Command-line) chosen account: " + accountChoice + ", tx mode: " + txMode);
        } else {
            System.out.print("\nEnter account type to create (SAVINGS/CURRENT) or press Enter to skip: ");
            accountChoice = sc.nextLine().trim();
            if (!accountChoice.isEmpty()) {
                System.out.print("Enter transaction mode to simulate (UPI/CARD): ");
                txMode = sc.nextLine().trim();
            } else {
                System.out.println("Skipping interactive demo.");
                return;
            }
        }

        if ("SAVINGS".equalsIgnoreCase(accountChoice)) {
            SavingsAccount a = new SavingsAccount("SA-CLI-01", "CLIUser", 2000);
            System.out.println("Created: " + a);
            if ("UPI".equalsIgnoreCase(txMode)) {
                UPITransaction t = new UPITransaction(a, "cli@upi");
                t.process(250);
            } else if ("CARD".equalsIgnoreCase(txMode)) {
                CardTransaction t = new CardTransaction(a, "4000000000000002");
                t.process(250);
            }
        } else if ("CURRENT".equalsIgnoreCase(accountChoice)) {
            CurrentAccount a = new CurrentAccount("CA-CLI-01", "CLIUser", 1500, 1000);
            System.out.println("Created: " + a);
            if ("UPI".equalsIgnoreCase(txMode)) {
                UPITransaction t = new UPITransaction(a, "cli2@upi");
                t.process(300);
            } else if ("CARD".equalsIgnoreCase(txMode)) {
                CardTransaction t = new CardTransaction(a, "5100000000000010");
                t.process(300);
            }
        } else {
            System.out.println("Unknown account type: " + accountChoice);
        }
    }
}