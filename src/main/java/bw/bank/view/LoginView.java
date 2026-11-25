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
        getStyleClass().add("app-bg");
        username.setPromptText("Enter your username");
        password.setPromptText("Enter your password");

        Button login = Theme.button("Log in", "btn-primary");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setDefaultButton(true);
        login.setOnAction(e -> {
            try {
                onLogin.accept(controller.login(username.getText(), password.getText()));
            } catch (Exception ex) {
                Theme.say(message, ex.getMessage(), false);
                password.clear();
            }
        });

        VBox card = Theme.card("Sign in to your account",
                Theme.labeled("USERNAME", username),
                Theme.labeled("PASSWORD", password),
                login, message);

        Label note = new Label("New customer? Visit any " + Theme.BANK_NAME
                + " branch and a teller will set up your account and login.");
        note.getStyleClass().add("note");
        note.setWrapText(true);

        VBox body = new VBox(14, card, note);
        body.setPadding(new Insets(20));
        getChildren().addAll(
                Theme.header("Welcome to the bank!", "Please sign in to continue."), body);
    }
}
