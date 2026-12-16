package org.example.wettkampfverwaltung;

/** Die beiden Seiten eines Kampfes: Weiß steht oben bzw. links, Blau unten bzw. rechts. */
public enum Side {
    WHITE, BLUE;

    public Side opponent() {
        return this == WHITE ? BLUE : WHITE;
    }
}
