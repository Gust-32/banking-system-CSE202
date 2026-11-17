package bw.bank.controller;

import java.sql.SQLException;

import bw.bank.dao.AccountDAO;
import bw.bank.dao.CustomerDAO;
import bw.bank.model.Account;
import bw.bank.model.Customer;

public class CustomerController {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    public Customer register(String firstName, String surname, String address) throws SQLException {
        if (firstName == null || firstName.isBlank() || surname == null || surname.isBlank())
            throw new IllegalArgumentException("First name and surname are required");
        String id = "CUS" + (1000 + customerDAO.findAll().size() + 1);
        Customer c = new Customer(id, firstName.trim(), surname.trim(), address);
        customerDAO.save(c);
        return c;
    }

    // loads the customer together with all their accounts
    public Customer find(String customerId) throws SQLException {
        Customer c = customerDAO.findById(customerId);
        if (c == null) throw new IllegalArgumentException("No customer with ID " + customerId);
        for (Account a : accountDAO.findByCustomer(c)) c.addAccount(a);
        return c;
    }
}