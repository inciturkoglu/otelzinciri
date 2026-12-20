package com.otelzinciri.rezervasyon;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Gorsel;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Otel;
import com.otelzinciri.otel.Oda;
import com.otelzinciri.otel.OdaTipi;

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
    private Label ozetEtiketi;

    @FXML
    private Label baslikEtiketi;

    @FXML
    private ComboBox<String> odaTipiKutusu;

    @FXML
    private ComboBox<String> otelKutusu;

    @FXML
    private TextField enAzFiyatAlani;

    @FXML
    private TextField enCokFiyatAlani;

    @FXML
    private ComboBox<String> siralamaKutusu;
    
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

        long gece = ChronoUnit.DAYS.between(giris, cikis);
        ozetEtiketi.setText(gece + " gece, " + kisi + " kişi");
        baslikEtiketi.setText(sehir + " · " + odalar.size() + " boş oda");

        if (odalar.isEmpty()) {
            Label bos = new Label("Bu tarihlerde boş oda bulunamadı. Başka bir tarih ya da şehir deneyin.");
            bos.getStyleClass().add("bos-durum");
            sonucKutusu.getChildren().add(bos);
            return;
        }

        for (int i = 0; i < odalar.size(); i++) {
            sonucKutusu.getChildren().add(kartOlustur(odalar.get(i), giris, cikis, kisi, i));
        }
    }

    /**
     * Bir sonucu bilet koçanı şeklinde kart olarak çizer:
     * solda fotoğraf, ortada oda bilgisi, delikli çizgi, sağda fiyat ve buton.
     */
    private HBox kartOlustur(Oda oda, LocalDate giris, LocalDate cikis, int kisi, int sira) {
        // Sol: otelin fotoğrafı (yoksa gri alan)
        VBox fotoKutusu = new VBox(Gorsel.foto(oda.getOtel().getGorsel(), 190, 150, 16));
        fotoKutusu.getStyleClass().add("sonuc-foto");

        // Orta: otel, oda, tip, kapasite, özellikler
        Label baslik = new Label(oda.getOtel().getAd() + " · Oda " + oda.getOdaNo());
        baslik.getStyleClass().add("satir-baslik-buyuk");
        Label tip = new Label(tipYazisi(oda.getTip()));
        tip.getStyleClass().addAll("rozet", tipRozeti(oda.getTip()));
        HBox baslikSatiri = new HBox(10, baslik, tip);
        baslikSatiri.getStyleClass().add("ortala-sol");

        // Otel yıldızı, semti ve ortalama puan
        Otel otel = oda.getOtel();
        String yildizlar = "★".repeat(otel.getYildiz());
        String semtYazisi = otel.getSemt().isBlank() ? "" : " · " + otel.getSemt();
        double puan = Servisler.yorum().ortalamaPuan(otel);
        String puanYazisi = puan == 0
                ? "Henüz puan yok"
                : String.format("%.1f", puan).replace('.', ',') + " puan";
        Label otelSatiri = new Label(yildizlar + semtYazisi + "  ·  " + puanYazisi);
        otelSatiri.getStyleClass().add("soluk");

        Label detay = new Label(oda.getKapasite() + " kişilik");
        detay.getStyleClass().add("soluk");

        FlowPane ozellikler = new FlowPane(6, 6);
        for (String ozellik : oda.getOzellikler()) {
            Label etiket = new Label(ozellik);
            etiket.getStyleClass().addAll("etiket", "etiket-cizgili");
            ozellikler.getChildren().add(etiket);
        }
        Region bosluk = new Region();
        VBox.setVgrow(bosluk, Priority.ALWAYS);

        VBox orta = new VBox(8, baslikSatiri, otelSatiri, detay, bosluk, ozellikler);
        orta.getStyleClass().add("sonuc-orta");
        HBox.setHgrow(orta, Priority.ALWAYS);

        // Delikli çizgi (bilet koçanı)
        Region delik = new Region();
        delik.getStyleClass().add("delik-cizgi");

        // Sağ: toplam fiyat ve buton
        long gece = ChronoUnit.DAYS.between(giris, cikis);
        double toplam = Servisler.fiyat().toplamFiyat(oda, giris, cikis);

        Label ustYazi = new Label(gece + " GECE TOPLAM");
        ustYazi.getStyleClass().add("ust-etiket-koyu");
        Label fiyat = new Label(Format.para(toplam));
        fiyat.getStyleClass().add("fiyat-koyu");
        Region bosluk2 = new Region();
        VBox.setVgrow(bosluk2, Priority.ALWAYS);
        Button yap = new Button("Rezervasyon yap");
        yap.getStyleClass().add("btn-vurgu");
        yap.setOnAction(e -> rezervasyonaGec(oda, giris, cikis, kisi));

        Button dokum = new Button("Fiyat dökümü");
        dokum.getStyleClass().add("btn-ikincil");
        dokum.setOnAction(e -> {
            secimiDoldur(oda, giris, cikis, kisi);
            EkranYoneticisi.pencereAc(EkranYoneticisi.FIYAT_DOKUMU, "Fiyat dökümü");
        });

        Button otelDetay = new Button("Otel detayı");
        otelDetay.getStyleClass().add("metin-baglanti");
        otelDetay.setOnAction(e -> {
            secimiDoldur(oda, giris, cikis, kisi);
            Secim.seciliOtel = oda.getOtel();
            EkranYoneticisi.ac(EkranYoneticisi.OTEL_DETAY);
        });

        VBox sag = new VBox(4, ustYazi, fiyat, bosluk2, yap, dokum, otelDetay);
        sag.getStyleClass().add("kocan");

        HBox kart = new HBox(fotoKutusu, orta, delik, sag);
        kart.getStyleClass().add("sonuc-karti");
        if (sira % 2 == 1) {
            kart.getStyleClass().add("sonuc-karti-pembe"); // her ikinci kart pembe
        }
        return kart;
    }

    private String tipYazisi(OdaTipi tip) {
        return switch (tip) {
            case STANDART -> "Standart";
            case AILE -> "Aile odası";
            case SUIT -> "Suit";
        };
    }

    private String tipRozeti(OdaTipi tip) {
        return switch (tip) {
            case STANDART -> "rozet-mavi";
            case AILE -> "rozet-yesil";
            case SUIT -> "rozet-sari";
        };
    }

    private void secimiDoldur(Oda oda, LocalDate giris, LocalDate cikis, int kisi) {
        Secim.seciliOda = oda;
        Secim.giris = giris;
        Secim.cikis = cikis;
        Secim.kisiSayisi = kisi;
    }

    private void rezervasyonaGec(Oda oda, LocalDate giris, LocalDate cikis, int kisi) {
        secimiDoldur(oda, giris, cikis, kisi);

        if (EkranYoneticisi.girisGerekiyorMu(EkranYoneticisi.REZERVASYON_ONAY)) {
            return;
        }
        EkranYoneticisi.ac(EkranYoneticisi.REZERVASYON_ONAY);
    }
}
