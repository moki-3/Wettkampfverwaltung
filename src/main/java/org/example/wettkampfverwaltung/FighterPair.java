package org.example.wettkampfverwaltung;

/** Ein Kampf: zwei Kämpfer*innen, ihre Wertungen und das Ergebnis. */
public class FighterPair {
    public static final String NO_NAME_WHITE = "Weiß";
    public static final String NO_NAME_BLUE = "Blau";

    private final Fighter white;
    private final Fighter blue;
    private final String ageClass;
    private final String weightClass;

    private final FighterScore whiteScore = new FighterScore();
    private final FighterScore blueScore = new FighterScore();

    private FightResult result = FightResult.OPEN;
    private boolean done = false; // kann nicht mehr ausgewählt werden

    public FighterPair(Fighter white, Fighter blue, String ageClass, String weightClass) {
        this.white = white;
        this.blue = blue;
        this.ageClass = ageClass;
        this.weightClass = weightClass;
    }

    public static FighterPair noName(String ageClass) {
        return new FighterPair(
                new Fighter(NO_NAME_WHITE, Verein.NO_CLUB),
                new Fighter(NO_NAME_BLUE, Verein.NO_CLUB),
                ageClass, "Keine Gewichtsklasse");
    }

    public Fighter fighter(Side side) {
        return side == Side.WHITE ? white : blue;
    }

    public FighterScore score(Side side) {
        return side == Side.WHITE ? whiteScore : blueScore;
    }

    /** Ergebnis nach aktuellem Stand. Hansoku-make zählt vor den Punkten. */
    public FightResult evaluate() {
        for (Side side : Side.values()) {
            if (score(side).isHansokuMake()) return FightResult.winFor(side.opponent());
        }
        int comparison = Integer.compare(whiteScore.total(), blueScore.total());
        if (comparison == 0) return FightResult.DRAW;
        return FightResult.winFor(comparison > 0 ? Side.WHITE : Side.BLUE);
    }

    public boolean hasWinningScore() {
        return whiteScore.isWinning() || blueScore.isWinning();
    }

    /** Legt das Ergebnis fest und schließt den Kampf ab. */
    public void finish(FightResult result) {
        this.result = result;
        this.done = true;
    }

    /** Sperrt den Kampf ohne Ergebnis, weil diese Seite disqualifiziert ist. */
    public void disqualify(Side side) {
        score(side).giveHansokuMake();
        done = true;
    }

    public FightResult getResult() {
        return result;
    }

    public boolean isDone() {
        return done;
    }

    public String getAgeClass() {
        return ageClass;
    }

    public String getWeightClass() {
        return weightClass;
    }
}
