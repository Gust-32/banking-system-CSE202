package bw.bank.model;

import java.time.LocalDateTime;

public class Transaction {
    private final String accountNumber;
    private final String type;          // DEPOSIT, WITHDRAWAL, INTEREST
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime date;

    public Transaction(String accountNumber, String type, double amount, double balanceAfter) {
        this(accountNumber, type, amount, balanceAfter, LocalDateTime.now());
    }

    public Transaction(String accountNumber, String type, double amount,
                       double balanceAfter, LocalDateTime date) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.date = date;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public LocalDateTime getDate() { return date; }
}
