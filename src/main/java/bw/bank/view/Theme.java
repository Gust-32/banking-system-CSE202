package bw.bank.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import java.net.URL;
import java.util.Locale;

// Shared look and feel. Change the bank's name here and every screen updates.
public final class Theme {
    public static final String BANK_NAME = "Pula Trust Bank";
    public static final String TAGLINE = "Banking you can trust";

    private Theme() {}

    private static String stylesheet() {
        URL url = Theme.class.getResource("/bank.css");
        return url == null ? null : url.toExternalForm();
    }

    public static Scene scene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        String css = stylesheet();
        if (css != null) scene.getStylesheets().add(css);
        return scene;
    }

    public static void style(DialogPane pane) {
        String css = stylesheet();
        if (css != null) pane.getStylesheets().add(css);
    }

    // blue banner with the bank's name, a welcome line and a gold stripe
    public static VBox header(String welcome, String subtitle) {
        Label name = new Label(BANK_NAME);
        name.getStyleClass().add("bank-name");
        Label tag = new Label(TAGLINE.toUpperCase());
        tag.getStyleClass().add("bank-tag");
        Label hello = new Label(welcome);
        hello.getStyleClass().add("welcome");
        VBox.setMargin(hello, new Insets(12, 0, 0, 0));
        VBox banner = new VBox(1, name, tag, hello);
        if (subtitle != null) {
            Label sub = new Label(subtitle);
            sub.getStyleClass().add("welcome-sub");
            banner.getChildren().add(sub);
        }
        banner.getStyleClass().add("header");
        Region line = new Region();
        line.getStyleClass().add("header-line");
        return new VBox(banner, line);
    }

    public static VBox card(String title, Node... content) {
        Label heading = new Label(title);
        heading.getStyleClass().add("card-title");
        VBox card = new VBox(10, heading);
        card.getStyleClass().add("card");
        card.getChildren().addAll(content);
        return card;
    }

    public static VBox labeled(String label, Node control) {
        Label l = new Label(label);
        l.getStyleClass().add("field-label");
        return new VBox(4, l, control);
    }

    public static Button button(String text, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().addAll("btn", styleClass);
        return b;
    }

    // shows a green (ok) or red (error) status message
    public static void say(Label label, String text, boolean ok) {
        label.setWrapText(true);
        label.getStyleClass().removeAll("msg-ok", "msg-error");
        label.getStyleClass().add(ok ? "msg-ok" : "msg-error");
        label.setText(text);
    }

    public static ScrollPane scroll(Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("page-scroll");
        return sp;
    }

    public static String money(double amount) {
        return String.format(Locale.US, "BWP %,.2f", amount);
    }
}
