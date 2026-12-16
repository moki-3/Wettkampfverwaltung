package org.example.wettkampfverwaltung;

import javafx.animation.ScaleTransition;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.util.Duration;

import java.util.Objects;

/** Kleine Helfer zum Erstellen von Elementen, die in mehreren Ansichten vorkommen. */
public final class ElementHelper {
    private ElementHelper() {
    }

    public static Label label(String text, String... styleClasses) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styleClasses);
        return label;
    }

    public static Button button(String text, Runnable action, String... styleClasses) {
        Button button = new Button(text);
        button.getStyleClass().addAll(styleClasses);
        button.setOnAction(event -> action.run());
        return button;
    }

    /** Button der linken Leiste: wächst beim Darüberfahren und bekommt nie den Tastaturfokus. */
    public static Button sidebarButton(String text, Runnable action, String... styleClasses) {
        Button button = button(text, action, styleClasses);
        button.setCursor(Cursor.HAND);
        button.setFocusTraversable(false); // sonst löst die Leertaste den Button statt Hajime aus
        scaleOnHover(button, 1.1);
        return button;
    }

    public static void scaleOnHover(Node node, double scale) {
        node.setOnMouseEntered(event -> scaleTo(node, scale, 220));
        node.setOnMouseExited(event -> scaleTo(node, 1.0, 200));
    }

    private static void scaleTo(Node node, double scale, double millis) {
        ScaleTransition transition = new ScaleTransition(Duration.millis(millis), node);
        transition.setToX(scale);
        transition.setToY(scale);
        transition.play();
    }

    /** CSS-Klasse für den Hintergrund einer Seite. */
    public static String background(Side side) {
        return side == Side.WHITE ? "background-white" : "background-blue";
    }

    public static void addStylesheet(Scene scene, String fileName) {
        scene.getStylesheets().add(Objects.requireNonNull(
                ElementHelper.class.getResource("/stylesheets/" + fileName)).toExternalForm());
    }
}
