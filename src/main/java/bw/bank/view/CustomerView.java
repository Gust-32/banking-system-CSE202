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
        setSpacing(8);
        setPadding(new Insets(15));
        firstName.setPromptText("First name");
        surname.setPromptText("Surname");
        address.setPromptText("Address");
        username.setPromptText("Login username for the customer");
        password.setPromptText("Login password (min 6 characters)");
        customerId.setPromptText("Customer ID, e.g. CUS1001");

        Button register = new Button("Register customer");
        register.setOnAction(e -> {
            try {
                Customer c = controller.register(firstName.getText(), surname.getText(),
                        address.getText(), username.getText(), password.getText());
                customerId.setText(c.getCustomerId());
                message.setText("Registered. Customer ID: " + c.getCustomerId());
                password.clear();
            } catch (Exception ex) { message.setText(ex.getMessage()); }
        });

        Button find = new Button("Open customer");
        find.setOnAction(e -> {
            try {
                onCustomerFound.accept(controller.find(customerId.getText().trim()));
            } catch (Exception ex) { message.setText(ex.getMessage()); }
        });

        Button logout = new Button("Log out");
        logout.setOnAction(e -> onLogout.run());

        getChildren().addAll(new Label("New customer"), firstName, surname, address,
                username, password, register,
                new Separator(), new Label("Existing customer"), customerId, find,
                message, logout);
    }
}
