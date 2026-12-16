package org.example.wettkampfverwaltung;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

/**
 * Unterer Bereich beider Fenster: Kampfzeit in der Mitte, links und rechts der Festhalter von
 * Weiß und Blau. Ein Festhalter ist nur sichtbar, solange es ihn gibt.
 */
public class TimePanel extends GridPane {
    private final Label time = ElementHelper.label("", "timerlabel");
    private final Map<Side, OsaeKomiBox> osaeKomiBoxes = new EnumMap<>(Side.class);

    /** @param sidePercent Breite der beiden Festhalter-Spalten in Prozent */
    public TimePanel(double sidePercent) {
        getStyleClass().add("grid-pane");
        getColumnConstraints().addAll(
                column(sidePercent), column(100 - 2 * sidePercent), column(sidePercent));
        RowConstraints row = new RowConstraints();
        row.setPercentHeight(100);
        row.setVgrow(Priority.ALWAYS);
        getRowConstraints().add(row);

        VBox timeBox = new VBox(time);
        timeBox.getStyleClass().add("timerlabel-vbox");
        timeBox.setAlignment(Pos.CENTER);
        HBox center = new HBox(timeBox);
        center.getStyleClass().add("timerlabel-hBox");
        center.setAlignment(Pos.CENTER);

        for (Side side : Side.values()) osaeKomiBoxes.put(side, new OsaeKomiBox(side));
        add(osaeKomiBoxes.get(Side.WHITE), 0, 0);
        add(center, 1, 0);
        add(osaeKomiBoxes.get(Side.BLUE), 2, 0);
    }

    private static ColumnConstraints column(double percent) {
        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(percent);
        column.setHgrow(Priority.ALWAYS);
        return column;
    }

    /** Schriftgrößen an die Höhe des Bereichs koppeln (für die Anzeigetafel). */
    public void scaleFontsWithHeight() {
        time.styleProperty().bind(heightProperty().divide(2).asString("-fx-font-size: %.0fpx"));
        osaeKomiBoxes.values().forEach(box -> box.seconds.styleProperty().bind(
                heightProperty().divide(10).asString("-fx-font-size: %.0fpx")));
    }

    public void update(FightSession session) {
        time.setText(TimeFormat.format(session.getClock().getSeconds()));
        osaeKomiBoxes.forEach((side, box) -> box.update(side, session.getOsaeKomi()));
    }

    private static class OsaeKomiBox extends VBox {
        private final Label seconds = ElementHelper.label("", "festhalter-zeit");
        private final ProgressBar progress = new ProgressBar(0);

        OsaeKomiBox(Side side) {
            super(10);
            getStyleClass().add(ElementHelper.background(side));
            setAlignment(Pos.CENTER);
            setMaxHeight(Double.MAX_VALUE);
            seconds.setMaxHeight(Double.MAX_VALUE);
            progress.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            if (side == Side.BLUE) progress.setScaleX(-1); // beide Balken laufen zur Mitte
            VBox.setVgrow(seconds, Priority.ALWAYS);
            VBox.setVgrow(progress, Priority.ALWAYS);
            getChildren().addAll(seconds, progress);
            setVisible(false);
        }

        void update(Side side, OsaeKomi osaeKomi) {
            boolean visible = osaeKomi.getHolder() == side;
            setVisible(visible);
            if (!visible) return;
            seconds.setText(osaeKomi.getSeconds() == 0 ? "" : TimeFormat.format(osaeKomi.getSeconds()));
            progress.setProgress(osaeKomi.progress());
        }
    }
}
