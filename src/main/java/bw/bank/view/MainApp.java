package bw.bank.view;

import bw.bank.controller.AccountController;
import bw.bank.controller.CustomerController;
import bw.bank.controller.LoginController;
import bw.bank.controller.SampleDataLoader;
import bw.bank.model.Customer;
import bw.bank.model.UserCredentials;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        new AccountController().start();   // creates the database tables
        new LoginController().start();     // creates the default teller login
        new SampleDataLoader().seedIfNeeded();   // adds the 10 sample customers the first time only
        showLogin();
        stage.show();
    }

    private void showLogin() {
        stage.setTitle(Theme.BANK_NAME + " - Login");
        stage.setScene(Theme.scene(new LoginView(this::onLogin), 460, 540));
    }

    private void onLogin(UserCredentials user) {
        try {
            if (user.isTeller()) showCustomerScreen();
            else showAccountScreen(new CustomerController().find(user.getCustomerId()), false);
        } catch (Exception e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    private void showCustomerScreen() {
        stage.setTitle(Theme.BANK_NAME + " - Teller");
        stage.setScene(Theme.scene(Theme.scroll(
                new CustomerView(c -> showAccountScreen(c, true), this::showLogin)), 500, 760));
    }

    private void showAccountScreen(Customer c, boolean teller) {
        stage.setTitle(Theme.BANK_NAME + " - " + c.getFirstName() + " " + c.getSurname());
        Runnable back = teller ? this::showCustomerScreen : this::showLogin;
        stage.setScene(Theme.scene(Theme.scroll(new AccountView(c, teller, back)),
                560, teller ? 860 : 780));
    }

    public static void main(String[] args) { launch(args); }
}
