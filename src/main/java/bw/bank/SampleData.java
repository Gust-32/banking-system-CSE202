package bw.bank;

import bw.bank.controller.AccountController;
import bw.bank.controller.LoginController;
import bw.bank.controller.SampleDataLoader;

// Optional: loads the sample data without starting the GUI. The app also does this
// automatically the first time it runs, and never loads the samples twice.
public class SampleData {
    public static void main(String[] args) throws Exception {
        new AccountController().start();
        new LoginController().start();
        boolean added = new SampleDataLoader().seedIfNeeded();
        System.out.println(added ? "Inserted 10 customers with accounts"
                                 : "Sample data is already in the database");
    }
}
