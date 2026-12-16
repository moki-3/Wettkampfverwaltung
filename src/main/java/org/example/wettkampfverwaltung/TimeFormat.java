package org.example.wettkampfverwaltung;

import java.util.OptionalInt;

/** Umrechnung zwischen Sekunden und der Anzeige mm:ss. */
public final class TimeFormat {
    private TimeFormat() {
    }

    public static String format(int totalSeconds) {
        return String.format("%02d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    /** Sekunden aus zwei zweistelligen Eingaben, oder leer, wenn sie ungültig oder zusammen 0 sind. */
    public static OptionalInt parse(String minutes, String seconds) {
        if (!minutes.matches("[0-9]{2}") || !seconds.matches("[0-9]{2}")) return OptionalInt.empty();
        int total = Integer.parseInt(minutes) * 60 + Integer.parseInt(seconds);
        return total > 0 ? OptionalInt.of(total) : OptionalInt.empty();
    }
}
