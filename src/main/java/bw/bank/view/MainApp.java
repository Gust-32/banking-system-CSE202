package bw.bank.view;

import bw.bank.controller.AccountController;
import bw.bank.controller.CustomerController;
import bw.bank.controller.LoginController;
import bw.bank.model.Customer;
import bw.bank.model.UserCredentials;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        new AccountController().start();   // creates the database tables
        new LoginController().start();     // creates the default teller login
        showLogin();
        stage.show();
    }

    private void showLogin() {
        stage.setTitle("Banking System - Login");
        stage.setScene(new Scene(new LoginView(this::onLogin), 340, 230));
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
        stage.setTitle("Banking System - Teller");
        stage.setScene(new Scene(new CustomerView(c -> showAccountScreen(c, true), this::showLogin), 380, 520));
    }

    private void showAccountScreen(Customer c, boolean teller) {
        stage.setTitle("Banking System - " + c.getFirstName() + " " + c.getSurname());
        Runnable back = teller ? this::showCustomerScreen : this::showLogin;
        ScrollPane scroll = new ScrollPane(new AccountView(c, teller, back));
        scroll.setFitToWidth(true);
        stage.setScene(new Scene(scroll, 480, teller ? 760 : 560));
    }

    public static void main(String[] args) { launch(args); }
}
