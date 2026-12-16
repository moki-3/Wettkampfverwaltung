package org.example.wettkampfverwaltung;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/** Alle Kämpfe und Vereine eines Wettkampfs. */
public class Wettkampf {
    private static final int POINTS_WIN = 10;
    private static final int POINTS_DRAW = 3;

    private final List<FighterPair> fights = new ArrayList<>();
    private final List<Verein> clubs = new ArrayList<>();

    public Wettkampf(List<FighterPair> fights) {
        fights.forEach(this::addFight);
    }

    /** Kämpfe für einen Wettkampf ohne CSV-Datei: einer pro Altersklasse. */
    public static List<FighterPair> noNameFights() {
        return Stream.of("U10", "U12", "U14", "U16", "U18", "Allgemeine Klasse")
                .map(FighterPair::noName)
                .toList();
    }

    public void addFight(FighterPair fight) {
        fights.add(fight);
        for (Side side : Side.values()) {
            String club = fight.fighter(side).club();
            if (clubs.stream().noneMatch(c -> c.getName().equals(club))) clubs.add(new Verein(club));
        }
    }

    public void removeFight(FighterPair fight) {
        fights.remove(fight);
    }

    /** Schließt den Kampf ab, vergibt die Vereinspunkte und setzt Disqualifikationen um. */
    public void finishFight(FighterPair fight, FightResult result) {
        fight.finish(result);

        Side winner = result.winner();
        for (Verein club : clubs) {
            if (winner != null) {
                if (club.getName().equals(fight.fighter(winner).club())) club.increasePoints(POINTS_WIN);
            } else if (club.getName().equals(fight.fighter(Side.WHITE).club())
                    || club.getName().equals(fight.fighter(Side.BLUE).club())) {
                club.increasePoints(POINTS_DRAW);
            }
        }

        for (Side side : Side.values()) {
            if (fight.score(side).isHansokuMake()) disqualify(fight.fighter(side));
        }
    }

    /** Sperrt alle noch offenen Kämpfe dieser Person. */
    private void disqualify(Fighter fighter) {
        if (fighter.isPlaceholder()) return;
        for (FighterPair fight : fights) {
            if (fight.isDone()) continue;
            for (Side side : Side.values()) {
                if (fight.fighter(side).equals(fighter)) fight.disqualify(side);
            }
        }
    }

    public List<FighterPair> getFights() {
        return Collections.unmodifiableList(fights);
    }

    /** Alle Vereine, für die Punkte angezeigt werden, also ohne "Kein Verein". */
    public List<Verein> getClubs() {
        return clubs.stream().filter(club -> !club.isPlaceholder()).toList();
    }
}
