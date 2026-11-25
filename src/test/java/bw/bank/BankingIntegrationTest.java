package bw.bank;

import bw.bank.controller.AccountController;
import bw.bank.controller.CustomerController;
import bw.bank.controller.LoginController;
import bw.bank.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class BankingIntegrationTest {

    // use a separate database file so the demo data in bank.db is never touched
    static { System.setProperty("bank.db", "target/test-bank.db"); }

    @Test
    void fullFlow() throws Exception {
        AccountController ac = new AccountController();
        CustomerController cc = new CustomerController();
        LoginController lc = new LoginController();
        ac.start();
        lc.start();

        // register a customer together with a login, then log in as that customer
        String username = "test" + System.nanoTime();
        Customer c = cc.register("Test", "User", "Gaborone", username, "secret123");
        UserCredentials login = lc.login(username, "secret123");
        assertEquals(c.getCustomerId(), login.getCustomerId());
        assertThrows(IllegalArgumentException.class, () -> lc.login(username, "wrong"));
        assertTrue(lc.login("teller", "teller123").isTeller());

        // open accounts and apply the opening rules
        Account inv = ac.open(c, "INVESTMENT", 1000, null, null);
        Account sav = ac.open(c, "SAVINGS", 2000, null, null);
        assertThrows(IllegalArgumentException.class, () -> ac.open(c, "INVESTMENT", 499.99, null, null));
        assertThrows(IllegalArgumentException.class, () -> ac.open(c, "CHEQUE", 100, "", ""));

        // deposits, withdrawals and the savings rule
        ac.deposit(inv, 500);
        ac.withdraw(inv, 200);
        assertThrows(UnsupportedOperationException.class, () -> ac.withdraw(sav, 10));
        assertThrows(IllegalArgumentException.class, () -> ac.withdraw(inv, 99999));

        // monthly interest: 5% on investment, 0.05% on savings
        ac.payInterest(c);
        assertEquals(1300 * 1.05, inv.getBalance(), 0.001);
        assertEquals(2000 * 1.0005, sav.getBalance(), 0.001);

        // everything survives a reload from the database
        Customer reloaded = cc.find(c.getCustomerId());
        assertEquals(2, reloaded.getAccounts().size());
        Account saved = reloaded.getAccounts().stream()
                .filter(a -> a.getAccountNumber().equals(inv.getAccountNumber()))
                .findFirst().get();
        assertEquals(inv.getBalance(), saved.getBalance(), 0.001);

        // history: open, deposit, withdrawal, interest, each with the resulting balance
        List<Transaction> history = ac.history(inv);
        assertEquals(4, history.size());
        assertEquals(inv.getBalance(), history.get(3).getBalanceAfter(), 0.001);
    }
}
