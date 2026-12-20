package com.otelzinciri.rezervasyon;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Servisler;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Secim;

public class RezervasyonlarimController {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter GUN_AY = DateTimeFormatter.ofPattern("d MMM", TR);

    @FXML
    private VBox listeKutusu;

    @FXML
    public void initialize() {
        listeyiYenile();
    }

    private void listeyiYenile() {
        listeKutusu.getChildren().clear();

        if (!(Servisler.oturum().aktifKullanici() instanceof Musteri)) {
            listeKutusu.getChildren().add(bosYazi("Rezervasyonlarınızı görmek için müşteri hesabıyla giriş yapın."));
            return;
        }
        Musteri musteri = (Musteri) Servisler.oturum().aktifKullanici();
        List<Rezervasyon> liste = Servisler.rezervasyon().musterininRezervasyonlari(musteri);

        if (liste.isEmpty()) {
            listeKutusu.getChildren()
                    .add(bosYazi("Henüz rezervasyonunuz yok. Oda ara ekranından yeni bir rezervasyon yapabilirsiniz."));
            return;
        }
        for (Rezervasyon r : liste) {
            listeKutusu.getChildren().add(kartOlustur(r));
        }
    }

    /**
     * Bir rezervasyonu bilet koçanı şeklinde kart olarak çizer:
     * solda duruma göre renklenen tarih bloğu, ortada otel ve oda, sağda fiyat ve butonlar.
     */
    private HBox kartOlustur(Rezervasyon r) {
        // Sol: tarih bloğu (rengi durumdan gelir)
        Label girisYazi = new Label("GİRİŞ");
        girisYazi.getStyleClass().add("ust-etiket-koyu");
        Label girisTarihi = new Label(kisaTarih(r.getGiris()));
        girisTarihi.getStyleClass().add("tarih-buyuk");
        Label cikisTarihi = new Label("→ " + kisaTarih(r.getCikis()) + " · " + r.geceSayisi() + " gece");
        cikisTarihi.getStyleClass().add("tarih-alt");
        VBox tarihBlok = new VBox(2, girisYazi, girisTarihi, cikisTarihi);
        tarihBlok.getStyleClass().addAll("tarih-blok", blokSinifi(r.getDurum()));

        Region delik = new Region();
        delik.getStyleClass().add("delik-cizgi");

        // Orta: durum rozeti, otel ve oda, tarih ve kişi
        Label rozet = new Label(durumYazisi(r.getDurum()));
        rozet.getStyleClass().addAll("rozet", rozetSinifi(r.getDurum()));
        Label baslik = new Label(r.getOda().getOtel().getAd() + " · Oda " + r.getOda().getOdaNo());
        baslik.getStyleClass().add("satir-baslik-buyuk");
        Label tarih = new Label(Format.tarih(r.getGiris()) + " – " + Format.tarih(r.getCikis())
                + " · " + r.getKisiSayisi() + " kişi");
        tarih.getStyleClass().add("soluk");
        VBox orta = new VBox(6, rozet, baslik, tarih);
        orta.getStyleClass().add("rez-orta");
        HBox.setHgrow(orta, Priority.ALWAYS);

        // Sağ: toplam fiyat ve duruma göre butonlar
        Label fiyat = new Label(Format.para(r.getToplamFiyat()));
        fiyat.getStyleClass().add("fiyat-koyu");
        HBox butonlar = new HBox(8);
        butonlar.getStyleClass().add("ortala-sag");

        if (r.getDurum() == RezervasyonDurumu.AKTIF) {
            Button bilet = new Button("Bilet");
            bilet.getStyleClass().add("btn-birincil");
            bilet.setOnAction(e -> biletiAc(r));
            Button iptal = new Button("İptal et");
            iptal.getStyleClass().add("btn-tehlike");
            iptal.setOnAction(e -> iptalEt(r));
            butonlar.getChildren().addAll(bilet, iptal);
        }
        if (Servisler.yorum().yorumYapabilirMi(r)) {
            Button yorum = new Button("Yorum yap");
            yorum.getStyleClass().add("btn-vurgu");
            yorum.setOnAction(e -> yorumYap(r));
            butonlar.getChildren().add(yorum);
        }
        VBox sag = new VBox(10, fiyat, butonlar);
        sag.getStyleClass().add("rez-sag");

        HBox kart = new HBox(tarihBlok, delik, orta, sag);
        kart.getStyleClass().add("rez-karti");
        if (r.getDurum() == RezervasyonDurumu.IPTAL) {
            kart.getStyleClass().add("rez-karti-iptal");
        }
        return kart;
    }

    /** 2026-12-24 → "24 ARA" */
    private String kisaTarih(LocalDate tarih) {
        return tarih.format(GUN_AY).toUpperCase(TR);
    }

    private void biletiAc(Rezervasyon r) {
        Secim.sonRezervasyon = r;
        EkranYoneticisi.ac(EkranYoneticisi.BILET);
    }

    private void iptalEt(Rezervasyon r) {
        if (!Bildirim.onayla("Rezervasyonu iptal etmek istediğinize emin misiniz?")) {
            return;
        }
        try {
            Servisler.rezervasyon().iptalEt(r.getNo());
            Bildirim.basari("Rezervasyonunuz iptal edildi.");
        } catch (OtelSistemiException e) {
            Bildirim.hata(e.getMessage());
        }
        listeyiYenile();
    }

    private void yorumYap(Rezervasyon r) {
        Secim.sonRezervasyon = r;
        EkranYoneticisi.pencereAc(EkranYoneticisi.YORUM_YAZ, "Yorum yap");
        listeyiYenile();
    }

    private String durumYazisi(RezervasyonDurumu durum) {
        return switch (durum) {
            case AKTIF -> "Aktif";
            case IPTAL -> "İptal edildi";
            case GIRIS_YAPILDI -> "Giriş yapıldı";
            case TAMAMLANDI -> "Tamamlandı";
        };
    }

    private String rozetSinifi(RezervasyonDurumu durum) {
        return switch (durum) {
            case AKTIF -> "rozet-mavi";
            case GIRIS_YAPILDI -> "rozet-sari";
            case TAMAMLANDI -> "rozet-yesil";
            case IPTAL -> "rozet-pembe";
        };
    }

    private String blokSinifi(RezervasyonDurumu durum) {
        return switch (durum) {
            case AKTIF -> "tarih-blok-aktif";
            case GIRIS_YAPILDI -> "tarih-blok-giris";
            case TAMAMLANDI -> "tarih-blok-tamam";
            case IPTAL -> "tarih-blok-iptal";
        };
    }

    private Label bosYazi(String metin) {
        Label etiket = new Label(metin);
        etiket.getStyleClass().add("bos-durum");
        return etiket;
    }
}