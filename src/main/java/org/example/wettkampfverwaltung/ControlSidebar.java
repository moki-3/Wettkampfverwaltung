package org.example.wettkampfverwaltung;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.HashSet;
import java.util.Set;

/** Linke Leiste des Steuerungsfensters: Anzeigetafel, Vereinspunkte und Kampfliste. */
public class ControlSidebar extends VBox {

    public interface Handler {
        void selectFight(FighterPair fight);
    }

    private final Wettkampf wettkampf;

    private final Handler handler;


    private final VBox clubBox = new VBox(20);
    private final VBox fightBox = new VBox();
    private final Set<Verein> editedClubs = new HashSet<>();

    public ControlSidebar(Wettkampf wettkampf, Handler handler) {
        super(20);
        this.wettkampf = wettkampf;

        this.handler = handler;
        getStyleClass().add("background-ddd");




        ScrollPane fightList = new ScrollPane(fightBox);
        fightList.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        fightList.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        fightList.getStyleClass().add("background-ddd");

        getChildren().addAll(clubBox, fightList);
        setMargin(clubBox, new Insets(10, 10, 10, 20));
        updateClubs();
    }





    // ---------- Vereine ----------

    public void updateClubs() {
        clubBox.getChildren().setAll(wettkampf.getClubs().stream()
                .map(club -> editedClubs.contains(club) ? clubEditor(club) : clubRow(club))
                .toList());
    }

    private static Label clubLabel(Verein club, String text) {
        return ElementHelper.label(text, club.isShowPoints() ? "font-black" : "font-red");
    }

    private Node clubRow(Verein club) {
        Button edit = ElementHelper.sidebarButton("Edit", () -> {
            editedClubs.add(club);
            updateClubs();
        }, "edit-verein-buttons");
        return new HBox(10, clubLabel(club, club.getName() + ":"),
                clubLabel(club, String.valueOf(club.getPoints())), edit);
    }

    private Node clubEditor(Verein club) {
        TextField points = new TextField(String.valueOf(club.getPoints()));
        boolean[] visible = {club.isShowPoints()}; // wird erst mit "Save" übernommen

        Button toggleVisible = ElementHelper.sidebarButton("", () -> { }, "edit-verein-buttons", "background-blue");
        toggleVisible.setText(visibilityText(visible[0]));
        toggleVisible.setOnAction(event -> {
            visible[0] = !visible[0];
            toggleVisible.setText(visibilityText(visible[0]));
        });
        Button save = ElementHelper.sidebarButton("Save", () -> {
            try {
                club.setPoints(Integer.parseInt(points.getText().trim()));
            } catch (NumberFormatException e) {
                points.setStyle("-fx-border-color: red;"); // keine Zahl: Eingabe offen lassen
                return;
            }
            club.setShowPoints(visible[0]);
            closeEditor(club);
        }, "edit-verein-buttons", "background-green");
        Button cancel = ElementHelper.sidebarButton("Cancel", () -> closeEditor(club),
                "edit-verein-buttons", "background-red");

        return new VBox(10,
                new HBox(10, clubLabel(club, club.getName() + ":"), points),
                new HBox(10, save, cancel, toggleVisible));
    }

    private static String visibilityText(boolean visible) {
        return visible ? "Sichtbar" : "nicht Sichtbar";
    }

    private void closeEditor(Verein club) {
        editedClubs.remove(club);
        updateClubs();
    }

    // ---------- Kampfliste ----------

    /** @param current der laufende Kampf oder null */
    public void updateFights(FighterPair current) {
        fightBox.getChildren().setAll(wettkampf.getFights().stream()
                .map(fight -> fightEntry(fight, fight == current))
                .toList());
    }

    private Node fightEntry(FighterPair fight, boolean isCurrent) {
        HBox classes = new HBox(50, new Label(fight.getAgeClass()), new Label(fight.getWeightClass()));
        VBox entry = new VBox(10, fighterRow(fight, Side.WHITE), fighterRow(fight, Side.BLUE), classes);
        entry.getChildren().forEach(row -> VBox.setMargin(row, new Insets(2.5, 5, 2.5, 15)));
        entry.setPadding(new Insets(5));
        entry.setAlignment(Pos.CENTER);

        boolean hansokuMake = fight.score(Side.WHITE).isHansokuMake() || fight.score(Side.BLUE).isHansokuMake();
        String border = fight.isDone() || hansokuMake ? "red" : isCurrent ? "orange" : "green";
        entry.getStyleClass().addAll("fighter-box", "fighter-box-border-" + border);

        entry.setOnMouseClicked(event -> handler.selectFight(fight));
        VBox.setMargin(entry, new Insets(10));
        return entry;
    }

    /** Gewonnen ist grün, verloren oder unentschieden rot. */
    private static Node fighterRow(FighterPair fight, Side side) {
        Fighter fighter = fight.fighter(side);
        HBox row = new HBox(30, new Label(fighter.name()), new Label("(" + fighter.club() + ")"));
        if (fight.getResult() != FightResult.OPEN) {
            String color = fight.getResult().winner() == side ? "font-green" : "font-red";
            row.getChildren().forEach(label -> label.getStyleClass().add(color));
        }
        return row;
    }
}
