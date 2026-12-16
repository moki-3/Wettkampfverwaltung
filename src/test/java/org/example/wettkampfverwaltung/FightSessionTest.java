package org.example.wettkampfverwaltung;

import org.example.wettkampfverwaltung.FightSession.ScoreType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FightSessionTest {

    /** Wird im Test von Hand weitergedreht, statt auf echte Sekunden zu warten. */
    private static class ManualTicker implements Ticker {
        private final Runnable action;
        private boolean running;

        ManualTicker(Runnable action) {
            this.action = action;
        }

        @Override
        public void start() {
            running = true;
        }

        @Override
        public void stop() {
            running = false;
        }

        void tick() {
            if (running) action.run();
        }
    }

    private final List<ManualTicker> tickers = new ArrayList<>();
    private FighterPair fight;
    private FightSession session;
    private int ends;

    @BeforeEach
    void setUp() {
        newSession("U10");
    }

    private void newSession(String ageClass) {
        tickers.clear();
        ends = 0;
        fight = new FighterPair(new Fighter("Anna", "A"), new Fighter("Ben", "B"), ageClass, "-30");
        session = new FightSession(fight, new FightSession.Listener() {
            @Override
            public void timeChanged() {
            }

            @Override
            public void stateChanged() {
            }

            @Override
            public void fightEnded() {
                ends++;
            }
        }, action -> {
            ManualTicker ticker = new ManualTicker(action);
            tickers.add(ticker);
            return ticker;
        });
    }

    private void seconds(int count) {
        for (int i = 0; i < count; i++) tickers.forEach(ManualTicker::tick);
    }

    private FighterScore white() {
        return fight.score(Side.WHITE);
    }

    private FighterScore blue() {
        return fight.score(Side.BLUE);
    }

    @Test
    void fightLastsTwoMinutes() {
        for (String ageClass : new String[]{"U10", "U12", "U14"}) {
            newSession(ageClass);
            session.toggleClock();
            seconds(119);
            assertEquals(0, ends, ageClass);
            seconds(1);
            assertEquals(1, ends, ageClass);
            assertFalse(session.isRunning());
        }
    }

    @Test
    void matteAwardsWazaAriToTheHoldingSide() {
        session.toggleClock();
        session.toggleOsaeKomi(Side.BLUE);
        seconds(16);
        session.toggleClock();
        assertEquals(1, blue().getWazaAri());
        assertEquals(0, white().getWazaAri());
        assertNull(session.getOsaeKomi().getHolder());
    }

    @Test
    void toketaAwardsWazaAriOnlyOnceAndOnlyFrom15Seconds() {
        session.toggleClock();
        session.toggleOsaeKomi(Side.WHITE);
        seconds(14);
        session.toggleOsaeKomi(Side.WHITE);
        assertEquals(0, white().getWazaAri());

        session.toggleOsaeKomi(Side.WHITE); // läuft bei 14 weiter
        seconds(1);
        session.toggleOsaeKomi(Side.WHITE);
        assertEquals(1, white().getWazaAri());
        session.toggleClock();
        assertEquals(1, white().getWazaAri());
        assertEquals(0, ends);
    }

    @Test
    void newHoldAfterAwardedToketaStartsAtZero() {
        session.toggleClock();
        session.toggleOsaeKomi(Side.WHITE);
        seconds(17);
        session.toggleOsaeKomi(Side.WHITE);
        session.toggleOsaeKomi(Side.WHITE);
        assertEquals(0, session.getOsaeKomi().getSeconds());
        seconds(14);
        assertEquals(0, ends);
        seconds(1);
        assertEquals(1, ends); // zweiter Waza-ari
        assertEquals(FightResult.WHITE_WINS, fight.evaluate());
    }

    @Test
    void holdFor20SecondsIsIpponWithoutExtraWazaAri() {
        session.toggleClock();
        session.toggleOsaeKomi(Side.WHITE);
        seconds(20);
        assertEquals(1, ends);
        assertEquals(1, white().getIppon());
        assertEquals(0, white().getWazaAri());
    }

    @Test
    void switchingSidesKeepsTheTime() {
        session.toggleClock();
        session.toggleOsaeKomi(Side.WHITE);
        seconds(8);
        session.toggleOsaeKomi(Side.BLUE);
        assertEquals(8, session.getOsaeKomi().getSeconds());
        seconds(12);
        assertEquals(1, blue().getIppon());
        assertEquals(0, white().getWazaAri());
        assertEquals(1, ends);
    }

    @Test
    void switchingWorksAfterToketaAndInTheFirstSecond() {
        session.toggleClock();
        session.toggleOsaeKomi(Side.WHITE);
        session.toggleOsaeKomi(Side.BLUE);
        seconds(17);
        session.toggleOsaeKomi(Side.BLUE);
        session.toggleOsaeKomi(Side.WHITE);
        assertEquals(17, session.getOsaeKomi().getSeconds());
        assertTrue(session.getOsaeKomi().isActive(Side.WHITE));
        assertEquals(1, blue().getWazaAri());
    }

    @Test
    void holdNeedsARunningClock() {
        session.toggleOsaeKomi(Side.WHITE);
        assertFalse(session.getOsaeKomi().isActive());
    }

    @Test
    void subtractModeResetsHoldWithoutRestart() {
        session.toggleClock();
        session.toggleOsaeKomi(Side.WHITE);
        seconds(5);
        session.toggleSubtractMode();
        session.toggleOsaeKomi(Side.WHITE);
        assertFalse(session.getOsaeKomi().isActive());
        assertEquals(0, session.getOsaeKomi().getSeconds());
        assertFalse(session.isSubtractMode());
    }

    @Test
    void holdMayFinishAfterTimeIsUp() {
        session.toggleClock();
        seconds(110);
        session.toggleOsaeKomi(Side.BLUE);
        seconds(16);
        assertEquals(0, ends);
        assertEquals(0, session.getClock().getSeconds());
        session.toggleOsaeKomi(Side.BLUE);
        seconds(1);
        assertEquals(1, ends);
        assertEquals(FightResult.BLUE_WINS, fight.evaluate());
    }

    @Test
    void goldenScoreEndsAfterTimeOrAnyScore() {
        session.startGoldenScore(60);
        session.toggleClock();
        seconds(55);
        session.toggleOsaeKomi(Side.WHITE);
        seconds(10);
        assertEquals(0, ends);
        session.toggleOsaeKomi(Side.WHITE);
        seconds(1);
        assertEquals(1, ends);

        newSession("U10");
        session.startGoldenScore(60);
        session.toggleClock();
        session.score(Side.BLUE, ScoreType.SHIDO);
        assertEquals(0, ends);
        session.score(Side.BLUE, ScoreType.YUKO);
        assertEquals(1, ends);
    }

    @Test
    void wrongIpponCanBeSubtractedAfterCancel() {
        session.score(Side.WHITE, ScoreType.IPPON);
        assertEquals(1, ends);
        session.cancelEnd();
        session.toggleSubtractMode();
        session.score(Side.WHITE, ScoreType.IPPON);
        assertEquals(0, white().total());
        assertEquals(1, ends);
    }

    @Test
    void cancelRevokesDirectHansokuMakeButNotThreeShidos() {
        session.giveHansokuMake(Side.WHITE);
        assertEquals(FightResult.BLUE_WINS, fight.evaluate());
        session.cancelEnd();
        assertEquals(FightResult.DRAW, fight.evaluate());

        for (int i = 0; i < 3; i++) session.score(Side.WHITE, ScoreType.SHIDO);
        session.end();
        session.cancelEnd();
        assertEquals(FightResult.BLUE_WINS, fight.evaluate());
    }

    @Test
    void twoWazaAriBeatManyYukos() {
        for (int i = 0; i < 25; i++) blue().addYuko();
        white().addWazaAri();
        white().addWazaAri();
        assertEquals(FightResult.WHITE_WINS, fight.evaluate());
    }
}
