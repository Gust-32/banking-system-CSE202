package bw.bank;

import bw.bank.controller.AccountController;
import bw.bank.controller.CustomerController;
import bw.bank.controller.LoginController;
import bw.bank.model.Customer;

// Run once to insert 10 sample customers (each with one account and a login).
// Every sample customer logs in with their username and the password "password1".
public class SampleData {
    public static void main(String[] args) throws Exception {
        AccountController ac = new AccountController();
        CustomerController cc = new CustomerController();
        ac.start();
        new LoginController().start();

        String[][] people = {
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
        String[] types = {"SAVINGS", "INVESTMENT", "CHEQUE"};

        for (int i = 0; i < people.length; i++) {
            Customer c = cc.register(people[i][0], people[i][1], people[i][2],
                    people[i][0].toLowerCase(), "password1");
            String type = types[i % 3];
            boolean cheque = type.equals("CHEQUE");
            ac.open(c, type, 1000 + i * 250,
                    cheque ? "Sample Employer " + (i + 1) : null,
                    cheque ? "Gaborone" : null);
        }
        System.out.println("Inserted " + people.length + " customers with accounts");
    }
}
