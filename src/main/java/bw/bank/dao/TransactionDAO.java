package bw.bank.dao;

import bw.bank.model.Transaction;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void save(Connection con, Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, type, amount, balance_after, date) "
                   + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getAccountNumber());
            ps.setString(2, t.getType());
            ps.setDouble(3, t.getAmount());
            ps.setDouble(4, t.getBalanceAfter());
            ps.setString(5, t.getDate().toString());
            ps.executeUpdate();
        }
    }

    public void save(Transaction t) throws SQLException {
        try (Connection con = DatabaseConnection.get()) { save(con, t); }
    }

    public List<Transaction> findByAccount(String accountNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY id";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(rs.getString("account_number"), rs.getString("type"),
                        rs.getDouble("amount"), rs.getDouble("balance_after"),
                        LocalDateTime.parse(rs.getString("date"))));
            }
        }
        return list;
    }
}
