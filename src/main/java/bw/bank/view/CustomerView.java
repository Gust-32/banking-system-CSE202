package bw.bank.view;

import bw.bank.controller.CustomerController;
import bw.bank.model.Customer;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.function.Consumer;

public class CustomerView extends VBox {
    private final CustomerController controller = new CustomerController();
    private final TextField firstName = new TextField();
    private final TextField surname = new TextField();
    private final TextField address = new TextField();
    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final TextField customerId = new TextField();
    private final Label message = new Label();

    public CustomerView(Consumer<Customer> onCustomerFound, Runnable onLogout) {
        getStyleClass().add("app-bg");
        firstName.setPromptText("e.g. Thabo");
        surname.setPromptText("e.g. Seboko");
        address.setPromptText("e.g. PO Box 654, Gaborone");
        username.setPromptText("Username the customer will log in with");
        password.setPromptText("At least 6 characters");
        customerId.setPromptText("e.g. CUS1001");

        Button register = Theme.button("Register customer", "btn-primary");
        register.setOnAction(e -> {
            try {
                Customer c = controller.register(firstName.getText(), surname.getText(),
                        address.getText(), username.getText(), password.getText());
                customerId.setText(c.getCustomerId());
                Theme.say(message, "Registered " + c.getFirstName() + " "
                        + c.getSurname() + ". Customer ID: " + c.getCustomerId(), true);
                password.clear();
            } catch (Exception ex) { Theme.say(message, ex.getMessage(), false); }
        });

        Button find = Theme.button("Open customer", "btn-primary");
        find.setOnAction(e -> {
            try {
                onCustomerFound.accept(controller.find(customerId.getText().trim()));
            } catch (Exception ex) { Theme.say(message, ex.getMessage(), false); }
        });

        Button logout = Theme.button("Log out", "btn-ghost");
        logout.setOnAction(e -> onLogout.run());

        VBox newCustomer = Theme.card("Register a new customer",
                Theme.labeled("FIRST NAME", firstName), Theme.labeled("SURNAME", surname),
                Theme.labeled("ADDRESS", address),
                Theme.labeled("LOGIN USERNAME", username), Theme.labeled("LOGIN PASSWORD", password),
                register);
        VBox existing = Theme.card("Find an existing customer",
                Theme.labeled("CUSTOMER ID", customerId), find);

        VBox body = new VBox(14, newCustomer, existing, message, logout);
        body.setPadding(new Insets(18));
        getChildren().addAll(Theme.header("Welcome, Teller!",
                "Register customers and manage their accounts."), body);
    }
}
