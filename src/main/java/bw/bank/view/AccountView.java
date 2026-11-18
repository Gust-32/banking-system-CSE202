package bw.bank.view;

import java.util.stream.Collectors;

import bw.bank.controller.AccountController;
import bw.bank.model.Account;
import bw.bank.model.Customer;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class AccountView extends VBox {
    private interface Action { void run() throws Exception; }
    private interface AccountAction { void run(Account a) throws Exception; }

    private final AccountController controller = new AccountController();
    private final Customer customer;
    private final ListView<Account> accounts = new ListView<>();
    private final ListView<String> history = new ListView<>();
    private final Label message = new Label();

    public AccountView(Customer customer, Runnable onBack) {
        this.customer = customer;
        setSpacing(8);
        setPadding(new Insets(15));

        accounts.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Account a, boolean empty) {
                super.updateItem(a, empty);
                setText(empty || a == null ? null : a.getAccountNumber() + " | "
                        + a.getAccountType() + " | BWP " + String.format("%.2f", a.getBalance()));
            }
        });
        accounts.getSelectionModel().selectedItemProperty().addListener((o, old, a) -> showHistory(a));
        accounts.setPrefHeight(130);
        history.setPrefHeight(130);

        ChoiceBox<String> type = new ChoiceBox<>(
                FXCollections.observableArrayList("SAVINGS", "INVESTMENT", "CHEQUE"));
        type.setValue("SAVINGS");
        TextField opening = new TextField();
        opening.setPromptText("Opening deposit (BWP)");
        TextField employer = new TextField();
        employer.setPromptText("Employer (cheque only)");
        TextField employerAddr = new TextField();
        employerAddr.setPromptText("Employer address (cheque only)");
        Button open = new Button("Open account");
        open.setOnAction(e -> run(() -> {
            controller.open(customer, type.getValue(), Double.parseDouble(opening.getText()),
                    employer.getText(), employerAddr.getText());
            message.setText("Account opened");
        }));

        TextField amount = new TextField();
        amount.setPromptText("Amount (BWP)");
        Button deposit = new Button("Deposit");
        deposit.setOnAction(e -> withSelected(a ->
                controller.deposit(a, Double.parseDouble(amount.getText()))));
        Button withdraw = new Button("Withdraw");
        withdraw.setOnAction(e -> withSelected(a ->
                controller.withdraw(a, Double.parseDouble(amount.getText()))));
        Button interest = new Button("Pay monthly interest");
        interest.setOnAction(e -> run(() -> {
            controller.payInterest(customer);
            message.setText("Interest paid");
        }));
        Button back = new Button("Back");
        back.setOnAction(e -> onBack.run());

        getChildren().addAll(new Label("Accounts for " + customer.getFirstName() + " "
                        + customer.getSurname()),
                accounts, new Label("Open new account"), type, opening, employer, employerAddr, open,
                new Separator(), amount, deposit, withdraw, interest,
                new Label("Transaction history"), history, message, back);
        refresh();
    }

    private void run(Action action) {
        try { action.run(); }
        catch (NumberFormatException ex) { message.setText("Enter a valid amount"); }
        catch (Exception ex) { message.setText(ex.getMessage()); }
        refresh();
    }

    private void withSelected(AccountAction action) {
        Account a = accounts.getSelectionModel().getSelectedItem();
        if (a == null) { message.setText("Select an account first"); return; }
        run(() -> {
            action.run(a);
            message.setText("Done");
        });
    }

    private void refresh() {
        accounts.setItems(FXCollections.observableArrayList(customer.getAccounts()));
        accounts.refresh();
    }

    private void showHistory(Account a) {
        history.getItems().clear();
        if (a == null) return;
        try {
            history.setItems(FXCollections.observableArrayList(
                    controller.history(a).stream()
                            .map(t -> t.getDate().toString().substring(0, 16) + "  "
                                    + t.getType() + "  " + String.format("%.2f", t.getAmount()))
                            .collect(Collectors.toList())));
        } catch (Exception ex) { message.setText(ex.getMessage()); }
    }
}