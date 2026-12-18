package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Servisler;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Yeni müşteri kayıt ekranını yönetir. */
public class KayitController {

    @FXML
    private TextField kullaniciAdiAlani;
    @FXML
    private PasswordField sifreAlani;
    @FXML
    private TextField adSoyadAlani;
    @FXML
    private TextField epostaAlani;

    @FXML
    private void kayitOl() {
        String kullaniciAdi = kullaniciAdiAlani.getText();
        String sifre = sifreAlani.getText();
        String adSoyad = adSoyadAlani.getText();
        String eposta = epostaAlani.getText();

        if (bosMu(kullaniciAdi) || bosMu(sifre) || bosMu(adSoyad) || bosMu(eposta)) {
            Bildirim.hata("Lütfen tüm alanları doldurun. Kullanıcı adı, şifre, ad soyad ve e-posta zorunludur.");
            return;
        }

        try {
            Servisler.oturum().kayitOl(kullaniciAdi, sifre, adSoyad, eposta);
            Bildirim.basari("Kayıt tamamlandı. Hesabınızla giriş yapabilirsiniz.");
            EkranYoneticisi.ac(EkranYoneticisi.GIRIS);
        } catch (OtelSistemiException e) {
            Bildirim.hata(e.getMessage());
        }
    }

    @FXML
    private void girisEkraninaDon() {
        EkranYoneticisi.ac(EkranYoneticisi.GIRIS);
    }

    private boolean bosMu(String metin) {
        return metin == null || metin.isBlank();
    }
}
