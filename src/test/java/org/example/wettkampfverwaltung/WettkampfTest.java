package org.example.wettkampfverwaltung;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WettkampfTest {
    private static final Fighter ANNA = new Fighter("Anna", "A");
    private static final Fighter BEN = new Fighter("Ben", "B");
    private static final Fighter CARO = new Fighter("Caro", "C");

    private static FighterPair fight(Fighter white, Fighter blue) {
        return new FighterPair(white, blue, "U10", "-30");
    }

    private static List<Integer> points(Wettkampf wettkampf) {
        return wettkampf.getClubs().stream().map(Verein::getPoints).toList();
    }

    @Test
    void addsBothClubsOfAFight() {
        Wettkampf wettkampf = new Wettkampf(List.of(fight(ANNA, BEN)));
        assertEquals(List.of("A", "B"), wettkampf.getClubs().stream().map(Verein::getName).toList());
    }

    @Test
    void awardsClubPoints() {
        FighterPair first = fight(ANNA, BEN);
        FighterPair second = fight(ANNA, CARO);
        FighterPair sameClub = fight(ANNA, new Fighter("Alex", "A"));
        Wettkampf wettkampf = new Wettkampf(List.of(first, second, sameClub));
        wettkampf.finishFight(first, FightResult.BLUE_WINS);
        assertEquals(List.of(0, 10, 0), points(wettkampf));
        wettkampf.finishFight(second, FightResult.DRAW);
        assertEquals(List.of(3, 10, 3), points(wettkampf));
        wettkampf.finishFight(sameClub, FightResult.DRAW);
        assertEquals(List.of(6, 10, 3), points(wettkampf));
    }

    @Test
    void hansokuMakeLocksOtherFightsOfThatPersonOnly() {
        FighterPair first = fight(ANNA, BEN);
        FighterPair again = fight(CARO, ANNA);
        FighterPair namesake = fight(new Fighter("Anna", "C"), BEN);
        Wettkampf wettkampf = new Wettkampf(List.of(first, again, namesake));
        first.score(Side.WHITE).giveHansokuMake();
        wettkampf.finishFight(first, FightResult.BLUE_WINS);
        assertTrue(again.isDone());
        assertFalse(namesake.isDone());
    }

    @Test
    void hansokuMakeDoesNotLockNoNameFights() {
        Wettkampf wettkampf = new Wettkampf(Wettkampf.noNameFights());
        FighterPair first = wettkampf.getFights().get(0);
        first.score(Side.WHITE).giveHansokuMake();
        wettkampf.finishFight(first, FightResult.BLUE_WINS);
        assertTrue(first.isDone());
        assertFalse(wettkampf.getFights().get(1).isDone());
    }
}
