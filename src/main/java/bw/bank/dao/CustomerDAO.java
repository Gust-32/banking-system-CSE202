package bw.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import bw.bank.model.Customer;

public class CustomerDAO {

    public void save(Customer c) throws SQLException {
        String sql = "INSERT INTO customers VALUES (?,?,?,?)";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCustomerId());
            ps.setString(2, c.getFirstName());
            ps.setString(3, c.getSurname());
            ps.setString(4, c.getAddress());
            ps.executeUpdate();
        }
    }

    public Customer findById(String id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        }
    }

    public List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.get();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM customers")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void update(Customer c) throws SQLException {
        String sql = "UPDATE customers SET first_name=?, surname=?, address=? WHERE customer_id=?";
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getSurname());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getCustomerId());
            ps.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        try (Connection con = DatabaseConnection.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(rs.getString("customer_id"), rs.getString("first_name"),
                            rs.getString("surname"), rs.getString("address"));
    }
}