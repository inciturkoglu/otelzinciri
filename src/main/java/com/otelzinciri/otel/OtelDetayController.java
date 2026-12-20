package com.otelzinciri.otel;

import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Gorsel;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.control.Spinner;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/** Otel detay sayfası. Hangi otelin gösterileceği Secim.seciliOtel'den gelir. */
public class OtelDetayController {

    // Film karelerinin ve etiketlerin sırayla alacağı renkler
    private static final String[] ZEMINLER = {"zemin-mavi", "zemin-pembe", "zemin-yesil", "zemin-sari", "zemin-krem"};
    private static final String[] ETIKETLER = {"etiket-mavi", "etiket-pembe", "etiket-yesil", "etiket-sari"};

    @FXML private StackPane fotoKutusu;
    @FXML private HBox filmSeridi;
    @FXML private Label ustEtiketi;
    @FXML private Label adEtiketi;
    @FXML private Label altEtiketi;
    @FXML private FlowPane etiketKutusu;
    @FXML private Label aciklamaEtiketi;
    @FXML private DatePicker girisSecici;
    @FXML private DatePicker cikisSecici;
    @FXML private Spinner<Integer> kisiSpinner;
    @FXML private HBox anahtarKutusu;
    @FXML private Label konumEtiketi;

    private Otel otel;

    @FXML
    public void initialize() {
        otel = Secim.seciliOtel;
        if (otel == null) {
            List<Otel> hepsi = Servisler.otel().otelleriGetir();
            if (hepsi.isEmpty()) {
                adEtiketi.setText("Otel bulunamadı");
                return;
            }
            otel = hepsi.get(0);
        }

        String semt = otel.getSemt() != null ? otel.getSemt() : otel.getSehir();

        // Bilgi
        ustEtiketi.setText(semt + ", " + otel.getSehir());
        adEtiketi.setText(otel.getAd());
        altEtiketi.setText(otel.getYildiz() + " yıldızlı · " + otel.getOdalar().size() + " oda");
        aciklamaEtiketi.setText(otel.getAciklama());
        konumEtiketi.setText(semt + ", " + otel.getSehir());

        // Etiketler: önce yıldız, sonra olanaklar
        Label yildiz = new Label("★".repeat(otel.getYildiz()) + " " + otel.getYildiz() + " yıldız");
        yildiz.getStyleClass().addAll("rozet", "rozet-koyu");
        etiketKutusu.getChildren().add(yildiz);
        List<String> olanaklar = otel.getOlanaklar();
        for (int i = 0; i < olanaklar.size(); i++) {
            Label etiket = new Label(olanaklar.get(i));
            etiket.getStyleClass().addAll("etiket", ETIKETLER[i % ETIKETLER.length]);
            etiketKutusu.getChildren().add(etiket);
        }

        // Büyük fotoğraf ve film şeridi: ilk kare otelin kendisi, sonra her oda tipinin fotoğrafı.
        // Bir kareye tıklayınca büyük fotoğraf o kare olur.
        fotoGoster(otel.getGorsel());
        filmKaresiEkle(otel.getGorsel(), "Otel");
        for (OdaTipi tip : OdaTipi.values()) {
            String dosya = Gorsel.odaDosyasi(otel, tip);
            if (otelindeVar(tip) && Gorsel.varMi(dosya)) {
                filmKaresiEkle(dosya, tipYazisi(tip));
            }
        }
        // Oda fotoğrafları henüz yoksa karelerde otelin olanakları yazar
        if (filmSeridi.getChildren().size() == 1) {
            filmSeridi.getChildren().clear();
            for (int i = 0; i < Math.min(5, olanaklar.size()); i++) {
                Label yazi = new Label(olanaklar.get(i));
                StackPane kare = new StackPane(yazi);
                kare.getStyleClass().addAll("film-kare", ZEMINLER[i % ZEMINLER.length]);
                filmSeridi.getChildren().add(kare);
            }
        }

        // Rezervasyon paneli
        girisSecici.setValue(Secim.giris != null ? Secim.giris : LocalDate.now().plusDays(7));
        cikisSecici.setValue(Secim.cikis != null ? Secim.cikis : LocalDate.now().plusDays(10));
        if (Secim.kisiSayisi > 0) {
            kisiSpinner.getValueFactory().setValue(Secim.kisiSayisi);
        }

        anahtarliklariCiz();
    }

