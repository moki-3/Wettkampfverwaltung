package org.example.wettkampfverwaltung;

/** Ein Verein mit seinen Punkten. */
public class Verein {
    public static final String NO_CLUB = "Kein Verein";

    private final String name;
    private int points = 0;
    private boolean showPoints = true; // auf der Anzeigetafel sichtbar

    public Verein(String name) {
        this.name = name;
    }

    public static boolean isNoClub(String name) {
        return NO_CLUB.equalsIgnoreCase(name);
    }

    /** "Kein Verein" ist nur ein Platzhalter und wird nirgends mit Punkten angezeigt. */
    public boolean isPlaceholder() {
        return isNoClub(name);
    }

    public void increasePoints(int amount) {
        points += amount;
    }

    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public boolean isShowPoints() {
        return showPoints;
    }

    public void setShowPoints(boolean showPoints) {
        this.showPoints = showPoints;
    }
}
