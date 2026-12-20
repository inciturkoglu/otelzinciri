package com.otelzinciri.fiyat;

import com.otelzinciri.kullanici.Kullanici;
import com.otelzinciri.kullanici.Yonetici;
import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.FiyatMotoru;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Oda;
import com.otelzinciri.otel.Otel;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Seçilen oda ve tarih aralığı için gecelik fiyat dökümünü ve toplam tutarı gösterir. */
public class FiyatDokumuController {

    @FXML
    private VBox kokKutu;
    @FXML
    private Label odaBilgiEtiketi;
    @FXML
    private Label tabanFiyatEtiketi;
    @FXML
    private Label tarihAraligiEtiketi;
    @FXML
    private VBox satirKutusu;
    @FXML
    private Label toplamFiyatEtiketi;

    // Fişte tarihin yanına yazılan kısa gün adları (Pazartesi = 1)
    private static final String[] GUNLER = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"};

    @FXML
    private void initialize() {
        Oda oda = Secim.seciliOda;
        LocalDate giris = Secim.giris;
        LocalDate cikis = Secim.cikis;

        if (oda == null || giris == null || cikis == null) {
            odaBilgiEtiketi.setText("Seçili oda bilgisi bulunamadı.");
            tabanFiyatEtiketi.setText("");
            tarihAraligiEtiketi.setText("Lütfen oda arama ekranından oda ve tarih seçin.");
            toplamFiyatEtiketi.setText(Format.para(0));
            Bildirim.hata("Fiyat dökümü için oda ve tarih bilgisi eksik. Oda arama ekranından seçim yapın.");
            return;
        }

        odaBilgisiniYaz(oda, giris, cikis);
        dokumuHesapla(oda, giris, cikis);
    }

    private void odaBilgisiniYaz(Oda oda, LocalDate giris, LocalDate cikis) {
        Otel otel = oda.getOtel();
        String otelAdi = otel != null ? otel.getAd() : "Otel";
        odaBilgiEtiketi.setText(otelAdi + " - Oda " + oda.getOdaNo() + " (" + oda.getTip() + ")");
        tabanFiyatEtiketi.setText(
                "Taban fiyat: " + Format.para(oda.getTabanFiyat())
                        + " / gece  •  Kapasite: " + oda.getKapasite() + " kişi");

        long geceSayisi = ChronoUnit.DAYS.between(giris, cikis);
        tarihAraligiEtiketi.setText(
                "Giriş: " + Format.tarih(giris)
                        + "  •  Çıkış: " + Format.tarih(cikis)
                        + " (" + Math.max(0, geceSayisi) + " gece)");
    }

    private void dokumuHesapla(Oda oda, LocalDate giris, LocalDate cikis) {
        try {
            FiyatMotoru motor = Servisler.fiyat();
            List<GeceFiyati> dokum = motor.fiyatDokumu(oda, giris, cikis);
            double toplam = motor.toplamFiyat(oda, giris, cikis);

            satirKutusu.getChildren().clear();
            for (GeceFiyati gece : dokum) {
                satirKutusu.getChildren().add(geceSatiri(gece));
            }
            if (dokum.isEmpty()) {
                Label bos = new Label("Gösterilecek fiyat dökümü bulunamadı.");
                bos.getStyleClass().add("soluk");
                satirKutusu.getChildren().add(bos);
            }
            toplamFiyatEtiketi.setText(Format.para(toplam));
        } catch (RuntimeException e) {
            satirKutusu.getChildren().clear();
            toplamFiyatEtiketi.setText(Format.para(0));
            Bildirim.hata(e.getMessage());
        }
    }

    /** Fişteki bir gece: "26.12.2026 Cmt ........ 2.611,20 ₺" ve altında uygulanan kurallar. */
    private VBox geceSatiri(GeceFiyati gece) {
        Label tarih = new Label(Format.tarih(gece.getTarih()) + "  " + GUNLER[gece.getTarih().getDayOfWeek().getValue() - 1]);
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        Label tutar = new Label(Format.para(gece.getTutar()));
        HBox ustSatir = new HBox(8, tarih, bosluk, tutar);

        Label kurallar = new Label(gece.getKurallarMetni());
        kurallar.getStyleClass().add("soluk");
        kurallar.setWrapText(true);

        return new VBox(2, ustSatir, kurallar);
    }

    @FXML
    private void geriDon() {
        Stage pencere = kokKutu.getScene() != null ? (Stage) kokKutu.getScene().getWindow() : null;
        if (pencere != null && pencere != EkranYoneticisi.anaPencere()) {
            pencere.close();
            return;
        }
        Kullanici aktif = Servisler.oturum().aktifKullanici();
        String hedefEkran = aktif instanceof Yonetici ? aktif.anaEkran() : EkranYoneticisi.ODA_ARAMA;
        EkranYoneticisi.ac(hedefEkran);
    }
}
