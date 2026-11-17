package bw.bank.model;

import java.time.LocalDateTime;

public class Transaction {
    private final String accountNumber;
    private final String type;
    private final double amount;
    private final LocalDateTime date;

    public Transaction(String accountNumber, String type, double amount) {
        this(accountNumber, type, amount, LocalDateTime.now());
    }

    public Transaction(String accountNumber, String type, double amount, LocalDateTime date) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.date = date;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getDate() { return date; }
}