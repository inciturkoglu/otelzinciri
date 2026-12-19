package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Kullanıcı giriş ekranını ve kayıt ekranına geçişi yönetir. */
public class GirisController {

    @FXML
    private TextField kullaniciAdiAlani;
    @FXML
    private PasswordField sifreAlani;

    @FXML
    private void girisYap() {
        try {
            Kullanici kullanici = Servisler.oturum().girisYap(
                    kullaniciAdiAlani.getText(),
                    sifreAlani.getText());
            String donulecekEkran = Secim.girisSonrasiEkran;
            Secim.girisSonrasiEkran = null;
            if (donulecekEkran != null && kullanici instanceof Musteri) {
                EkranYoneticisi.ac(donulecekEkran);
            } else {
                EkranYoneticisi.ac(kullanici.anaEkran());
            }
        } catch (OtelSistemiException e) {
            Bildirim.hata(e.getMessage());
        }
    }

    @FXML
    private void anaSayfayaDon() {
        Secim.girisSonrasiEkran = null;
        EkranYoneticisi.ac(EkranYoneticisi.KESFET);
    }

    @FXML
    private void kayitEkraniniAc() {
        EkranYoneticisi.ac(EkranYoneticisi.KAYIT);
    }
}
