package bw.bank.view;

import bw.bank.controller.AccountController;
import bw.bank.model.Customer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        new AccountController().start();
        showCustomerScreen();
        stage.show();
    }

    private void showCustomerScreen() {
        stage.setTitle("Banking System");
        stage.setScene(new Scene(new CustomerView(this::showAccountScreen), 380, 420));
    }

    private void showAccountScreen(Customer c) {
        stage.setTitle("Banking System - " + c.getFirstName() + " " + c.getSurname());
        stage.setScene(new Scene(new AccountView(c, this::showCustomerScreen), 480, 720));
    }

    public static void main(String[] args) { launch(args); }
}