    private void fotoGoster(String dosya) {
        fotoKutusu.getChildren().setAll(Gorsel.foto(dosya, 600, 360, 24));
    }

    /** Film şeridine tıklanabilir bir fotoğraf karesi ekler; üstüne gelince adı görünür. */
    private void filmKaresiEkle(String dosya, String ad) {
        StackPane kare = Gorsel.foto(dosya, 110, 70, 3);
        kare.getStyleClass().add("tiklanir");
        Tooltip.install(kare, new Tooltip(ad));
        kare.setOnMouseClicked(e -> fotoGoster(dosya));
        filmSeridi.getChildren().add(kare);
    }

    private boolean otelindeVar(OdaTipi tip) {
        for (Oda oda : otel.getOdalar()) {
            if (oda.getTip() == tip) {
                return true;
            }
        }
        return false;
    }

    /** Her oda tipi için bir anahtarlık: en ucuz gecelik fiyat, kaç kişilik, kaç oda var. */
    private void anahtarliklariCiz() {
        String[] renkler = {"anahtarlik-mavi", "anahtarlik-erik", "anahtarlik-yesil"};
        double[] egim = {-5, 3, -2};
        int sira = 0;

        for (OdaTipi tip : OdaTipi.values()) {
            int adet = 0;
            int kapasite = 0;
            double enUcuz = Double.MAX_VALUE;
            for (Oda oda : otel.getOdalar()) {
                if (oda.getTip() == tip) {
                    adet++;
                    kapasite = Math.max(kapasite, oda.getKapasite());
                    enUcuz = Math.min(enUcuz, oda.getTabanFiyat());
                }
            }
            if (adet == 0) {
                continue; // bu otelde bu tipte oda yok
            }

            Circle halka = new Circle(11);
            halka.getStyleClass().add("anahtarlik-halka");
            Circle delik = new Circle(8);
            delik.getStyleClass().add("anahtarlik-delik");

            Label ad = new Label(tipYazisi(tip).toUpperCase(java.util.Locale.forLanguageTag("tr-TR")));
            ad.getStyleClass().add("kod-yazi");
            Label fiyat = new Label(Format.para(enUcuz));
            fiyat.getStyleClass().add("anahtarlik-fiyat");
            Label alt = new Label("gecelik · " + kapasite + " kişi · " + adet + " oda");
            alt.getStyleClass().add("anahtarlik-alt");

            VBox etiket = new VBox(delik, ad, fiyat, alt);
            etiket.getStyleClass().addAll("anahtarlik", renkler[sira % renkler.length]);

            VBox anahtar = new VBox(halka, etiket);
            anahtar.setAlignment(javafx.geometry.Pos.TOP_CENTER);
            anahtar.setRotate(egim[sira % egim.length]);
            anahtar.getStyleClass().add("tiklanir");
            anahtar.setOnMouseClicked(e -> odalariGor());

            anahtarKutusu.getChildren().add(anahtar);
            sira++;
        }
    }

    private String tipYazisi(OdaTipi tip) {
        return switch (tip) {
            case STANDART -> "Standart";
            case AILE -> "Aile odası";
            case SUIT -> "Suit";
        };
    }

    /** "← Geri" butonu: otel detayına hangi ekrandan gelindiyse oraya döner. */
    @FXML
    private void geriDon() {
        EkranYoneticisi.geriDon();
    }

    @FXML
    private void odalariGor() {
        Secim.seciliOtel = otel;
        Secim.giris = girisSecici.getValue();
        Secim.cikis = cikisSecici.getValue();
        Secim.kisiSayisi = kisiSpinner.getValue();
        EkranYoneticisi.ac(EkranYoneticisi.ODA_ARAMA);
    }
}
