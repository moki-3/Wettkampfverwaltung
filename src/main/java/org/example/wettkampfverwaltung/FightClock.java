package org.example.wettkampfverwaltung;

/** Die Kampfzeit. Sie zählt normal hinunter und im Golden Score von 0 hinauf. */
public class FightClock {
    private static final int U10_TIME = 120;
    private static final int U12_TIME = 120;
    private static final int DEFAULT_TIME = 120; // alle anderen Altersklassen

    private int seconds;
    private boolean goldenScore = false;
    private int goldenScoreLimit = 0;

    public FightClock(String ageClass) {
        seconds = switch (ageClass) {
            case "U10" -> U10_TIME;
            case "U12" -> U12_TIME;
            default -> DEFAULT_TIME;
        };
    }

    public void startGoldenScore(int limitInSeconds) {
        goldenScore = true;
        goldenScoreLimit = limitInSeconds;
        seconds = 0;
    }

    /** Eine Sekunde ist vergangen. Nach Ablauf bleibt die Zeit stehen. */
    public void tick() {
        if (isExpired()) return;
        seconds += goldenScore ? 1 : -1;
    }

    public boolean isExpired() {
        return goldenScore ? seconds >= goldenScoreLimit : seconds <= 0;
    }

    public boolean isGoldenScore() {
        return goldenScore;
    }

    public int getGoldenScoreLimit() {
        return goldenScoreLimit;
    }

    public int getSeconds() {
        return seconds;
    }
}
