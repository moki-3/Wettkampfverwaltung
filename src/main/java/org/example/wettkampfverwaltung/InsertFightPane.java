package org.example.wettkampfverwaltung;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

/** Formular, um aus den vorhandenen Kämpfer*innen einen neuen Kampf zusammenzustellen. */
public class InsertFightPane extends VBox {
    private final List<FighterPair> fights;
    private final List<Fighter> fighters;

    private final ComboBox<Fighter> white;
    private final ComboBox<Fighter> blue;
    private final ComboBox<String> ageClass = new ComboBox<>();
    private final ComboBox<String> weightClass = new ComboBox<>();
    private final Label info = ElementHelper.label("", "text-size-15");

    public InsertFightPane(List<FighterPair> fights, Consumer<FighterPair> onInsert) {
        super(20);
        this.fights = List.copyOf(fights);
        fighters = fights.stream()
                .flatMap(fight -> Stream.of(fight.fighter(Side.WHITE), fight.fighter(Side.BLUE)))
                .distinct()
                .toList();
        white = fighterBox();
        blue = fighterBox();

        getChildren().addAll(
                row(white, clubLabel(white, "Kein name01 ausgewählt!")),
                row(blue, clubLabel(blue, "Kein name02 ausgewählt!")),
                row(weightClass, ageClass),
                ElementHelper.button("Übernehmen", () -> submit(onInsert), "submit"),
                info);
        setAlignment(Pos.CENTER);
    }

    private static HBox row(Node... nodes) {
        HBox row = new HBox(20, nodes);
        row.setAlignment(Pos.CENTER);
        return row;
    }

    private ComboBox<Fighter> fighterBox() {
        ComboBox<Fighter> box = new ComboBox<>();
        box.getItems().addAll(fighters);
        box.setConverter(new StringConverter<>() {
            @Override
            public String toString(Fighter fighter) {
                return fighter == null ? "" : displayName(fighter);
            }

            @Override
            public Fighter fromString(String text) {
                return null; // die Box ist nicht editierbar
            }
        });
        box.setOnAction(event -> updateClasses());
        return box;
    }

    /** Der Verein steht nur dabei, wenn es den Namen mehrmals gibt. */
    private String displayName(Fighter fighter) {
        long sameName = fighters.stream().filter(other -> other.name().equals(fighter.name())).count();
        return sameName > 1 ? fighter.name() + " (" + fighter.club() + ")" : fighter.name();
    }

    private static Label clubLabel(ComboBox<Fighter> box, String emptyText) {
        Label label = ElementHelper.label(emptyText, "text-size-15");
        box.valueProperty().addListener((observable, before, fighter) ->
                label.setText(fighter == null ? emptyText : fighter.club()));
        return label;
    }

    /** Zur Auswahl stehen die Klassen, in denen die beiden schon eingetragen sind. */
    private void updateClasses() {
        setOptions(ageClass, FighterPair::getAgeClass);
        setOptions(weightClass, FighterPair::getWeightClass);
    }

    private void setOptions(ComboBox<String> box, Function<FighterPair, String> property) {
        String selected = box.getValue();
        List<String> options = fights.stream()
                .filter(fight -> isIn(fight, white.getValue()) || isIn(fight, blue.getValue()))
                .map(property)
                .distinct()
                .toList();
        box.getItems().setAll(options);
        box.setValue(options.contains(selected) ? selected : null);
    }

    private static boolean isIn(FighterPair fight, Fighter fighter) {
        return fight.fighter(Side.WHITE).equals(fighter) || fight.fighter(Side.BLUE).equals(fighter);
    }

    private void submit(Consumer<FighterPair> onInsert) {
        info.getStyleClass().remove("font-red");
        if (white.getValue() == null || blue.getValue() == null
                || ageClass.getValue() == null || weightClass.getValue() == null) {
            info.setText("Error: bitte alle Werte setzen!");
            info.getStyleClass().add("font-red");
            return;
        }
        onInsert.accept(new FighterPair(white.getValue(), blue.getValue(), ageClass.getValue(), weightClass.getValue()));
        info.setText("Erfolgreich übernommen!");
    }
}
