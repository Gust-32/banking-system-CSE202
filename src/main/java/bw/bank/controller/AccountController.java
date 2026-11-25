package bw.bank.controller;

import bw.bank.dao.*;
import bw.bank.model.*;
import java.sql.SQLException;
import java.util.List;

public class AccountController {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private static final String BRANCH = "Gaborone Main";

    // call once when the app starts
    public void start() throws SQLException {
        DatabaseConnection.init();
        accountDAO.syncCounter();
    }

    public Account open(Customer c, String type, double deposit,
                        String employer, String employerAddress) throws SQLException {
        if (deposit < 0) throw new IllegalArgumentException("Opening deposit cannot be negative");
        Account a = switch (type) {
            case "SAVINGS"    -> new SavingsAccount(c, BRANCH, deposit);
            case "INVESTMENT" -> new InvestmentAccount(c, BRANCH, deposit);
            case "CHEQUE"     -> new ChequeAccount(c, BRANCH, deposit, employer, employerAddress);
            default -> throw new IllegalArgumentException("Unknown account type");
        };
        Transaction opening = deposit > 0
                ? new Transaction(a.getAccountNumber(), "DEPOSIT", deposit, a.getBalance()) : null;
        // account and its opening transaction are saved together or not at all
        DatabaseConnection.inTransaction(con -> {
            accountDAO.save(con, a);
            if (opening != null) transactionDAO.save(con, opening);
        });
        c.addAccount(a);              // only after the account passed its checks and was saved
        return a;
    }

    public void deposit(Account a, double amount) throws SQLException {
        a.deposit(amount);
        record(a, "DEPOSIT", amount);
    }

    public void withdraw(Account a, double amount) throws SQLException {
        if (!(a instanceof Withdrawable w))
            throw new UnsupportedOperationException("This account type does not allow withdrawals");
        w.withdraw(amount);
        record(a, "WITHDRAWAL", amount);
    }

    // monthly interest on every interest-bearing account the customer holds
    public void payInterest(Customer c) throws SQLException {
        for (Account a : c.getAccounts()) {
            if (a instanceof InterestBearing ib) {
                double interest = Math.round(ib.calculateMonthlyInterest() * 100) / 100.0;
                if (interest > 0) {
                    a.deposit(interest);
                    record(a, "INTEREST", interest);
                }
            }
        }
    }

    public double totalBalance(Customer c) {
        double sum = 0;
        for (Account a : c.getAccounts()) sum += a.getBalance();
        return sum;
    }

    public List<Transaction> history(Account a) throws SQLException {
        return transactionDAO.findByAccount(a.getAccountNumber());
    }

    // balance and transaction record are saved together or not at all
    private void record(Account a, String type, double amount) throws SQLException {
        Transaction t = new Transaction(a.getAccountNumber(), type, amount, a.getBalance());
        DatabaseConnection.inTransaction(con -> {
            accountDAO.updateBalance(con, a.getAccountNumber(), a.getBalance());
            transactionDAO.save(con, t);
        });
    }
}
