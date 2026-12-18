package com.otelzinciri.ortak;

import com.otelzinciri.kullanici.Kullanici;
import com.otelzinciri.kullanici.Musteri;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class UstBarController {

    @FXML
    private Label kullaniciEtiketi;
    @FXML
    private Button kesfetButonu;
    @FXML
    private Button odaAraButonu;
    @FXML
    private Button rezervasyonlarimButonu;

    @FXML
    private void initialize() {
        Kullanici aktif = Servisler.oturum().aktifKullanici();
        kullaniciEtiketi.setText(aktif == null ? "" : aktif.getAdSoyad());

        boolean musteri = aktif instanceof Musteri;
        kesfetButonu.setVisible(musteri);
        kesfetButonu.setManaged(musteri);
        odaAraButonu.setVisible(musteri);
        odaAraButonu.setManaged(musteri);
        rezervasyonlarimButonu.setVisible(musteri);
        rezervasyonlarimButonu.setManaged(musteri);
    }

    @FXML
    private void kesfet() {
        EkranYoneticisi.ac(EkranYoneticisi.KESFET);
    }

    @FXML
    private void odaAra() {
        EkranYoneticisi.ac(EkranYoneticisi.ODA_ARAMA);
    }

    @FXML
    private void rezervasyonlarim() {
        EkranYoneticisi.ac(EkranYoneticisi.REZERVASYONLARIM);
    }

    @FXML
    private void cikis() {
        Servisler.oturum().cikisYap();
        Secim.temizle();
        EkranYoneticisi.ac(EkranYoneticisi.GIRIS);
    }
}
