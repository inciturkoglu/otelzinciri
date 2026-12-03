package com.otelzinciri.ortak;

import javafx.fxml.FXML;

public class YoneticiMenuController {

    @FXML
    private void panel() {
        EkranYoneticisi.ac(EkranYoneticisi.YONETICI_PANEL);
    }

    @FXML
    private void odaYonetimi() {
        EkranYoneticisi.ac(EkranYoneticisi.ODA_YONETIMI);
    }

    @FXML
    private void dolulukTakvimi() {
        EkranYoneticisi.ac(EkranYoneticisi.DOLULUK_TAKVIMI);
    }

    @FXML
    private void fiyatKurallari() {
        EkranYoneticisi.ac(EkranYoneticisi.FIYAT_KURALLARI);
    }

    @FXML
    private void gelirRaporu() {
        EkranYoneticisi.ac(EkranYoneticisi.GELIR_RAPORU);
    }
}
