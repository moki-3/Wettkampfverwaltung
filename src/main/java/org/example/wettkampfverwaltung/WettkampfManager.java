package org.example.wettkampfverwaltung;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.List;

/**
 * Steuert den Ablauf des Wettkampfs und hält Steuerungsfenster und Anzeigetafel aktuell:
 * Kampf auswählen → Vorschau → Kampf → Ergebnis bestätigen → Ergebnis anzeigen → Kampf auswählen.
 */
public class WettkampfManager extends Application {
    private Stage controlStage;
    private final BorderPane controlRoot = new BorderPane();

    private Wettkampf wettkampf;
    private ManageView scoreboard;
    private ControlSidebar sidebar;

    private FightSession session = null;  // der laufende Kampf oder null
    private FightPane fightPane = null;   // gehört immer zu session
    private boolean choosingFight = false; // in der Liste kann ein Kampf ausgewählt werden

    @Override
    public void start(Stage stage) {
        controlStage = stage;
        controlRoot.getStyleClass().add("background-ef");
        controlRoot.setCenter(new StartPane(this::startCompetition));

        Scene scene = new Scene(controlRoot);
        ElementHelper.addStylesheet(scene, "controlStage.css");
        scene.setOnKeyTyped(this::handleKey);

        stage.setScene(scene);
        stage.setTitle("Neuer Wettkampf");
        stage.setMinWidth(300);
        stage.setMinHeight(200);
        stage.show();
    }

    private void startCompetition(List<FighterPair> fights) {
        wettkampf = new Wettkampf(fights);
        scoreboard = new ManageView();
        ControlHandler handler = new ControlHandler();
        sidebar = new ControlSidebar(wettkampf, handler);
        controlRoot.setLeft(sidebar);
        ControlMenuBar menuBar = new ControlMenuBar(handler);
        menuBar.watchViewStage(scoreboard.showingProperty(), scoreboard.fullscreenProperty());
        controlRoot.setTop(menuBar);

        controlStage.setOnCloseRequest(event -> Platform.exit()); // schließt auch die Anzeigetafel
        controlStage.setTitle("Wettkampfverwaltung");
        controlStage.setMinWidth(900);
        controlStage.setMinHeight(550);
        chooseNextFight();
    }

    /** Tastenkürzel gelten nur während eines Kampfes und nicht beim Tippen in ein Textfeld. */
    private void handleKey(KeyEvent event) {
        if (fightPane == null || controlRoot.getScene().getFocusOwner() instanceof TextInputControl) return;
        fightPane.handleKey(event.getCharacter());
    }

    // ---------- Zwischen den Kämpfen ----------

    private void chooseNextFight() {
        choosingFight = true;
        controlRoot.setCenter(new Label("Wähle den nächsten Kampf aus"));
        sidebar.updateClubs();
        sidebar.updateFights(null);
        scoreboard.showStandings(wettkampf.getClubs(), null);
    }

    private void previewFight(FighterPair fight) {
        scoreboard.showStandings(wettkampf.getClubs(), fight);
        controlRoot.setCenter(new NextFightPane(fight, () -> startFight(fight), () -> {
            wettkampf.removeFight(fight);
            chooseNextFight();
        }));
    }

    private void addFight(FighterPair fight) {
        wettkampf.addFight(fight);
        sidebar.updateFights(currentFight());
    }

    private FighterPair currentFight() {
        return session == null ? null : session.getFight();
    }

    // ---------- Kampf ----------

    private void startFight(FighterPair fight) {
        choosingFight = false;
        session = new FightSession(fight, new SessionListener());
        fightPane = new FightPane(session, () ->
                new GoldenScoreDialog(controlStage, session::startGoldenScore).show());

        ScrollPane scrollPane = new ScrollPane(fightPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        controlRoot.setCenter(scrollPane);
        fightPane.requestFocus();
        sidebar.updateFights(fight);
        scoreboard.showFight(session);
    }

    private void finishFight(FightResult result) {
        FighterPair fight = session.getFight();
        session = null;
        fightPane = null;
        wettkampf.finishFight(fight, result);
        sidebar.updateClubs();
        sidebar.updateFights(null);
        scoreboard.showResult(fight);
        controlRoot.setCenter(new ResultPane(fight, this::chooseNextFight));
    }

    private class SessionListener implements FightSession.Listener {
        @Override
        public void timeChanged() {
            fightPane.updateTimes();
            scoreboard.updateTimes(session);
        }

        @Override
        public void stateChanged() {
            fightPane.update();
            sidebar.updateFights(session.getFight());
            scoreboard.showFight(session);
        }

        @Override
        public void fightEnded() {
            SoundPlayer.playEndFight();
            new WinnerDialog(controlStage, session.getFight(), session.getClock().isGoldenScore(),
                    new ResultHandler()).show();
        }
    }

    private class ResultHandler implements WinnerDialog.Handler {
        @Override
        public void confirmed(FightResult result) {
            finishFight(result);
        }

        @Override
        public void cancelled() {
            session.cancelEnd();
        }

        @Override
        public void tieBeforeGoldenScore(boolean allowGoldenScore) {
            session.cancelEnd();
            session.setGoldenScoreAvailable(allowGoldenScore);
        }
    }

    /*
    * Für Sidebar und Menubar
    * Stellt Methoden zu Verfügung
    * */
    private class ControlHandler implements ControlSidebar.Handler, ControlMenuBar.Handler {
        @Override
        public void toggleScoreBoard() {
            scoreboard.toggle();
        }

        @Override
        public void insertFight() {
            if (choosingFight) controlRoot.setCenter(new InsertFightPane(
                    wettkampf.getFights(), WettkampfManager.this::addFight));
        }

        @Override
        public void exportList() {
            // TODO
            System.out.println("Export list");
        }

        @Override
        public void importList() {
            // TODO
            System.out.println("Import list");
        }

        @Override
        public void fullScreenViewStage() {
            scoreboard.toggleFullscreen();
        }

        @Override
        public void insertNoNameFight() {
            addFight(FighterPair.noName("Keine Altersklasse"));
        }

        @Override
        public void selectFight(FighterPair fight) {
            if (choosingFight && !fight.isDone()) previewFight(fight);
        }
    }
}
