package org.example.wettkampfverwaltung;

public enum FightResult {
    OPEN, WHITE_WINS, BLUE_WINS, DRAW;

    public static FightResult winFor(Side side) {
        return side == Side.WHITE ? WHITE_WINS : BLUE_WINS;
    }

    /** Die Seite, die gewonnen hat, oder null, wenn der Kampf offen oder unentschieden ist. */
    public Side winner() {
        return switch (this) {
            case WHITE_WINS -> Side.WHITE;
            case BLUE_WINS -> Side.BLUE;
            case OPEN, DRAW -> null;
        };
    }
}
