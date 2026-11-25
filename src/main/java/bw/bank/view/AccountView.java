package bw.bank.view;

import bw.bank.controller.AccountController;
import bw.bank.model.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class AccountView extends VBox {
    private interface Action { void run() throws Exception; }
    private interface AmountAction { void run(Account a, double amount) throws Exception; }

    private final AccountController controller = new AccountController();
    private final Customer customer;
    private final ListView<Account> accounts = new ListView<>();
    private final ListView<Transaction> history = new ListView<>();
    private final Label total = new Label();
    private final Label message = new Label();

    // teller = true: can also open accounts and pay interest.
    // A customer only sees their own accounts.
    public AccountView(Customer customer, boolean teller, Runnable onBack) {
        this.customer = customer;
        getStyleClass().add("app-bg");

        // ---- total balance
        Label totalTitle = new Label("TOTAL BALANCE");
        totalTitle.getStyleClass().add("total-label");
        total.getStyleClass().add("total-amount");
        VBox totalCard = new VBox(2, totalTitle, total);
        totalCard.getStyleClass().add("total-card");

        // ---- accounts list
        accounts.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Account a, boolean empty) {
                super.updateItem(a, empty);
                if (empty || a == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(a.getAccountType());
                badge.getStyleClass().addAll("badge", "badge-" + a.getAccountType().toLowerCase());
                Label number = new Label(a.getAccountNumber());
                number.getStyleClass().add("acc-number");
                Label branch = new Label(a.getBranch());
                branch.getStyleClass().add("muted");
                Label balance = new Label(Theme.money(a.getBalance()));
                balance.getStyleClass().add("acc-balance");
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                HBox row = new HBox(12, badge, new VBox(1, number, branch), spacer, balance);
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
                setText(null);
            }
        });
        accounts.setPlaceholder(new Label("No accounts yet"));
        accounts.setPrefHeight(150);
        accounts.getSelectionModel().selectedItemProperty().addListener((o, old, a) -> showHistory(a));
        VBox accountsCard = Theme.card(teller ? "Accounts" : "Your accounts", accounts);

        // ---- transactions
        TextField amount = new TextField();
        amount.setPromptText("Enter an amount in BWP");
        Button deposit = Theme.button("Deposit", "btn-deposit");
        deposit.setOnAction(e -> withSelected("Deposit", amount, (a, amt) -> controller.deposit(a, amt)));
        Button withdraw = Theme.button("Withdraw", "btn-withdraw");
        withdraw.setOnAction(e -> withSelected("Withdraw", amount, (a, amt) -> controller.withdraw(a, amt)));
        HBox buttons = new HBox(10, deposit, withdraw);
        if (teller) {
            Button interest = Theme.button("Pay monthly interest", "btn-interest");
            interest.setOnAction(e -> run(() -> {
                controller.payInterest(customer);
                Theme.say(message, "Monthly interest paid to all interest-bearing accounts", true);
            }));
            buttons.getChildren().add(interest);
        }
        VBox transactCard = Theme.card("Make a transaction",
                Theme.labeled("AMOUNT", amount), buttons, message);

        // ---- history
        history.setPlaceholder(new Label("Select an account to see its transactions"));
        history.setPrefHeight(170);
        history.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Transaction t, boolean empty) {
                super.updateItem(t, empty);
                if (empty || t == null) { setGraphic(null); setText(null); return; }
                String type = t.getType();
                Label kind = new Label(type.charAt(0) + type.substring(1).toLowerCase());
                kind.getStyleClass().add("tx-" + type.toLowerCase());
                Label when = new Label(t.getDate().toString().substring(0, 16).replace('T', ' '));
                when.getStyleClass().add("muted");
                String sign = type.equals("WITHDRAWAL") ? "-" : "+";
                Label amt = new Label(sign + String.format("%,.2f", t.getAmount()));
                amt.getStyleClass().add("tx-" + type.toLowerCase());
                Label after = new Label("Balance " + String.format("%,.2f", t.getBalanceAfter()));
                after.getStyleClass().add("muted");
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                HBox row = new HBox(10, new VBox(1, kind, when), spacer, new VBox(1, amt, after));
                row.setAlignment(Pos.CENTER_LEFT);
                ((VBox) row.getChildren().get(2)).setAlignment(Pos.CENTER_RIGHT);
                setGraphic(row);
                setText(null);
            }
        });
        VBox historyCard = Theme.card("Recent transactions", history);

        VBox body = new VBox(14, totalCard, accountsCard);

        // ---- open account (teller only)
        if (teller) {
            ChoiceBox<String> type = new ChoiceBox<>(
                    FXCollections.observableArrayList("SAVINGS", "INVESTMENT", "CHEQUE"));
            type.setValue("SAVINGS");
            type.setMaxWidth(Double.MAX_VALUE);
            TextField opening = new TextField();
            opening.setPromptText("Opening deposit in BWP");
            TextField employer = new TextField();
            employer.setPromptText("Employer name");
            TextField employerAddr = new TextField();
            employerAddr.setPromptText("Employer address");
            VBox employerBox = new VBox(10, Theme.labeled("EMPLOYER", employer),
                    Theme.labeled("EMPLOYER ADDRESS", employerAddr));
            employerBox.setVisible(false);
            employerBox.setManaged(false);
            type.valueProperty().addListener((o, old, now) -> {
                boolean cheque = "CHEQUE".equals(now);
                employerBox.setVisible(cheque);
                employerBox.setManaged(cheque);
            });
            Button open = Theme.button("Open account", "btn-primary");
            open.setOnAction(e -> run(() -> {
                controller.open(customer, type.getValue(), Double.parseDouble(opening.getText().trim()),
                        employer.getText(), employerAddr.getText());
                opening.clear();
                employer.clear();
                employerAddr.clear();
                Theme.say(message, "Account opened", true);
            }));
            body.getChildren().add(Theme.card("Open a new account",
                    Theme.labeled("ACCOUNT TYPE", type), Theme.labeled("OPENING DEPOSIT", opening),
                    employerBox, open));
        }

        body.getChildren().addAll(transactCard, historyCard);

        Button back = Theme.button(teller ? "Back to customers" : "Log out", "btn-ghost");
        back.setOnAction(e -> onBack.run());
        body.getChildren().add(back);
        body.setPadding(new Insets(18));

        String welcome = teller ? "Account desk" : "Welcome, " + customer.getFirstName() + "!";
        String sub = teller
                ? "Serving " + customer.getFirstName() + " " + customer.getSurname()
                    + " (" + customer.getCustomerId() + ")"
                : "Customer ID: " + customer.getCustomerId();
        getChildren().addAll(Theme.header(welcome, sub), body);
        refresh();
    }

    private void withSelected(String verb, TextField amountField, AmountAction action) {
        Account a = accounts.getSelectionModel().getSelectedItem();
        if (a == null) { Theme.say(message, "Select an account first", false); return; }
        double amt;
        try { amt = Double.parseDouble(amountField.getText().trim()); }
        catch (NumberFormatException ex) { Theme.say(message, "Enter a valid amount", false); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                verb + " " + Theme.money(amt) + " on " + a.getAccountNumber() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Please confirm");
        Theme.style(confirm.getDialogPane());
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        run(() -> {
            action.run(a, amt);
            Theme.say(message, verb + " of " + Theme.money(amt) + " completed", true);
            amountField.clear();
        });
    }

    private void run(Action action) {
        try { action.run(); }
        catch (NumberFormatException ex) { Theme.say(message, "Enter a valid amount", false); }
        catch (Exception ex) { Theme.say(message, ex.getMessage(), false); }
        refresh();
    }

    private void refresh() {
        int selected = accounts.getSelectionModel().getSelectedIndex();
        accounts.setItems(FXCollections.observableArrayList(customer.getAccounts()));
        accounts.refresh();
        if (selected >= 0 && selected < accounts.getItems().size())
            accounts.getSelectionModel().select(selected);
        total.setText(Theme.money(controller.totalBalance(customer)));
    }

    private void showHistory(Account a) {
        history.getItems().clear();
        if (a == null) return;
        try {
            history.setItems(FXCollections.observableArrayList(controller.history(a)));
        } catch (Exception ex) { Theme.say(message, ex.getMessage(), false); }
    }
}
