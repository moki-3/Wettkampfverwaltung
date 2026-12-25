package org.example.wettkampfverwaltung;

/*
*
* Menubar für das Control Fenster. Übernihmmt Aktionen von WettkampfManager
*
* */

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;

public class ControlMenuBar extends MenuBar {
    public interface Handler{
        void insertFight();

        void insertNoNameFight();

        void exportList(); // TODO: Implementieren

        void importList(); // TODO: Implementieren

        void toggleScoreBoard();

        void fullScreenViewStage(); // TODO: Implementieren
    }

    private final Handler handler;

    private final CheckMenuItem showViewStage = new CheckMenuItem("ViewStage einblenden");
    private final CheckMenuItem fullScreenViewStage = new CheckMenuItem("ViewStage Vollbild");
    private BooleanBinding fullScreenActive;

    public ControlMenuBar(Handler handler) {
        this.handler = handler;
        setUseSystemMenuBar(true);

        Menu datei = new Menu("Datei");
        datei.getItems().addAll(item("Liste importieren", handler::importList),
                item("Liste exportieren", handler::exportList));

        Menu kampf = new Menu("Kampf");
        kampf.getItems().addAll(
                item("Kampf einfügen", handler::insertFight),
                item("No Name Kampf einfügen",  handler::insertNoNameFight)
        );

        showViewStage.setOnAction(event -> handler.toggleScoreBoard());
                fullScreenViewStage.setOnAction(event -> handler.fullScreenViewStage());
        Menu viewStage = new Menu("ViewStage");
        viewStage.getItems().addAll(
            showViewStage, fullScreenViewStage
        );

        getMenus().addAll(datei, kampf, viewStage);
    }

    public void watchViewStage(ReadOnlyBooleanProperty showing, ReadOnlyBooleanProperty fullscreen){
        fullScreenActive = showing.and(fullscreen);
        showing.addListener((obs, old, now) -> showViewStage.setSelected(now));
        fullScreenActive.addListener((obs, old, now) -> fullScreenViewStage.setSelected(fullScreenActive.get()));
        showViewStage.setSelected(showing.get());
        fullScreenViewStage.setSelected(fullScreenActive.get());
    }

    private static MenuItem item(String name, Runnable action) {
        MenuItem item = new MenuItem(name);
        item.setOnAction(event -> action.run());
        return item;
    }
}
