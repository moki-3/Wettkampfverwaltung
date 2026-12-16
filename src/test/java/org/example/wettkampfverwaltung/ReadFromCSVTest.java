package org.example.wettkampfverwaltung;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReadFromCSVTest {
    @TempDir
    Path directory;

    private File csv(String content) throws IOException {
        return Files.writeString(directory.resolve("test.csv"), content).toFile();
    }

    @Test
    void readsFightsWithByteOrderMark() throws IOException {
        List<FighterPair> fights = ReadFromCSV.read(csv(
                "﻿Jörg, Verein A,Ben,\"B, Wien\",U10,-30\n\nCaro,C,Dana,D,U12,\n"));
        assertEquals(2, fights.size());
        assertEquals(new Fighter("Jörg", "Verein A"), fights.get(0).fighter(Side.WHITE));
        assertEquals(new Fighter("Ben", "B, Wien"), fights.get(0).fighter(Side.BLUE));
        assertEquals("U12", fights.get(1).getAgeClass());
        assertEquals("", fights.get(1).getWeightClass());
    }

    @Test
    void emptyFileHasNoFights() throws IOException {
        assertTrue(ReadFromCSV.read(csv("")).isEmpty());
    }

    @Test
    void rejectsWrongColumnCount() throws IOException {
        File file = csv("Anna,A,Ben,B,U10\n");
        assertThrows(IllegalArgumentException.class, () -> ReadFromCSV.read(file));
    }
}
