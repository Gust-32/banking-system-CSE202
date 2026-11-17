package bw.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import bw.bank.model.Account;
import bw.bank.model.ChequeAccount;
import bw.bank.model.Customer;
import bw.bank.model.InvestmentAccount;
import bw.bank.model.SavingsAccount;

public class AccountDAO {

    public void save(Account a) throws SQLException {
        String sql = "INSERT INTO accounts VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getAccountNumber());
            ps.setString(2, a.getOwner().getCustomerId());
            ps.setString(3, a.getAccountType());
            ps.setString(4, a.getBranch());
            ps.setDouble(5, a.getBalance());
            if (a instanceof ChequeAccount ch) {
                ps.setString(6, ch.getEmployer());
                ps.setString(7, ch.getEmployerAddress());
            } else {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            }
            ps.executeUpdate();
        }
    }

    public List<Account> findByCustomer(Customer owner) throws SQLException {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE customer_id = ?";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, owner.getCustomerId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs, owner));
        }
        return list;
    }

    public void updateBalance(String accountNumber, double balance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, balance);
            ps.setString(2, accountNumber);
            ps.executeUpdate();
        }
    }

    public void delete(String accountNumber) throws SQLException {
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        }
    }

    // makes new account numbers continue after the highest saved one
    public void syncCounter() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTR(account_number, 4) AS INTEGER)) FROM accounts";
        try (Connection con = DatabaseConnection.get();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) Account.syncCounter(rs.getInt(1));
        }
    }

    private Account map(ResultSet rs, Customer owner) throws SQLException {
        String number = rs.getString("account_number");
        String branch = rs.getString("branch");
        double balance = rs.getDouble("balance");
        return switch (rs.getString("type")) {
            case "SAVINGS"    -> new SavingsAccount(owner, branch, balance, number);
            case "INVESTMENT" -> new InvestmentAccount(owner, branch, balance, number);
            case "CHEQUE"     -> new ChequeAccount(owner, branch, balance, number,
                                     rs.getString("employer"), rs.getString("employer_address"));
            default -> throw new SQLException("Unknown account type");
        };
    }
}