package com.otelzinciri.rezervasyon;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Servisler;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Secim;

public class RezervasyonlarimController {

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

    private VBox kartOlustur(Rezervasyon r) {
        VBox kart = new VBox(6);
        kart.getStyleClass().add("kart");

        Label baslik = new Label(r.getOda().getOtel().getAd() + " - Oda " + r.getOda().getOdaNo());
        baslik.getStyleClass().add("alt-baslik");

        Label tarih = new Label(Format.tarih(r.getGiris()) + " - " + Format.tarih(r.getCikis())
                + " (" + r.geceSayisi() + " gece, " + r.getKisiSayisi() + " kişi)");

        Label fiyat = new Label(Format.para(r.getToplamFiyat()));
        fiyat.getStyleClass().add("fiyat-buyuk");

        Label rozet = new Label(durumYazisi(r.getDurum()));
        rozet.getStyleClass().addAll("rozet", rozetSinifi(r.getDurum()));

        kart.getChildren().addAll(baslik, tarih, fiyat, rozet);

        if (r.getDurum() == RezervasyonDurumu.AKTIF) {
            Button iptal = new Button("İptal et");
            iptal.getStyleClass().add("btn-tehlike");
            iptal.setOnAction(e -> iptalEt(r));
            kart.getChildren().add(iptal);
        }
        if (Servisler.yorum().yorumYapabilirMi(r)) {
            Button yorum = new Button("Yorum yap");
            yorum.getStyleClass().add("btn-ikincil");
            yorum.setOnAction(e -> yorumYap(r));
            kart.getChildren().add(yorum);
        }
        return kart;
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
            case AKTIF -> "rozet-basari";
            case IPTAL -> "rozet-hata";
            default -> "rozet-uyari";
        };
    }

    private Label bosYazi(String metin) {
        Label etiket = new Label(metin);
        etiket.getStyleClass().add("bos-durum");
        return etiket;
    }
}