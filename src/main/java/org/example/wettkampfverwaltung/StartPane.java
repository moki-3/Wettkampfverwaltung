package org.example.wettkampfverwaltung;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/** Erstes Fenster: CSV-Datei auswählen oder ohne weitermachen. */
public class StartPane extends VBox {
    private final Label status = new Label("Keine Datei ausgewählt");
    private final Button continueButton;
    private List<FighterPair> fights = List.of();

    public StartPane(Consumer<List<FighterPair>> onContinue) {
        super(10);
        Button select = ElementHelper.button("Datei auswählen", this::chooseFile, "select-file-button");
        Button withoutCsv = ElementHelper.button("Ohne CSV-Datei weitermachen",
                () -> ready(Wettkampf.noNameFights(), "Ohne CSV-Datei weitermachen"), "select-file-button");
        continueButton = ElementHelper.button("Weiter", () -> onContinue.accept(fights), "continue-file-button");
        continueButton.setDisable(true);

        getChildren().addAll(new Label("Wählen Sie eine csv-Datei aus"), select, withoutCsv, status, continueButton);
        setAlignment(Pos.CENTER);
    }

    private void chooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("CSV-Datei auswählen");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV-Dateien", "*.csv"));
        File csv = chooser.showOpenDialog(getScene().getWindow());
        if (csv == null) return; // abgebrochen, bisherige Auswahl bleibt

        try {
            ready(ReadFromCSV.read(csv), "Datei: " + csv.getName());
        } catch (IOException | RuntimeException e) { // der CSV-Parser meldet Formatfehler als RuntimeException
            continueButton.setDisable(true);
            status.setText("Fehler in " + csv.getName() + ": " + e.getMessage());
        }
    }

    private void ready(List<FighterPair> fights, String message) {
        this.fights = fights;
        status.setText(message);
        continueButton.setDisable(false);
    }
}
