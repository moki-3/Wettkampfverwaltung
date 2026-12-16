package org.example.wettkampfverwaltung;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.OptionalInt;
import java.util.function.IntConsumer;

/** Fragt die Dauer des Golden Score ab. */
public class GoldenScoreDialog {
    private static final String DEFAULT_MINUTES = "01";
    private static final String DEFAULT_SECONDS = "00";

    private final Stage stage = new Stage();
    private final TextField minutes = timeField(DEFAULT_MINUTES);
    private final TextField seconds = timeField(DEFAULT_SECONDS);

    /** @param onStart bekommt die Dauer in Sekunden */
    public GoldenScoreDialog(Stage owner, IntConsumer onStart) {
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);

        Button submit = ElementHelper.button("Fertig", () -> {
            OptionalInt time = input();
            if (time.isEmpty()) return;
            stage.close();
            onStart.accept(time.getAsInt());
        }, "submit");
        for (TextField field : new TextField[]{minutes, seconds}) {
            field.textProperty().addListener(observable -> submit.setDisable(input().isEmpty()));
            field.setOnAction(event -> submit.fire());
        }

        Button reset = ElementHelper.button("Reset Input", () -> {
            minutes.setText(DEFAULT_MINUTES);
            seconds.setText(DEFAULT_SECONDS);
        }, "reset");

        HBox timeBox = new HBox(10, minutes, new Label(":"), seconds);
        timeBox.setAlignment(Pos.CENTER);
        VBox content = new VBox(10, ElementHelper.label("Golden Score starten", "text-20"), timeBox, reset, submit);
        content.setAlignment(Pos.CENTER);

        Scene scene = new Scene(new BorderPane(content));
        ElementHelper.addStylesheet(scene, "goldenScoreStage.css");
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) stage.close();
        });
        stage.setScene(scene);
        stage.setMinHeight(250);
        stage.setMinWidth(250);
    }

    private static TextField timeField(String text) {
        TextField field = new TextField(text);
        field.getStyleClass().add("eingabe");
        field.setMaxWidth(40);
        return field;
    }

    private OptionalInt input() {
        return TimeFormat.parse(minutes.getText(), seconds.getText());
    }

    public void show() {
        stage.show();
    }
}
