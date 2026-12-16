package org.example.wettkampfverwaltung;

/**
 * Der Festhalter. Es gibt nur eine Zeit für beide Seiten: Wechselt der Festhalter
 * von Weiß zu Blau oder umgekehrt, läuft sie für die andere Seite weiter.
 */
public class OsaeKomi {
    static final int IPPON_SECONDS = 20;
    static final int WAZA_ARI_SECONDS = 15;

    private final FighterPair fight;

    private Side holder = null; // wem die Zeit gehört, auch nach Toketa
    private int seconds = 0;
    private boolean active = false;
    private boolean wazaAriAwarded = false; // Waza-ari für diesen abgebrochenen Festhalter schon vergeben
    private boolean completed = false;      // volle Zeit erreicht

    public OsaeKomi(FighterPair fight) {
        this.fight = fight;
    }

    /**
     * Startet den Festhalter für eine Seite. Die Zeit läuft weiter, wenn er von der anderen Seite
     * wechselt oder nach Toketa ohne Wertung fortgesetzt wird. Sonst beginnt sie bei 0.
     *
     * @return true, wenn die andere Seite beim Wechsel einen Waza-ari bekommen hat
     */
    public boolean start(Side side) {
        boolean awarded = false;
        if (completed || (holder == side && wazaAriAwarded)) {
            seconds = 0;
        } else if (holder == side.opponent()) {
            awarded = stop();
        }
        holder = side;
        active = true;
        wazaAriAwarded = false;
        completed = false;
        return awarded;
    }

    /**
     * Hält die Zeit an (Toketa, Matte oder Wechsel). Ab 15 Sekunden gibt es einen Waza-ari,
     * wenn die haltende Seite noch keinen hat.
     *
     * @return true, wenn ein Waza-ari vergeben wurde
     */
    public boolean stop() {
        active = false;
        if (holder == null || completed || wazaAriAwarded) return false;
        if (seconds < WAZA_ARI_SECONDS || holderScore().getWazaAri() > 0) return false;
        holderScore().addWazaAri();
        wazaAriAwarded = true;
        return true;
    }

    /** Löscht den Festhalter, ohne etwas zu werten. */
    public void clear() {
        holder = null;
        seconds = 0;
        active = false;
        wazaAriAwarded = false;
        completed = false;
    }

    /**
     * Eine Sekunde ist vergangen.
     *
     * @return true, wenn der Festhalter damit den Kampf entscheidet
     */
    public boolean tick() {
        if (!active) return false;
        seconds++;
        // >=, weil die Zeit beim Wechsel schon über 15 Sekunden sein kann
        if (holderScore().getWazaAri() > 0 && seconds >= WAZA_ARI_SECONDS) {
            holderScore().addWazaAri();
        } else if (seconds >= IPPON_SECONDS) {
            holderScore().addIppon();
        } else {
            return false;
        }
        active = false;
        completed = true;
        return true;
    }

    private FighterScore holderScore() {
        return fight.score(holder);
    }

    /** Fortschritt von 0 bis 1. Mit einem Waza-ari reichen 15 Sekunden. */
    public double progress() {
        if (holder == null) return 0;
        if (completed) return 1;
        boolean shortTime = holderScore().getWazaAri() > 0 && !wazaAriAwarded;
        return Math.min(1.0, (double) seconds / (shortTime ? WAZA_ARI_SECONDS : IPPON_SECONDS));
    }

    public boolean isActive() {
        return active;
    }

    public boolean isActive(Side side) {
        return active && holder == side;
    }

    public Side getHolder() {
        return holder;
    }

    public int getSeconds() {
        return seconds;
    }
}
