package org.example.wettkampfverwaltung;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.BufferedInputStream;
import java.util.Objects;

public final class SoundPlayer {
    private SoundPlayer() {
    }

    /** Spielt den Ton zum Kampfende. Ein Fehler darf den Kampf nicht stören und wird nur gemeldet. */
    public static void playEndFight() {
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(
                Objects.requireNonNull(SoundPlayer.class.getResourceAsStream("/sounds/sound.wav"))))) {
            Clip clip = AudioSystem.getClip();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) clip.close();
            });
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            System.err.println("Sound konnte nicht abgespielt werden: " + e.getMessage());
        }
    }
}
