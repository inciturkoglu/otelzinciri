package com.otelzinciri;

import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.ortak.VeriKlasoru;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        VeriKlasoru.hazirla();
        Servisler.kur();
        EkranYoneticisi.baslat(stage);
        EkranYoneticisi.ac(EkranYoneticisi.KESFET);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
