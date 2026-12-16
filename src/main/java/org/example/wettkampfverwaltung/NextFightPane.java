package org.example.wettkampfverwaltung;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Vorschau des ausgewählten Kampfes, bevor er beginnt oder gelöscht wird. */
public class NextFightPane extends VBox {

    public NextFightPane(FighterPair fight, Runnable onStart, Runnable onDelete) {
        super(20);
        HBox fighters = new HBox(30,
                fighterBox(fight.fighter(Side.WHITE), "nextfighers-white"),
                fighterBox(fight.fighter(Side.BLUE), "nextfighers-blue"));
        fighters.setAlignment(Pos.CENTER);

        Button start = ElementHelper.button("Weiter", onStart, "weiter-nextfight");
        ElementHelper.scaleOnHover(start, 1.3);
        start.hoverProperty().addListener((observable, before, hover) -> {
            if (hover) start.getStyleClass().add("background-saturated-orange");
            else start.getStyleClass().remove("background-saturated-orange");
        });

        Button delete = ElementHelper.button("Löschen", onDelete, "kampf-beenden");
        ElementHelper.scaleOnHover(delete, 0.7);

        getChildren().addAll(
                ElementHelper.label("Nächster Kampf:", "text-size-15"),
                fighters,
                ElementHelper.label(fight.getAgeClass(), "next-altersklasse"),
                start, delete);
        setAlignment(Pos.CENTER);
    }

    private static VBox fighterBox(Fighter fighter, String styleClass) {
        VBox box = new VBox(10,
                ElementHelper.label(fighter.name(), "text-size-15"),
                ElementHelper.label(fighter.club(), "text-size-15"));
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add(styleClass);
        return box;
    }
}
