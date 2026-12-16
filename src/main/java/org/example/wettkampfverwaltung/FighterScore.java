package org.example.wettkampfverwaltung;

/** Wertungen und Strafen einer Seite in einem Kampf. */
public class FighterScore {
    private static final int MAX_WAZA_ARI = 2;
    private static final int MAX_SHIDO = 3;

    private int ippon = 0;
    private int wazaAri = 0;
    private int yuko = 0;
    private int shido = 0;
    private boolean hansokuMake = false;

    public void addIppon() {
        ippon = 1;
    }

    public void removeIppon() {
        ippon = 0;
    }

    public void addWazaAri() {
        wazaAri = Math.min(wazaAri + 1, MAX_WAZA_ARI);
    }

    public void removeWazaAri() {
        wazaAri = Math.max(wazaAri - 1, 0);
    }

    public void addYuko() {
        yuko++;
    }

    public void removeYuko() {
        yuko = Math.max(yuko - 1, 0);
    }

    /** Der dritte Shido ist ein Hansoku-make. */
    public void addShido() {
        shido = Math.min(shido + 1, MAX_SHIDO);
        if (shido == MAX_SHIDO) hansokuMake = true;
    }

    /** Nimmt auch ein Hansoku-make zurück. */
    public void removeShido() {
        shido = Math.max(shido - 1, 0);
        hansokuMake = false;
    }

    public void giveHansokuMake() {
        hansokuMake = true;
    }

    /** Nimmt ein direktes Hansoku-make zurück. Eines aus drei Shidos bleibt bestehen. */
    public void revokeDirectHansokuMake() {
        if (shido < MAX_SHIDO) hansokuMake = false;
    }

    /** Ippon oder zwei Waza-ari beenden den Kampf. */
    public boolean isWinning() {
        return ippon > 0 || wazaAri >= MAX_WAZA_ARI;
    }

    /** Punkte für Anzeige und Vergleich, höchstens 100. */
    public int total() {
        return isWinning() ? 100 : Math.min(wazaAri * 10 + yuko, 100);
    }

    public int getIppon() {
        return ippon;
    }

    public int getWazaAri() {
        return wazaAri;
    }

    public int getYuko() {
        return yuko;
    }

    public int getShido() {
        return shido;
    }

    public boolean isHansokuMake() {
        return hansokuMake;
    }
}
