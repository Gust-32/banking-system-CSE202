package bw.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import bw.bank.controller.AccountController;
import bw.bank.controller.CustomerController;
import bw.bank.model.Account;
import bw.bank.model.Customer;

public class BankingIntegrationTest {

    @Test
    void fullFlow() throws Exception {
        AccountController ac = new AccountController();
        CustomerController cc = new CustomerController();
        ac.start();

        Customer c = cc.register("Test", "User", "Gaborone");
        Account inv = ac.open(c, "INVESTMENT", 1000, null, null);
        Account sav = ac.open(c, "SAVINGS", 2000, null, null);

        ac.deposit(inv, 500);
        ac.withdraw(inv, 200);
        assertThrows(UnsupportedOperationException.class, () -> ac.withdraw(sav, 10));

        ac.payInterest(c);
        assertEquals(1300 * 1.05, inv.getBalance(), 0.001);   // 5% on 1300
        assertEquals(2000 * 1.0005, sav.getBalance(), 0.001); // 0.05% on 2000

        Customer reloaded = cc.find(c.getCustomerId());
        assertEquals(2, reloaded.getAccounts().size());
        Account saved = reloaded.getAccounts().stream()
                .filter(a -> a.getAccountNumber().equals(inv.getAccountNumber()))
                .findFirst().get();
        assertEquals(inv.getBalance(), saved.getBalance(), 0.001);
        assertEquals(4, ac.history(inv).size());   // open, deposit, withdrawal, interest
    }
}