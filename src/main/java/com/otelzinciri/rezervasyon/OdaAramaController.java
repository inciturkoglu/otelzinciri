package com.otelzinciri.rezervasyon;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.layout.VBox;

public class OdaAramaController {

    @FXML
    private ComboBox<String> sehirKutusu;

    @FXML
    private DatePicker girisTarihi;

    @FXML
    private DatePicker cikisTarihi;

    @FXML
    private Spinner<Integer> kisiSpinner;

    @FXML
    private VBox sonucKutusu;

    @FXML
    private void ara() {
    }
}