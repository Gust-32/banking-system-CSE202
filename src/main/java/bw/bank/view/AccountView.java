package bw.bank.view;

import bw.bank.controller.AccountController;
import bw.bank.model.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.stream.Collectors;

public class AccountView extends VBox {
    private interface Action { void run() throws Exception; }

    private final AccountController controller = new AccountController();
    private final Customer customer;
    private final ListView<Account> accounts = new ListView<>();
    private final ListView<String> history = new ListView<>();
    private final Label message = new Label();

    // teller = true: can also open accounts. A customer only sees their own accounts.
    public AccountView(Customer customer, boolean teller, Runnable onBack) {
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

        getChildren().addAll(new Label("Accounts for " + customer.getFirstName() + " "
                + customer.getSurname()), accounts);

        if (teller) {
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
            getChildren().addAll(new Label("Open new account"), type, opening, employer,
                    employerAddr, open, new Separator());
        }

        TextField amount = new TextField();
        amount.setPromptText("Amount (BWP)");
        Button deposit = new Button("Deposit");
        deposit.setOnAction(e -> withSelected("Deposit", amount, (a, amt) ->
                controller.deposit(a, amt)));
        Button withdraw = new Button("Withdraw");
        withdraw.setOnAction(e -> withSelected("Withdraw", amount, (a, amt) ->
                controller.withdraw(a, amt)));
        Button interest = new Button("Pay monthly interest");
        interest.setOnAction(e -> run(() -> {
            controller.payInterest(customer);
            message.setText("Interest paid");
        }));
        Button back = new Button(teller ? "Back" : "Log out");
        back.setOnAction(e -> onBack.run());

        getChildren().addAll(amount, deposit, withdraw);
        if (teller) getChildren().add(interest);
        getChildren().addAll(new Label("Transaction history"), history, message, back);
        refresh();
    }

    private interface AmountAction { void run(Account a, double amount) throws Exception; }

    private void withSelected(String verb, TextField amountField, AmountAction action) {
        Account a = accounts.getSelectionModel().getSelectedItem();
        if (a == null) { message.setText("Select an account first"); return; }
        double amt;
        try { amt = Double.parseDouble(amountField.getText()); }
        catch (NumberFormatException ex) { message.setText("Enter a valid amount"); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                verb + " BWP " + String.format("%.2f", amt) + " on " + a.getAccountNumber() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        run(() -> {
            action.run(a, amt);
            message.setText("Done");
        });
        showHistory(a);
    }

    private void run(Action action) {
        try { action.run(); }
        catch (NumberFormatException ex) { message.setText("Enter a valid amount"); }
        catch (Exception ex) { message.setText(ex.getMessage()); }
        refresh();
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
                                    + t.getType() + "  " + String.format("%.2f", t.getAmount())
                                    + "  (balance " + String.format("%.2f", t.getBalanceAfter()) + ")")
                            .collect(Collectors.toList())));
        } catch (Exception ex) { message.setText(ex.getMessage()); }
    }
}
