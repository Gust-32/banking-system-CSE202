package bw.bank.controller;

import bw.bank.dao.UserCredentialsDAO;
import bw.bank.model.Customer;
import java.sql.SQLException;

// Inserts 10 sample customers (each with one account and a login) the first time the
// application runs, so a new copy of the project always has data to demonstrate.
// Every sample customer logs in with their lowercase first name and the password "password1".
public class SampleDataLoader {
    private static final String MARKER_USER = "kabo";   // present once the samples are loaded
    private final UserCredentialsDAO userDAO = new UserCredentialsDAO();

    private static final String[][] PEOPLE = {
        {"Kabo", "Molefe", "Plot 12, Gaborone"},
        {"Neo", "Tau", "Plot 45, Francistown"},
        {"Lesego", "Kgosi", "Plot 8, Maun"},
        {"Tshepo", "Moeng", "Plot 31, Palapye"},
        {"Boitumelo", "Sebego", "Plot 77, Lobatse"},
        {"Thato", "Mokgosi", "Plot 5, Kasane"},
        {"Onalenna", "Dube", "Plot 19, Serowe"},
        {"Keabetswe", "Phiri", "Plot 62, Molepolole"},
        {"Mpho", "Ramotswa", "Plot 23, Selebi-Phikwe"},
        {"Gorata", "Seretse", "Plot 90, Jwaneng"}
    };
    private static final String[] TYPES = {"SAVINGS", "INVESTMENT", "CHEQUE"};

    // returns true if the samples were added, false if they were already there
    public boolean seedIfNeeded() throws SQLException {
        if (userDAO.findByUsername(MARKER_USER) != null) return false;
        CustomerController cc = new CustomerController();
        AccountController ac = new AccountController();
        for (int i = 0; i < PEOPLE.length; i++) {
            Customer c = cc.register(PEOPLE[i][0], PEOPLE[i][1], PEOPLE[i][2],
                    PEOPLE[i][0].toLowerCase(), "password1");
            String type = TYPES[i % 3];
            boolean cheque = type.equals("CHEQUE");
            ac.open(c, type, 1000 + i * 250,
                    cheque ? "Sample Employer " + (i + 1) : null,
                    cheque ? "Gaborone" : null);
        }
        return true;
    }
}
