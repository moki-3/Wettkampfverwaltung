package org.example.wettkampfverwaltung;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Dialog am Kampfende. Bei einem Sieg bestätigt man, wer gewonnen hat, bei Gleichstand kann man
 * Golden Score freigeben, und nach dem Golden Score wird ein Unentschieden bestätigt.
 */
public class WinnerDialog {

    /** Genau eine dieser Methoden wird aufgerufen, nachdem der Dialog geschlossen wurde. */
    public interface Handler {
        void confirmed(FightResult result);

        void cancelled();

        void tieBeforeGoldenScore(boolean allowGoldenScore);
    }

    private final FighterPair fight;
    private final Handler handler;
    private final Stage stage = new Stage();
    private final BorderPane root = new BorderPane();

    public WinnerDialog(Stage owner, FighterPair fight, boolean goldenScore, Handler handler) {
        this.fight = fight;
        this.handler = handler;

        stage.setTitle("Kampf zuende");
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setMinWidth(300);
        stage.setMinHeight(400);
        root.getStyleClass().add("background-df");
        Scene scene = new Scene(root);
        ElementHelper.addStylesheet(scene, "checkWinnerStage.css");
        stage.setScene(scene);

        FightResult result = fight.evaluate();
        if (result != FightResult.DRAW) buildWinner(result.winner());
        else if (goldenScore) buildDraw();
        else buildTie();
    }

    public void show() {
        stage.show();
    }

    private void buildWinner(Side winner) {
        for (Side side : Side.values()) {
            if (fight.score(side).isHansokuMake()) {
                stage.setTitle(fight.fighter(side).name() + " hat ein Hansoku make");
            }
        }

        HBox fighterButtons = new HBox(20,
                winnerButton(Side.WHITE, winner, "white-button"),
                winnerButton(Side.BLUE, winner, "blue-button"));
        fighterButtons.setAlignment(Pos.CENTER);
        Runnable cancel = () -> close(handler::cancelled);
        VBox buttons = new VBox(20, fighterButtons, ElementHelper.button("Cancel", cancel, "cancel"));
        buttons.setAlignment(Pos.CENTER);

        root.setTop(headline(fight.fighter(winner).name() + " hat gewonnen!"));
        root.setCenter(new VBox(40, scores(), buttons));
        setKeys(cancel);
        stage.setOnCloseRequest(event -> cancel.run());
    }

    private Button winnerButton(Side side, Side suggested, String styleClass) {
        Button button = ElementHelper.button(fight.fighter(side).name(),
                () -> close(() -> handler.confirmed(FightResult.winFor(side))), styleClass);
        if (side == suggested) button.getStyleClass().add("winner-marker");
        return button;
    }

    private void buildTie() {
        Runnable ok = () -> close(() -> handler.tieBeforeGoldenScore(true));
        Runnable noGoldenScore = () -> close(() -> handler.tieBeforeGoldenScore(false));
        VBox buttons = new VBox(20,
                ElementHelper.button("ok", ok, "primaryButton"),
                ElementHelper.button("Ich brauche noch kein Golden Score", noGoldenScore, "secondaryButton"));
        buttons.setAlignment(Pos.CENTER);

        root.setCenter(new VBox(50, headline("Unentschieden!"), scores()));
        root.setBottom(buttons);
        setKeys(ok, KeyCode.ENTER);
        stage.setOnCloseRequest(event -> ok.run());
    }

    private void buildDraw() {
        Runnable ok = () -> close(() -> handler.confirmed(FightResult.DRAW));
        VBox content = new VBox(50, headline("Unentschieden"), scores(),
                ElementHelper.button("ok", ok, "primaryButton"));
        content.setAlignment(Pos.CENTER);
        root.setCenter(content);
        setKeys(ok, KeyCode.ENTER);
        stage.setOnCloseRequest(event -> close(handler::cancelled));
    }

    /** ESC löst die Aktion immer aus, dazu optional weitere Tasten. */
    private void setKeys(Runnable action, KeyCode... additionalKeys) {
        stage.getScene().setOnKeyPressed(event -> {
            boolean matches = event.getCode() == KeyCode.ESCAPE;
            for (KeyCode key : additionalKeys) matches |= event.getCode() == key;
            if (matches) action.run();
        });
    }

    /** Schließt den Dialog und führt die Aktion aus, auch bei doppelter Auslösung nur einmal. */
    private void close(Runnable action) {
        if (!stage.isShowing()) return;
        stage.close();
        action.run();
    }

    private static Node headline(String text) {
        HBox box = new HBox(ElementHelper.label(text, "text-30"));
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private Node scores() {
        HBox box = new HBox(20, scores(Side.WHITE), scores(Side.BLUE));
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private Node scores(Side side) {
        FighterScore score = fight.score(side);
        return new VBox(10,
                ElementHelper.label(fight.fighter(side).name(), "text-20"),
                ElementHelper.label("Ippons: " + score.getIppon(), "text-15"),
                ElementHelper.label("Waza-aris: " + score.getWazaAri(), "text-15"),
                ElementHelper.label("Yukos: " + score.getYuko(), "text-15"),
                ElementHelper.label("Shidos: " + score.getShido(), "text-15"));
    }
}
