package org.example.wettkampfverwaltung;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Ergebnis eines bestätigten Kampfes im Steuerungsfenster. */
public class ResultPane extends VBox {

    public ResultPane(FighterPair fight, Runnable onContinue) {
        super(20);
        Side winner = fight.getResult().winner();
        Side first = winner == null ? Side.WHITE : winner; // die Siegerseite steht links

        HBox fighters = new HBox(30, fighterBox(fight, first), fighterBox(fight, first.opponent()));
        fighters.setAlignment(Pos.CENTER);
        getChildren().addAll(
                ElementHelper.label(winner == null ? "Unentschieden" : "", "text-20"),
                fighters,
                ElementHelper.button("Weiter", onContinue, "submit"));
        setAlignment(Pos.CENTER);
    }

    private static VBox fighterBox(FighterPair fight, Side side) {
        Fighter fighter = fight.fighter(side);
        Side winner = fight.getResult().winner();
        VBox box = new VBox(10,
                ElementHelper.label(fighter.name() + (side == winner ? " hat gewonnen!" : "")),
                ElementHelper.label(String.valueOf(fight.score(side).total())),
                ElementHelper.label(fighter.club()));
        box.getStyleClass().addAll("highlightWinner",
                winner == null ? "background-gray" : ElementHelper.background(side));
        return box;
    }
}
