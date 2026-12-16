package org.example.wettkampfverwaltung;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.wettkampfverwaltung.FightSession.ScoreType;

import java.util.EnumMap;
import java.util.Map;

/** Bedienung des aktuellen Kampfes im Steuerungsfenster. */
public class FightPane extends BorderPane {
    private final FightSession session;

    private final Button startStop;
    private final Button subtractMode;
    private final Button goldenScore;
    private final Label goldenScoreInfo = ElementHelper.label("", "font-15px");
    private final Map<Side, FighterBox> fighterBoxes = new EnumMap<>(Side.class);
    private final TimePanel timePanel = new TimePanel(40);

    public FightPane(FightSession session, Runnable onStartGoldenScore) {
        this.session = session;

        Button endFight = fightButton("Kampf Beenden", session::end, "kampf-beenden");
        startStop = fightButton("", session::toggleClock, "kampf-start-stop");
        subtractMode = fightButton("", session::toggleSubtractMode, "kampf-start-stop");
        goldenScore = fightButton("Golden Score starten", onStartGoldenScore, "goldenScore-button");

        HBox mainButtons = centered(new HBox(30, endFight, startStop, goldenScore));
        VBox top = new VBox(10, centered(new HBox(subtractMode)), mainButtons, centered(new HBox(goldenScoreInfo)));
        top.setPadding(new Insets(10, 0, 10, 0));
        setTop(top);

        for (Side side : Side.values()) fighterBoxes.put(side, new FighterBox(side));
        VBox fighters = new VBox(20, fighterBoxes.get(Side.WHITE), fighterBoxes.get(Side.BLUE));
        fighters.setAlignment(Pos.CENTER);
        setCenter(centered(new HBox(fighters)));
        setBottom(timePanel);

        // Klick ins Leere holt den Fokus zurück, zum Beispiel aus einem Textfeld
        setFocusTraversable(true);
        setOnMouseClicked(event -> requestFocus());

        update();
    }

    private static HBox centered(HBox box) {
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /** Buttons ohne Tastaturfokus, damit die Leertaste immer nur Hajime/Matte auslöst. */
    private static Button fightButton(String text, Runnable action, String... styleClasses) {
        Button button = ElementHelper.button(text, action, styleClasses);
        button.setFocusTraversable(false);
        return button;
    }

    public void update() {
        startStop.setText(session.isRunning() ? "Matte" : session.isStarted() ? "Hajime" : "Kampf Starten");
        subtractMode.setText(session.isSubtractMode() ? "R Modus ein" : "R Modus aus");
        goldenScore.setDisable(!session.isGoldenScoreAvailable());
        FightClock clock = session.getClock();
        goldenScoreInfo.setText(clock.isGoldenScore()
                ? "Golden Score: " + TimeFormat.format(clock.getGoldenScoreLimit()) : "");
        fighterBoxes.values().forEach(FighterBox::update);
        updateTimes();
    }

    public void updateTimes() {
        timePanel.update(session);
    }

    /** Tastenkürzel für eine deutsche Tastatur. */
    public void handleKey(String key) {
        switch (key.toLowerCase()) {
            case "a" -> session.score(Side.WHITE, ScoreType.IPPON);
            case "s" -> session.score(Side.WHITE, ScoreType.WAZA_ARI);
            case "d" -> session.score(Side.WHITE, ScoreType.YUKO);
            case "f" -> session.toggleOsaeKomi(Side.WHITE);
            case "g" -> session.score(Side.WHITE, ScoreType.SHIDO);
            case "ö" -> session.score(Side.BLUE, ScoreType.IPPON);
            case "l" -> session.score(Side.BLUE, ScoreType.WAZA_ARI);
            case "k" -> session.score(Side.BLUE, ScoreType.YUKO);
            case "j" -> session.toggleOsaeKomi(Side.BLUE);
            case "h" -> session.score(Side.BLUE, ScoreType.SHIDO);
            case " " -> session.toggleClock();
            case "r" -> session.toggleSubtractMode();
            default -> { }
        }
    }

    /** Name, Punkte und Buttons einer Seite. */
    private class FighterBox extends HBox {
        private final Side side;
        private final Label points = ElementHelper.label("", "font-15px");
        private final Button ippon;
        private final Button wazaAri;
        private final Button yuko;
        private final Button shido;
        private final Button osaeKomi;

        FighterBox(Side side) {
            super(20);
            this.side = side;
            getStyleClass().addAll("font-15px", ElementHelper.background(side), "fighter-boxes");

            ippon = scoreButton(ScoreType.IPPON);
            wazaAri = scoreButton(ScoreType.WAZA_ARI);
            yuko = scoreButton(ScoreType.YUKO);
            shido = scoreButton(ScoreType.SHIDO);
            Button hansokuMake = fightButton("Hansoku-make",
                    () -> session.giveHansokuMake(side), "font-15px", "fight-controls");
            osaeKomi = subtractable(fightButton("",
                    () -> session.toggleOsaeKomi(side), "font-15px", "fight-controls"));
            Button reset = fightButton("Reset Osae-komi",
                    () -> session.resetOsaeKomi(side), "font-15px", "fight-controls-reset-oasei-komi");

            Fighter fighter = session.getFight().fighter(side);
            Node data = new VBox(10,
                    ElementHelper.label(fighter.name(), "font-15px"),
                    ElementHelper.label(fighter.club(), "font-15px"));
            getChildren().addAll(data, points,
                    new VBox(10, ippon, wazaAri, yuko, shido, hansokuMake), osaeKomi, reset);
        }

        private Button scoreButton(ScoreType type) {
            return subtractable(fightButton("", () -> session.score(side, type), "font-15px", "fight-controls"));
        }

        /** Rechtsklick wirkt wie R Modus und Klick. */
        private Button subtractable(Button button) {
            button.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.SECONDARY) {
                    session.enableSubtractMode();
                    button.fire();
                }
            });
            return button;
        }

        void update() {
            boolean white = side == Side.WHITE;
            FighterScore score = session.getFight().score(side);
            points.setText(String.valueOf(score.total()));
            ippon.setText("Ippon [" + (white ? "A" : "Ö") + "] : " + score.getIppon());
            wazaAri.setText("Waza-ari [" + (white ? "S" : "L") + "] : " + score.getWazaAri());
            yuko.setText("Yuko [" + (white ? "D" : "K") + "] : " + score.getYuko());
            shido.setText("Shido [" + (white ? "G" : "H") + "] : " + score.getShido());
            osaeKomi.setText((session.getOsaeKomi().isActive(side) ? "Toketa" : "Osae-komi")
                    + (white ? " [F]" : " [J]"));
        }
    }
}
