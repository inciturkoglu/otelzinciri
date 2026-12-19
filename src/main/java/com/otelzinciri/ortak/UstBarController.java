package com.otelzinciri.ortak;

import com.otelzinciri.kullanici.Kullanici;
import com.otelzinciri.kullanici.Musteri;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class UstBarController {

    @FXML
    private Button kesfetButonu;
    @FXML
    private Button odaAraButonu;
    @FXML
    private Button rezervasyonlarimButonu;
    @FXML
    private Label kullaniciEtiketi;
    @FXML
    private Button girisButonu;
    @FXML
    private Button kayitButonu;
    @FXML
    private Button cikisButonu;

    @FXML
    private void initialize() {
        Kullanici aktif = Servisler.oturum().aktifKullanici();
        boolean girisYapildi = aktif != null;
        boolean musteriMi = aktif instanceof Musteri;
        boolean yoneticiDegil = !girisYapildi || musteriMi;

        goster(kesfetButonu, yoneticiDegil);
        goster(odaAraButonu, yoneticiDegil);
        goster(rezervasyonlarimButonu, musteriMi);
        goster(girisButonu, !girisYapildi);
        goster(kayitButonu, !girisYapildi);
        goster(cikisButonu, girisYapildi);

        kullaniciEtiketi.setText(girisYapildi ? aktif.getAdSoyad() : "");
        kullaniciEtiketi.setVisible(girisYapildi);
        kullaniciEtiketi.setManaged(girisYapildi);
    }

    private void goster(Button buton, boolean gorunsun) {
        buton.setVisible(gorunsun);
        buton.setManaged(gorunsun);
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
    private void girisYap() {
        Secim.girisSonrasiEkran = null;
        EkranYoneticisi.ac(EkranYoneticisi.GIRIS);
    }

    @FXML
    private void kayitOl() {
        Secim.girisSonrasiEkran = null;
        EkranYoneticisi.ac(EkranYoneticisi.KAYIT);
    }

    @FXML
    private void cikis() {
        Servisler.oturum().cikisYap();
        Secim.temizle();
        EkranYoneticisi.ac(EkranYoneticisi.KESFET);
    }
}
