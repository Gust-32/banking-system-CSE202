package bw.bank.view;

import java.util.function.Consumer;

import bw.bank.controller.CustomerController;
import bw.bank.model.Customer;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class CustomerView extends VBox {
    private final CustomerController controller = new CustomerController();
    private final TextField firstName = new TextField();
    private final TextField surname = new TextField();
    private final TextField address = new TextField();
    private final TextField customerId = new TextField();
    private final Label message = new Label();

    public CustomerView(Consumer<Customer> onCustomerFound) {
        setSpacing(8);
        setPadding(new Insets(15));
        firstName.setPromptText("First name");
        surname.setPromptText("Surname");
        address.setPromptText("Address");
        customerId.setPromptText("Customer ID, e.g. CUS1001");

        Button register = new Button("Register customer");
        register.setOnAction(e -> {
            try {
                Customer c = controller.register(firstName.getText(), surname.getText(), address.getText());
                customerId.setText(c.getCustomerId());
                message.setText("Registered. Customer ID: " + c.getCustomerId());
            } catch (Exception ex) { message.setText(ex.getMessage()); }
        });

        Button find = new Button("Open customer");
        find.setOnAction(e -> {
            try {
                onCustomerFound.accept(controller.find(customerId.getText().trim()));
            } catch (Exception ex) { message.setText(ex.getMessage()); }
        });

        getChildren().addAll(new Label("New customer"), firstName, surname, address, register,
                new Separator(), new Label("Existing customer"), customerId, find, message);
    }
}