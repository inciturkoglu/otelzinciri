package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.rezervasyon.Rezervasyon;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/** Seçili tamamlanmış rezervasyon için puan ve yorum ekleme penceresini yönetir. */
public class YorumYazController {

    private static final String[] PUAN_ACIKLAMALARI = {
        "Puan seçin",
        "1/5 · Çok kötü",
        "2/5 · Kötü",
        "3/5 · Orta",
        "4/5 · İyi",
        "5/5 · Mükemmel"
    };

    @FXML private Label otelBilgiEtiketi;
    @FXML private HBox yildizKutusu;
    @FXML private Label puanDurumEtiketi;
    @FXML private TextArea metinAlani;
    @FXML private Button gonderButonu;

    private final List<Button> yildizButonlari = new ArrayList<>();
    private Rezervasyon rezervasyon;
    private int seciliPuan = 0;

    @FXML
    private void initialize() {
        rezervasyon = Secim.sonRezervasyon;
        if (rezervasyon != null && rezervasyon.getOda() != null && rezervasyon.getOda().getOtel() != null) {
            String otelAd = rezervasyon.getOda().getOtel().getAd();
            String sehir = rezervasyon.getOda().getOtel().getSehir();
            String tarihAraligi = Format.tarih(rezervasyon.getGiris()) + " – " + Format.tarih(rezervasyon.getCikis());
            otelBilgiEtiketi.setText(otelAd + " · " + sehir + " (" + tarihAraligi + ")");
        } else {
            otelBilgiEtiketi.setText("Seçili rezervasyon bulunamadı.");
        }

        yildizlariOlustur();
        yildizlariGuncelle(seciliPuan);
    }

    private void yildizlariOlustur() {
        yildizKutusu.getChildren().clear();
        yildizButonlari.clear();

        for (int i = 1; i <= 5; i++) {
            final int puan = i;
            Button yildiz = new Button("☆");
            yildiz.getStyleClass().add("btn-ikon");
            yildiz.setOnMouseEntered(e -> yildizlariGuncelle(puan));
            yildiz.setOnMouseExited(e -> yildizlariGuncelle(seciliPuan));
            yildiz.setOnAction(e -> {
                seciliPuan = puan;
                yildizlariGuncelle(seciliPuan);
            });
            yildizButonlari.add(yildiz);
            yildizKutusu.getChildren().add(yildiz);
        }
    }

    private void yildizlariGuncelle(int aktifPuan) {
        for (int i = 0; i < yildizButonlari.size(); i++) {
            Button buton = yildizButonlari.get(i);
            boolean dolu = (i + 1) <= aktifPuan;
            buton.setText(dolu ? "★" : "☆");
            buton.getStyleClass().remove("btn-vurgu");
            if (dolu) {
                buton.getStyleClass().add("btn-vurgu");
            }
        }
        int guvenliIndeks = Math.max(0, Math.min(5, aktifPuan));
        puanDurumEtiketi.setText(PUAN_ACIKLAMALARI[guvenliIndeks]);
    }

    @FXML
    private void gonder() {
        Kullanici aktif = Servisler.oturum().aktifKullanici();
        if (!(aktif instanceof Musteri musteri)) {
            Bildirim.hata("Yorum yapabilmek için müşteri hesabıyla giriş yapmalısınız.");
            return;
        }

        try {
            Servisler.yorum().yorumEkle(musteri, rezervasyon, seciliPuan, metinAlani.getText());
            Bildirim.basari("Yorumunuz kaydedildi. Deneyiminizi paylaştığınız için teşekkür ederiz.");
            pencereyiKapat();
        } catch (OtelSistemiException e) {
            Bildirim.hata(e.getMessage());
        }
    }

    @FXML
    private void vazgec() {
        pencereyiKapat();
    }

    private void pencereyiKapat() {
        if (gonderButonu.getScene() != null && gonderButonu.getScene().getWindow() instanceof Stage pencere) {
            pencere.close();
        }
    }
}
