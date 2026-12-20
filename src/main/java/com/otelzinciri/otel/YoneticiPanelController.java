package com.otelzinciri.otel;

import java.time.LocalDate;

import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

public class YoneticiPanelController 
{
    @FXML private Label tarihEtiketi;
    @FXML private Label dolulukEtiketi;
    @FXML private ProgressBar dolulukCubugu;
    @FXML private Label girisSayisiEtiketi;
    @FXML private Label gelirEtiketi;
    @FXML private Label otelSayisiEtiketi;
    @FXML private Label odaSayisiEtiketi;
    @FXML private Label enDoluEtiketi;
    @FXML private VBox dolulukListesi;
    @FXML private VBox gelenlerListesi;

    @FXML public void initialize() 
    {
        tarihEtiketi.setText("BUGÜN ·"+ Format.tarih(LocalDate.now()));
    }

    @FXML public void odaYonetiminiAc()
    {
        EkranYoneticisi.ac(EkranYoneticisi.ODA_YONETIMI);
    }
}

