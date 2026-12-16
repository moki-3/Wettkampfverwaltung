package org.example.wettkampfverwaltung;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/** Ruft im Sekundentakt eine Aktion auf. */
public interface Ticker {
    /** Startet den Takt. Die erste Sekunde beginnt dabei immer von vorne. */
    void start();

    void stop();

    static Ticker everySecond(Runnable action) {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> action.run()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        return new Ticker() {
            @Override
            public void start() {
                timeline.playFromStart();
            }

            @Override
            public void stop() {
                timeline.stop();
            }
        };
    }
}
