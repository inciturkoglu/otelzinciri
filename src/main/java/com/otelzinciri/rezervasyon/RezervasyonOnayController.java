package com.otelzinciri.rezervasyon;

import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Oda;
import com.otelzinciri.otel.OdaTipi;
import java.time.temporal.ChronoUnit;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.OtelSistemiException;
import javafx.scene.layout.StackPane;
import com.otelzinciri.ortak.Gorsel;

public class RezervasyonOnayController {

    @FXML
    private Label otelEtiketi;

    @FXML
    private Label odaEtiketi;

    @FXML
    private Label tarihEtiketi;

    @FXML
    private Label kisiEtiketi;

    @FXML
    private Label fiyatEtiketi;

    @FXML
    private StackPane odaFotoKutusu;

    @FXML
    public void initialize() {
        Oda oda = Secim.seciliOda;
        if (oda == null) {
            otelEtiketi.setText("Önce bir oda seçmelisiniz.");
            return;
        }

        long gece = ChronoUnit.DAYS.between(Secim.giris, Secim.cikis);
        double fiyat = Servisler.fiyat().toplamFiyat(oda, Secim.giris, Secim.cikis);

        odaFotoKutusu.getChildren().setAll(Gorsel.odaKemerFoto(oda, 200, 290));
        otelEtiketi.setText(oda.getOtel().getAd() + " - Oda " + oda.getOdaNo());
        odaEtiketi.setText(tipYazisi(oda.getTip()) + ", " + oda.getKapasite() + " kişilik");
        tarihEtiketi.setText(Format.tarih(Secim.giris) + " - " + Format.tarih(Secim.cikis) + " (" + gece + " gece)");
        kisiEtiketi.setText(Secim.kisiSayisi + " kişi");
        fiyatEtiketi.setText(Format.para(fiyat));
    }

    @FXML
    private void geri() {
        EkranYoneticisi.ac(EkranYoneticisi.ODA_ARAMA);
    }

    @FXML
    private void fiyatDokumu() {
        EkranYoneticisi.pencereAc(EkranYoneticisi.FIYAT_DOKUMU, "Fiyat dökümü");
    }
        @FXML
    private void onayla() {
        if (Secim.seciliOda == null) {
            Bildirim.hata("Rezervasyonu onaylamak için önce bir oda seçmelisiniz. Oda arama ekranına dönün.");
            return;
        }

        if (!(Servisler.oturum().aktifKullanici() instanceof Musteri)) {
            Bildirim.hata("Rezervasyon için müşteri hesabıyla giriş yapmalısınız.");
            return;
        }
        Musteri musteri = (Musteri) Servisler.oturum().aktifKullanici();

        try {
            Rezervasyon rezervasyon = Servisler.rezervasyon().rezervasyonYap(
                    musteri, Secim.seciliOda, Secim.giris, Secim.cikis, Secim.kisiSayisi);
            Secim.sonRezervasyon = rezervasyon;
            Bildirim.basari("Rezervasyonunuz oluşturuldu.");
            EkranYoneticisi.ac(EkranYoneticisi.BILET);
        } catch (OtelSistemiException e) {
            Bildirim.hata(e.getMessage());
        }
    }

    private String tipYazisi(OdaTipi tip) {
        return switch (tip) {
            case STANDART -> "Standart oda";
            case AILE -> "Aile odası";
            case SUIT -> "Suit";
        };
    }
}
