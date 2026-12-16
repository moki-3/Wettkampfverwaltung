package org.example.wettkampfverwaltung;

public record Fighter(String name, String club) {
    /** Platzhalter aus den No-Name-Kämpfen. Dahinter steckt jedes Mal eine andere Person. */
    public boolean isPlaceholder() {
        return Verein.isNoClub(club)
                && (name.equals(FighterPair.NO_NAME_WHITE) || name.equals(FighterPair.NO_NAME_BLUE));
    }
}
