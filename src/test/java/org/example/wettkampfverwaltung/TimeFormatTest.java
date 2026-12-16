package org.example.wettkampfverwaltung;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeFormatTest {
    @Test
    void formatsAndParses() {
        assertEquals("02:05", TimeFormat.format(125));
        assertEquals(90, TimeFormat.parse("01", "30").getAsInt());
        assertTrue(TimeFormat.parse("00", "00").isEmpty());
        assertTrue(TimeFormat.parse("-1", "00").isEmpty());
        assertTrue(TimeFormat.parse("1", "00").isEmpty());
    }
}
