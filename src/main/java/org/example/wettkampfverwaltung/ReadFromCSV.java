package org.example.wettkampfverwaltung;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

/**
 * Liest die Kämpfe aus einer CSV-Datei: UTF-8, Komma als Trennzeichen, keine Kopfzeile, Spalten
 * name01, verein01, name02, verein02, altersklasse, gewichtsklasse.
 */
public final class ReadFromCSV {
    private static final int COLUMNS = 6;
    private static final char BYTE_ORDER_MARK = '﻿';

    private static final CSVFormat FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(',')
            .setIgnoreEmptyLines(true)
            .get();

    private ReadFromCSV() {
    }

    /**
     * @throws IOException              wenn die Datei nicht gelesen werden kann
     * @throws IllegalArgumentException wenn eine Zeile nicht genau 6 Spalten hat
     */
    public static List<FighterPair> read(File csvFile) throws IOException {
        List<FighterPair> fights = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvFile.toPath(), StandardCharsets.UTF_8)) {
            skipByteOrderMark(reader);
            try (CSVParser parser = FORMAT.parse(reader)) {
                for (CSVRecord row : parser) fights.add(toFight(row));
            }
        }
        return fights;
    }

    private static void skipByteOrderMark(BufferedReader reader) throws IOException {
        reader.mark(1);
        if (reader.read() != BYTE_ORDER_MARK) reader.reset();
    }

    private static FighterPair toFight(CSVRecord row) {
        if (row.size() != COLUMNS) {
            throw new IllegalArgumentException("Zeile " + row.getRecordNumber() + " hat " + row.size()
                    + " statt " + COLUMNS + " Spalten.");
        }
        return new FighterPair(
                new Fighter(row.get(0).trim(), row.get(1).trim()),
                new Fighter(row.get(2).trim(), row.get(3).trim()),
                row.get(4).trim(), row.get(5).trim());
    }
}
