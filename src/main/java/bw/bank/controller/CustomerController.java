package bw.bank.controller;

import bw.bank.dao.*;
import bw.bank.model.Account;
import bw.bank.model.Customer;
import bw.bank.model.UserCredentials;
import java.sql.SQLException;

public class CustomerController {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final UserCredentialsDAO userDAO = new UserCredentialsDAO();

    public Customer register(String firstName, String surname, String address,
                             String username, String password) throws SQLException {
        if (isBlank(firstName) || isBlank(surname))
            throw new IllegalArgumentException("First name and surname are required");
        if (isBlank(username))
            throw new IllegalArgumentException("A username is required");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters");
        if (userDAO.findByUsername(username.trim()) != null)
            throw new IllegalArgumentException("That username is already taken");

        String id = "CUS" + (1000 + customerDAO.findAll().size() + 1);
        Customer c = new Customer(id, firstName.trim(), surname.trim(), address);
        UserCredentials u = UserCredentials.create(username.trim(), password,
                UserCredentials.CUSTOMER, id);
        // customer and login are saved together or not at all
        DatabaseConnection.inTransaction(con -> {
            customerDAO.save(con, c);
            userDAO.save(con, u);
        });
        return c;
    }

    // loads the customer together with all their accounts
    public Customer find(String customerId) throws SQLException {
        Customer c = customerDAO.findById(customerId);
        if (c == null) throw new IllegalArgumentException("No customer with ID " + customerId);
        for (Account a : accountDAO.findByCustomer(c)) c.addAccount(a);
        return c;
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}
