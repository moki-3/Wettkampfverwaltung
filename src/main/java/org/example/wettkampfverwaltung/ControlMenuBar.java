package org.example.wettkampfverwaltung;

/*
*
* Menubar für das Control Fenster. Übernihmmt Aktionen von WettkampfManager
*
* */

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;

public class ControlMenuBar extends MenuBar {
    public interface Handler{
        void insertFight();

        void exportList(); // TODO: Implementieren

        void importList(); // TODO: Implementieren

        void openViewStage(); // TODO: Implementieren

        void fullScreenViewStage(); // TODO: Implementieren
    }

    private final Handler handler;

    public ControlMenuBar(Handler handler) {
        this.handler = handler;
        setUseSystemMenuBar(true);

        Menu datei = new Menu("Datei");
        datei.getItems().addAll(item("Liste importieren", handler::importList),
                item("Liste exportieren", handler::exportList));


        Menu kampf = new Menu("Kampf");
        kampf.getItems().addAll(
                item("Kampf einfügen", handler::insertFight)
        );

        Menu viewStage = new Menu("ViewStage");
        viewStage.getItems().addAll(
                item("ViewStage einblenden", handler::openViewStage),
                item("ViewStage Vollbild", handler::fullScreenViewStage)
        );

        getMenus().addAll(datei, kampf, viewStage);
    }

    private static MenuItem item(String name, Runnable handler) {
        MenuItem item = new MenuItem(name);
        item.setOnAction(event -> handler.run());
        return item;
    }
}
