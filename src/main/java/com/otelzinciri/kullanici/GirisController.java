package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Servisler;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

// BAŞLANGIÇ: Test girişi için en basit hali. Kayıt bağlantısı ve gerisini Kadir yazacak.
public class GirisController {

    @FXML
    private TextField kullaniciAdiAlani;
    @FXML
    private PasswordField sifreAlani;

    @FXML
    private void girisYap() {
        try {
            Kullanici kullanici = Servisler.oturum().girisYap(kullaniciAdiAlani.getText(), sifreAlani.getText());
            EkranYoneticisi.ac(kullanici.anaEkran());
        } catch (OtelSistemiException e) {
            Bildirim.hata(e.getMessage());
        }
    }
}
