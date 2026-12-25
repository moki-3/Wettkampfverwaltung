package org.example.wettkampfverwaltung;

import javafx.beans.binding.StringExpression;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/** Die Anzeigetafel für das Publikum. Sie zeigt nur an, was der WettkampfManager ihr übergibt. */
public class ManageView {
    private final Stage stage = new Stage();
    private final BorderPane root = new BorderPane();
    private final Scene scene = new Scene(root);
    private final TimePanel timePanel = new TimePanel(30);

    public ManageView() {
        ElementHelper.addStylesheet(scene, "viewStage.css");
        stage.setFullScreenExitHint("");
        stage.setMinWidth(900);
        stage.setMinHeight(550);
        stage.setScene(scene);

        timePanel.scaleFontsWithHeight();
        timePanel.prefHeightProperty().bind(root.heightProperty().divide(3));
        timePanel.setMaxHeight(Double.MAX_VALUE);
    }

    // ---------- Fenster ----------

    /** Öffnet die Anzeigetafel, oder schließt sie, wenn sie schon offen ist. */
    public void toggle() {
        if (stage.isShowing()) {
            stage.setFullScreen(false); // sonst bleibt auf macOS ein leerer Vollbild-Bereich
            stage.hide();
        } else {
            stage.show();
        }
    }

    public boolean isFullscreen() {
        return stage.isShowing() && stage.isFullScreen();
    }

    /** @return false, wenn das Fenster nicht offen ist */
    public boolean toggleFullscreen() {
        if (!stage.isShowing()) return false;
        stage.setFullScreen(!stage.isFullScreen());
        return true;
    }

    /** Ob das Fenster offen ist, für die Häkchen in der Menüleiste. */
    public ReadOnlyBooleanProperty showingProperty() {
        return stage.showingProperty();
    }

    /** Ob das Fenster im Vollbild ist, für die Häkchen in der Menüleiste. */
    public ReadOnlyBooleanProperty fullscreenProperty() {
        return stage.fullScreenProperty();
    }

    // ---------- Laufender Kampf ----------

    public void showFight(FightSession session) {
        VBox fighters = new VBox(
                fighterBox(session.getFight(), Side.WHITE),
                fighterBox(session.getFight(), Side.BLUE));
        root.setCenter(fighters);
        root.setBottom(timePanel);
        updateTimes(session);
    }

    public void updateTimes(FightSession session) {
        timePanel.update(session);
    }

    private Node fighterBox(FighterPair fight, Side side) {
        Fighter fighter = fight.fighter(side);
        FighterScore score = fight.score(side);

        VBox data = new VBox(10,
                scaledLabel(fighter.name(), side, 10, false),
                scaledLabel(fighter.club(), side, 15, false));
        VBox points = new VBox(10,
                scaledLabel("W: " + score.getWazaAri(), side, 12, true),
                scaledLabel("Y: " + score.getYuko(), side, 12, true));
        points.setAlignment(Pos.CENTER);
        VBox shido = new VBox(scaledLabel(
                score.getShido() > 0 ? "Shido: " + score.getShido() : "", side, 20, false));
        shido.setAlignment(Pos.CENTER_RIGHT);

        HBox box = new HBox(side == Side.WHITE ? 100 : 0, data, points, shido);
        box.getStyleClass().add(side == Side.WHITE ? "white-box" : "blue-box");
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(box, Priority.ALWAYS);

        data.prefWidthProperty().bind(box.widthProperty().multiply(0.50));
        points.prefWidthProperty().bind(box.widthProperty().multiply(0.25));
        shido.prefWidthProperty().bind(box.widthProperty().multiply(0.25));
        box.getChildren().forEach(child -> HBox.setHgrow(child, Priority.ALWAYS));
        return box;
    }

    /** Label, dessen Schriftgröße ein Bruchteil der Fensterhöhe ist. */
    private Label scaledLabel(String text, Side side, double heightDivisor, boolean bold) {
        Label label = new Label(text);
        if (side == Side.BLUE) label.getStyleClass().add("text-white");
        StringExpression style = scene.heightProperty().divide(heightDivisor)
                .asString("-fx-font-size: %.0fpx;" + (bold ? " -fx-font-weight: bold;" : ""));
        label.styleProperty().bind(style);
        return label;
    }

    // ---------- Zwischen den Kämpfen ----------

    /**
     * Zeigt den Punktestand der Vereine.
     *
     * @param next der nächste Kampf oder null, wenn noch keiner ausgewählt ist
     */
    public void showStandings(List<Verein> clubs, FighterPair next) {
        VBox standings = new VBox();
        standings.setAlignment(Pos.CENTER);
        for (Verein club : clubs) {
            if (!club.isShowPoints()) continue;
            standings.getChildren().add(
                    ElementHelper.label(club.getName() + ":\t" + club.getPoints(), "text-100"));
        }
        root.setCenter(standings);
        root.setBottom(next == null ? null : nextFight(next));
    }

    private static Node nextFight(FighterPair fight) {
        HBox fighters = new HBox(50);
        fighters.setAlignment(Pos.CENTER);
        for (Side side : Side.values()) {
            Fighter fighter = fight.fighter(side);
            VBox box = new VBox(20,
                    ElementHelper.label(fighter.name(), "text-75"),
                    ElementHelper.label(fighter.club(), "text-75"));
            box.setAlignment(Pos.CENTER);
            box.getStyleClass().add(highlightClass(side));
            fighters.getChildren().add(box);
        }
        VBox details = new VBox(40, fighters, ElementHelper.label(fight.getAgeClass(), "text-75"));
        details.setAlignment(Pos.CENTER);
        VBox all = new VBox(50, ElementHelper.label("Nächster Kampf:", "text-75"), details);
        all.setAlignment(Pos.CENTER);
        return all;
    }

    /** Zeigt das Ergebnis eines bestätigten Kampfes. */
    public void showResult(FighterPair fight) {
        Side winner = fight.getResult().winner();
        VBox content;
        if (winner == null) {
            HBox fighters = new HBox(50, resultBox(fight, Side.WHITE), resultBox(fight, Side.BLUE));
            fighters.setAlignment(Pos.CENTER);
            content = new VBox(50, ElementHelper.label("Unentschieden!", "text-150"), fighters);
        } else {
            content = new VBox(50, resultBox(fight, winner), resultBox(fight, winner.opponent()));
        }
        content.setAlignment(Pos.CENTER);
        root.setCenter(content);
        root.setBottom(null);
    }

    private static Node resultBox(FighterPair fight, Side side) {
        Fighter fighter = fight.fighter(side);
        boolean won = fight.getResult().winner() == side;
        VBox box = new VBox(10,
                ElementHelper.label(fighter.name() + (won ? " hat gewonnen!" : ""), "text-100"),
                ElementHelper.label(String.valueOf(fight.score(side).total()), "text-100"),
                ElementHelper.label(fighter.club(), "text-100"));
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add(highlightClass(side));
        if (side == Side.BLUE) box.getChildren().forEach(label -> label.getStyleClass().add("text-white"));
        return box;
    }

    private static String highlightClass(Side side) {
        return side == Side.WHITE ? "hightlight-White-Box" : "hightlight-Blue-Box";
    }
}
