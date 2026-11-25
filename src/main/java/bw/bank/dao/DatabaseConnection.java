package bw.bank.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // the database file is bank.db unless the "bank.db" system property says otherwise (tests use their own file)
    private static String url() { return "jdbc:sqlite:" + System.getProperty("bank.db", "bank.db"); }

    public interface Work { void run(Connection con) throws SQLException; }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(url());
    }

    // runs several statements as one unit: all are saved, or none are
    public static void inTransaction(Work work) throws SQLException {
        try (Connection con = get()) {
            con.setAutoCommit(false);
            try {
                work.run(con);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public static void init() {
        String customers = """
            CREATE TABLE IF NOT EXISTS customers (
                customer_id TEXT PRIMARY KEY,
                first_name  TEXT NOT NULL,
                surname     TEXT NOT NULL,
                address     TEXT)""";
        String users = """
            CREATE TABLE IF NOT EXISTS users (
                username      TEXT PRIMARY KEY,
                role          TEXT NOT NULL,
                customer_id   TEXT REFERENCES customers(customer_id),
                salt          TEXT NOT NULL,
                password_hash TEXT NOT NULL)""";
        String accounts = """
            CREATE TABLE IF NOT EXISTS accounts (
                account_number   TEXT PRIMARY KEY,
                customer_id      TEXT NOT NULL REFERENCES customers(customer_id),
                type             TEXT NOT NULL,
                branch           TEXT,
                balance          REAL NOT NULL,
                employer         TEXT,
                employer_address TEXT)""";
        String transactions = """
            CREATE TABLE IF NOT EXISTS transactions (
                id             INTEGER PRIMARY KEY AUTOINCREMENT,
                account_number TEXT NOT NULL REFERENCES accounts(account_number),
                type           TEXT NOT NULL,
                amount         REAL NOT NULL,
                balance_after  REAL NOT NULL,
                date           TEXT NOT NULL)""";
        try (Connection c = get(); Statement s = c.createStatement()) {
            s.execute(customers);
            s.execute(users);
            s.execute(accounts);
            s.execute(transactions);
        } catch (SQLException e) {
            throw new RuntimeException("Database setup failed", e);
        }
    }
}
