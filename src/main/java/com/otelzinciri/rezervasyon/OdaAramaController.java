package com.otelzinciri.rezervasyon;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.util.List;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Oda;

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
    public void initialize() {
        sehirKutusu.getItems().addAll(Servisler.otel().sehirler());

        if (Secim.seciliOtel != null) {
            sehirKutusu.setValue(Secim.seciliOtel.getSehir());
        }
        if (Secim.giris != null) {
            girisTarihi.setValue(Secim.giris);
        }
        if (Secim.cikis != null) {
            cikisTarihi.setValue(Secim.cikis);
        }
        if (Secim.kisiSayisi > 0) {
            kisiSpinner.getValueFactory().setValue(Secim.kisiSayisi);
        }

        if (sehirKutusu.getValue() != null && Secim.giris != null && Secim.cikis != null) {
            ara();
        }
    }

    @FXML
    private void ara() {
        LocalDate giris = girisTarihi.getValue();
        LocalDate cikis = cikisTarihi.getValue();
        String sehir = sehirKutusu.getValue();
        int kisi = kisiSpinner.getValue();

        if (giris == null || cikis == null) {
            Bildirim.hata("Tarihler seçilmedi. Giriş ve çıkış tarihini seçin.");
            return;
        }
        if (!cikis.isAfter(giris)) {
            Bildirim.hata("Çıkış tarihi girişten sonra olmalı. Tarihleri kontrol edin.");
            return;
        }
        if (giris.isBefore(LocalDate.now())) {
            Bildirim.hata("Giriş tarihi bugünden önce olamaz. Tarihleri kontrol edin.");
            return;
        }
        if (sehir == null) {
            Bildirim.hata("Şehir seçilmedi. Listeden bir şehir seçin.");
            return;
        }
        sonucKutusu.getChildren().clear();

        List<Oda> odalar = Servisler.rezervasyon().musaitOdalariBul(sehir, giris, cikis, kisi);

        if (odalar.isEmpty()) {
            Label bos = new Label("Bu tarihlerde boş oda bulunamadı. Başka bir tarih ya da şehir deneyin.");
            bos.getStyleClass().add("bos-durum");
            sonucKutusu.getChildren().add(bos);
            return;
        }

        for (Oda oda : odalar) {
            sonucKutusu.getChildren().add(kartOlustur(oda, giris, cikis, kisi));
        }
    }

    private VBox kartOlustur(Oda oda, LocalDate giris, LocalDate cikis, int kisi) {
        VBox kart = new VBox(6);
        kart.getStyleClass().add("kart");

        Label baslik = new Label(oda.getOtel().getAd() + " - Oda " + oda.getOdaNo());
        baslik.getStyleClass().add("alt-baslik");

        Label detay = new Label(oda.getTip() + ", " + oda.getKapasite() + " kişilik");
        detay.getStyleClass().add("soluk");

        Label fiyat = new Label(Format.para(oda.getTabanFiyat()) + " / gece (taban fiyat)");
        fiyat.getStyleClass().add("fiyat-buyuk");

        Button yap = new Button("Rezervasyon yap");
        yap.getStyleClass().add("btn-birincil");
        yap.setOnAction(e -> rezervasyonaGec(oda, giris, cikis, kisi));

        kart.getChildren().addAll(baslik, detay, fiyat, yap);
        return kart;
    }

    private void rezervasyonaGec(Oda oda, LocalDate giris, LocalDate cikis, int kisi) {
        Secim.seciliOda = oda;
        Secim.giris = giris;
        Secim.cikis = cikis;
        Secim.kisiSayisi = kisi;

        if (EkranYoneticisi.girisGerekiyorMu(EkranYoneticisi.REZERVASYON_ONAY)) {
            return;
        }
        EkranYoneticisi.ac(EkranYoneticisi.REZERVASYON_ONAY);
    }
}
