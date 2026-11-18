package bw.bank.controller;

import bw.bank.dao.UserCredentialsDAO;
import bw.bank.model.UserCredentials;
import java.sql.SQLException;

public class LoginController {
    private final UserCredentialsDAO dao = new UserCredentialsDAO();

    // creates the default teller login the first time the app runs
    public void start() throws SQLException {
        if (dao.findByUsername("teller") == null)
            dao.save(UserCredentials.create("teller", "teller123", UserCredentials.TELLER, null));
    }

    public UserCredentials login(String username, String password) throws SQLException {
        UserCredentials u = dao.findByUsername(username == null ? "" : username.trim());
        // same message for both cases so it does not reveal which one was wrong
        if (u == null || !u.verify(password))
            throw new IllegalArgumentException("Invalid username or password");
        return u;
    }
}
