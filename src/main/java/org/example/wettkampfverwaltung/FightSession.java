package org.example.wettkampfverwaltung;

import java.util.function.Function;

/**
 * Ablauf des aktuellen Kampfes: Kampfzeit, Festhalter, Wertungen und Golden Score.
 * Kennt keine Oberfläche, sondern meldet Änderungen an den Listener.
 */
public class FightSession {

    public interface Listener {
        /** Nur die Zeiten haben sich geändert. */
        void timeChanged();

        /** Wertungen oder Zustand haben sich geändert. */
        void stateChanged();

        /** Der Kampf ist zu Ende, das Ergebnis muss noch bestätigt werden. */
        void fightEnded();
    }

    public enum ScoreType { IPPON, WAZA_ARI, YUKO, SHIDO }

    private final FighterPair fight;
    private final Listener listener;
    private final FightClock clock;
    private final OsaeKomi osaeKomi;
    private final Ticker clockTicker;
    private final Ticker osaeKomiTicker;

    private boolean running = false;  // zwischen Hajime und Matte
    private boolean started = false;  // es gab schon ein Hajime
    private boolean ended = false;    // wartet auf die Bestätigung des Ergebnisses
    private boolean goldenScoreAvailable = false;
    private boolean subtractMode = false; // "R Modus": die nächste Wertung wird abgezogen

    public FightSession(FighterPair fight, Listener listener) {
        this(fight, listener, Ticker::everySecond);
    }

    FightSession(FighterPair fight, Listener listener, Function<Runnable, Ticker> tickerFactory) {
        this.fight = fight;
        this.listener = listener;
        clock = new FightClock(fight.getAgeClass());
        osaeKomi = new OsaeKomi(fight);
        clockTicker = tickerFactory.apply(this::clockTick);
        osaeKomiTicker = tickerFactory.apply(this::osaeKomiTick);
    }

    // ---------- Kampfzeit ----------

    /** Hajime oder Matte. Beides beendet einen Festhalter. */
    public void toggleClock() {
        subtractMode = false;
        if (running) {
            stopClock();
        } else {
            running = true;
            started = true;
            clockTicker.start();
        }
        boolean awarded = stopOsaeKomi();
        osaeKomi.clear();
        afterAction(awarded);
    }

    private void stopClock() {
        running = false;
        clockTicker.stop();
    }

    private void clockTick() {
        clock.tick();
        listener.timeChanged();
        // Ein laufender Festhalter darf nach Ablauf der Zeit noch zu Ende gehen
        if (clock.isExpired() && !osaeKomi.isActive()) end();
    }

    // ---------- Wertungen ----------

    /** Vergibt eine Wertung, oder zieht sie im R Modus ab. */
    public void score(Side side, ScoreType type) {
        boolean subtract = subtractMode;
        subtractMode = false;
        FighterScore score = fight.score(side);
        switch (type) {
            case IPPON -> { if (subtract) score.removeIppon(); else score.addIppon(); }
            case WAZA_ARI -> { if (subtract) score.removeWazaAri(); else score.addWazaAri(); }
            case YUKO -> { if (subtract) score.removeYuko(); else score.addYuko(); }
            case SHIDO -> { if (subtract) score.removeShido(); else score.addShido(); }
        }
        afterAction(!subtract && type != ScoreType.SHIDO);
    }

    public void giveHansokuMake(Side side) {
        subtractMode = false;
        fight.score(side).giveHansokuMake();
        end();
    }

    public void toggleSubtractMode() {
        subtractMode = !subtractMode;
        afterAction(false);
    }

    public void enableSubtractMode() {
        subtractMode = true;
    }

    /**
     * @param scored ob gerade eine Wertung vergeben wurde. Im Golden Score entscheidet jede den Kampf.
     */
    private void afterAction(boolean scored) {
        listener.stateChanged();
        if (subtractMode) return; // sonst könnte man einen falschen Ippon nicht abziehen
        if (fight.hasWinningScore() || (scored && clock.isGoldenScore())) end();
    }

    // ---------- Festhalter ----------

    /** Osae-komi oder Toketa. Im R Modus wird der Festhalter zurückgesetzt. */
    public void toggleOsaeKomi(Side side) {
        if (subtractMode) {
            resetOsaeKomi(side);
            return;
        }
        boolean awarded = false;
        if (osaeKomi.isActive(side)) {
            awarded = stopOsaeKomi();
        } else if (running) {
            awarded = osaeKomi.start(side);
            osaeKomiTicker.start();
        }
        afterAction(awarded);
    }

    /** Beendet den Festhalter dieser Seite und setzt die Zeit zurück. */
    public void resetOsaeKomi(Side side) {
        subtractMode = false;
        boolean awarded = false;
        if (osaeKomi.getHolder() == side) {
            awarded = stopOsaeKomi();
            osaeKomi.clear();
        }
        afterAction(awarded);
    }

    private boolean stopOsaeKomi() {
        osaeKomiTicker.stop();
        return osaeKomi.stop();
    }

    private void osaeKomiTick() {
        boolean decided = osaeKomi.tick();
        listener.timeChanged();
        if (decided) end();
    }

    // ---------- Kampfende ----------

    /** Stoppt alles und meldet das Kampfende, bis es bestätigt oder abgebrochen wird. */
    public void end() {
        if (ended) return;
        ended = true;
        stopClock();
        stopOsaeKomi();
        listener.stateChanged();
        listener.fightEnded();
    }

    /** Das Ergebnis wurde nicht bestätigt, der Kampf geht weiter. */
    public void cancelEnd() {
        ended = false;
        for (Side side : Side.values()) fight.score(side).revokeDirectHansokuMake();
        listener.stateChanged();
    }

    public void setGoldenScoreAvailable(boolean available) {
        goldenScoreAvailable = available;
        listener.stateChanged();
    }

    public void startGoldenScore(int limitInSeconds) {
        stopClock();
        stopOsaeKomi();
        osaeKomi.clear();
        clock.startGoldenScore(limitInSeconds);
        listener.stateChanged();
    }

    // ---------- Abfragen für die Anzeige ----------

    public FighterPair getFight() {
        return fight;
    }

    public FightClock getClock() {
        return clock;
    }

    public OsaeKomi getOsaeKomi() {
        return osaeKomi;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isStarted() {
        return started;
    }

    public boolean isGoldenScoreAvailable() {
        return goldenScoreAvailable;
    }

    public boolean isSubtractMode() {
        return subtractMode;
    }
}
