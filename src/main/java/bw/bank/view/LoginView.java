package bw.bank.view;

import bw.bank.controller.LoginController;
import bw.bank.model.UserCredentials;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.util.function.Consumer;

public class LoginView extends VBox {
    private final LoginController controller = new LoginController();
    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final Label message = new Label();

    public LoginView(Consumer<UserCredentials> onLogin) {
        setSpacing(8);
        setPadding(new Insets(20));
        username.setPromptText("Username");
        password.setPromptText("Password");

        Button login = new Button("Log in");
        login.setDefaultButton(true);
        login.setOnAction(e -> {
            try {
                onLogin.accept(controller.login(username.getText(), password.getText()));
            } catch (Exception ex) {
                message.setText(ex.getMessage());
                password.clear();
            }
        });

        getChildren().addAll(new Label("Bank login"), username, password, login, message);
    }
}
