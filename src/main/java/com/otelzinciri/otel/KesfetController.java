package com.otelzinciri.otel;

import com.otelzinciri.Main;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import java.net.URL;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

/** Ana ekran (Keşfet). Şehir seçimi; öne çıkan kartı, otel listesini ve haritayı birlikte değiştirir. */
public class KesfetController {

    // Haritadaki şehir noktaları (harita çiziminin 640x300'lük koordinatlarında)
    private static final Map<String, double[]> KONUMLAR = new HashMap<>();

    static {
        KONUMLAR.put("İstanbul", new double[]{106, 84});
        KONUMLAR.put("İzmir", new double[]{112, 182});
        KONUMLAR.put("Antalya", new double[]{232, 226});
        KONUMLAR.put("Kapadokya", new double[]{330, 160});
    }

    // "Şu an zincirde" kutusundaki anlar: başlık, alt yazı
    private static final String[][] ANLAR = {
        {"Alaçatı'da gün batımı", "Nar Alaçatı · 17:42"},
        {"Göreme'de balonlar", "Nar Göreme · 06:50"},
        {"Kaş'ta dalış turu", "Nar Kaş · 09:00"},
        {"Galata'da çatı akşamı", "Nar Galata · 19:30"}
    };

    @FXML private StackPane kahramanBlok;
    @FXML private Label ozetEtiketi;
    @FXML private Label miniAd;
    @FXML private Label miniAlt;
    @FXML private StackPane kahramanFoto;
    @FXML private ComboBox<String> sehirKutusu;
    @FXML private DatePicker girisSecici;
    @FXML private DatePicker cikisSecici;
    @FXML private ToggleGroup kisiGrubu;

    @FXML private VBox sehirSutunu;
    @FXML private StackPane oneCikanFoto;
    @FXML private Label oneCikanUst;
    @FXML private Label oneCikanAd;
    @FXML private Label oneCikanAciklama;
    @FXML private Label oneCikanFiyat;

    @FXML private Label anBaslik;
    @FXML private Label anAlt;

    @FXML private VBox otelListesi;
    @FXML private Group haritaAlani;

    private String seciliSehir;
    private Otel oneCikanOtel;
    private int anSirasi = 0;

    @FXML
    public void initialize() {
        List<String> sehirler = Servisler.otel().sehirler();
        List<Otel> oteller = Servisler.otel().otelleriGetir();

        int odaSayisi = 0;
        for (Otel otel : oteller) {
            odaSayisi += otel.getOdalar().size();
        }
        ozetEtiketi.setText(sehirler.size() + " ŞEHİR · " + oteller.size() + " OTEL · " + odaSayisi + " ODA");

        sehirKutusu.getItems().addAll(sehirler);
        girisSecici.setValue(LocalDate.now().plusDays(7));
        cikisSecici.setValue(LocalDate.now().plusDays(10));

        // Mavi bloğun dışına taşan dalgaları köşelerden kes
        Rectangle blokKirpma = new Rectangle();
        blokKirpma.setArcWidth(80);
        blokKirpma.setArcHeight(80);
        blokKirpma.widthProperty().bind(kahramanBlok.widthProperty());
        blokKirpma.heightProperty().bind(kahramanBlok.heightProperty());
        kahramanBlok.setClip(blokKirpma);

        // Büyük fotoğraf ve yanındaki küçük kart aynı oteli gösterir (son otel: örnek veride Kapadokya)
        if (!oteller.isEmpty()) {
            Otel vitrin = oteller.get(oteller.size() - 1);
            fotoKoy(kahramanFoto, vitrin.getGorsel(), 400, 400);
            miniAd.setText(vitrin.getAd());
            miniAlt.setText(vitrin.getSehir() + " · " + Format.para(enUcuzFiyat(vitrin)) + " / gece");
        }

        if (!sehirler.isEmpty()) {
            String ilk = sehirler.contains("İzmir") ? "İzmir" : sehirler.get(0);
            sehirSec(ilk);
        }
    }

    // ---------- Şehir seçimi: her şeyi buradan güncelliyoruz ----------

    private void sehirSec(String sehir) {
        seciliSehir = sehir;
        sehirKutusu.setValue(sehir);
        List<Otel> oteller = Servisler.otel().sehreGoreOteller(sehir);
        oneCikanOtel = oteller.isEmpty() ? null : oteller.get(0);

        sehirSutunuDoldur();
        oneCikanDoldur();
        otelListesiDoldur(oteller);
        haritaCiz();
    }

    private void sehirSutunuDoldur() {
        sehirSutunu.getChildren().clear();
        for (String sehir : Servisler.otel().sehirler()) {
            List<Otel> oteller = Servisler.otel().sehreGoreOteller(sehir);

            StackPane foto = new StackPane();
            foto.getStyleClass().add("foto-yer");
            foto.setPrefSize(144, 96);
            foto.setMaxSize(144, 96);
            if (!oteller.isEmpty()) {
                fotoKoy(foto, oteller.get(0).getGorsel(), 144, 96);
            }

            Label ad = new Label(sehir + " · " + oteller.size() + " otel");
            VBox icerik = new VBox(6, foto, ad);

            Button dugme = new Button();
            dugme.setGraphic(icerik);
            dugme.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            dugme.getStyleClass().add("sehir-dugmesi");
            if (sehir.equals(seciliSehir)) {
                dugme.getStyleClass().add("secili");
            }
            dugme.setOnAction(e -> sehirSec(sehir));
            sehirSutunu.getChildren().add(dugme);
        }
    }

    private void oneCikanDoldur() {
        if (oneCikanOtel == null) {
            oneCikanAd.setText("Bu şehirde otel yok");
            return;
        }
        oneCikanUst.setText("ÖNE ÇIKAN · " + seciliSehir.toUpperCase(Locale.forLanguageTag("tr-TR")));
        oneCikanAd.setText(oneCikanOtel.getAd());
        oneCikanAciklama.setText(oneCikanOtel.getAciklama());
        oneCikanFiyat.setText(Format.para(enUcuzFiyat(oneCikanOtel)));
        fotoKoy(oneCikanFoto, oneCikanOtel.getGorsel(), 560, 300);
    }

    private void otelListesiDoldur(List<Otel> oteller) {
        otelListesi.getChildren().clear();
        String[] renkler = {"harf-erik", "harf-mavi", "harf-sari", "harf-koyu"};
        for (int i = 0; i < oteller.size(); i++) {
            Otel otel = oteller.get(i);

            Label harf = new Label(String.valueOf((char) ('A' + i)));
            harf.getStyleClass().addAll("harf", renkler[i % renkler.length]);

            StackPane foto = new StackPane();
            foto.getStyleClass().add("foto-yer");
            foto.setPrefSize(76, 58);
            foto.setMaxSize(76, 58);
            fotoKoy(foto, otel.getGorsel(), 76, 58);

            Label ad = new Label(otel.getAd());
            ad.getStyleClass().add("satir-baslik");
            String semt = otel.getSemt() != null ? otel.getSemt() : otel.getSehir();
            Label alt = new Label(semt + " · " + otel.getYildiz() + " yıldız");
            alt.getStyleClass().add("soluk");
            VBox yazilar = new VBox(2, ad, alt);
            HBox.setHgrow(yazilar, Priority.ALWAYS);

            Label fiyat = new Label(Format.para(enUcuzFiyat(otel)));
            fiyat.getStyleClass().add("kod-yazi");

            HBox satir = new HBox(14, harf, foto, yazilar, fiyat);
            satir.getStyleClass().add("otel-satiri");
            satir.setOnMouseClicked(e -> oteliAc(otel));
            otelListesi.getChildren().add(satir);
        }
    }

    private void haritaCiz() {
        // İlk eleman haritanın kendisi (FXML'deki SVGPath'ler), eski noktaları silip yeniden çiziyoruz
        haritaAlani.getChildren().removeIf(n -> n.getStyleClass().contains("harita-noktasi"));

        for (String sehir : Servisler.otel().sehirler()) {
            double[] konum = KONUMLAR.get(sehir);
            if (konum == null) {
                continue; // haritada yeri tanımlı olmayan şehir
            }
            boolean secili = sehir.equals(seciliSehir);

            Circle daire = new Circle(20);
            daire.getStyleClass().addAll("harita-pin", secili ? "harita-pin-erik" : "harita-pin-mavi");
            Label sayi = new Label(String.valueOf(Servisler.otel().sehreGoreOteller(sehir).size()));
            sayi.getStyleClass().add(secili ? "pin-yazi-acik" : "pin-yazi");

            StackPane nokta = new StackPane();
            if (secili) {
                Circle halka = new Circle(20);
                halka.getStyleClass().add("harita-nabiz");
                nabizAnimasyonu(halka);
                nokta.getChildren().add(halka);
            }
            nokta.getChildren().addAll(daire, sayi);
            nokta.getStyleClass().add("harita-noktasi");
            nokta.setLayoutX(konum[0] - 20);
            nokta.setLayoutY(konum[1] - 20);
            nokta.setOnMouseClicked(e -> sehirSec(sehir));
            haritaAlani.getChildren().add(nokta);
        }
    }

    private void nabizAnimasyonu(Circle halka) {
        ScaleTransition buyu = new ScaleTransition(Duration.seconds(2.2), halka);
        buyu.setFromX(1);
        buyu.setFromY(1);
        buyu.setToX(2.4);
        buyu.setToY(2.4);
        FadeTransition sol = new FadeTransition(Duration.seconds(2.2), halka);
        sol.setFromValue(0.6);
        sol.setToValue(0);
        ParallelTransition nabiz = new ParallelTransition(buyu, sol);
        nabiz.setCycleCount(Animation.INDEFINITE);
        nabiz.play();
    }

    // ---------- Yardımcılar ----------

    private double enUcuzFiyat(Otel otel) {
        double enUcuz = Double.MAX_VALUE;
        for (Oda oda : otel.getOdalar()) {
            enUcuz = Math.min(enUcuz, oda.getTabanFiyat());
        }
        return otel.getOdalar().isEmpty() ? 0 : enUcuz;
    }

    /**
     * Fotoğraf varsa kutunun içine yerleştirir; yoksa gri alan olarak kalır.
     * Fotoğraf kutuyu tamamen kaplar (taşan kısım kesilir), köşeler kutunun şekline uyar.
     */
    private void fotoKoy(StackPane kutu, String dosya, double genislik, double yukseklik) {
        kutu.getChildren().removeIf(n -> n instanceof ImageView);
        if (dosya == null || dosya.isBlank()) {
            return;
        }
        URL adres = Main.class.getResource("gorseller/" + dosya);
        if (adres == null) {
            return;
        }
        Image resim = new Image(adres.toExternalForm(), true);
        ImageView gorunum = new ImageView(resim);
        gorunum.setFitWidth(genislik);
        gorunum.setFitHeight(yukseklik);
        gorunum.setSmooth(true);

        // "Kapla": resmin ortasından kutu oranında bir parça alıyoruz
        resim.progressProperty().addListener((o, eski, yeni) -> {
            if (yeni.doubleValue() >= 1.0) {
                double oran = Math.max(genislik / resim.getWidth(), yukseklik / resim.getHeight());
                double w = genislik / oran;
                double h = yukseklik / oran;
                gorunum.setViewport(new Rectangle2D((resim.getWidth() - w) / 2, (resim.getHeight() - h) / 2, w, h));
            }
        });

        if (kutu.getStyleClass().contains("organik")) {
            gorunum.setClip(organikKirpma(genislik));
        } else {
            Rectangle kose = new Rectangle(genislik, yukseklik);
            kose.setArcWidth(36);
            kose.setArcHeight(36);
            gorunum.setClip(kose);
        }
        kutu.getChildren().removeIf(n -> n instanceof Label); // "Otel fotoğrafı" yazısını kaldır
        kutu.getChildren().add(0, gorunum);
    }

    private SVGPath organikKirpma(double boyut) {
        SVGPath sekil = new SVGPath();
        sekil.setContent("M200 16 C 300 9 391 100 382 200 C 375 309 282 391 182 382 C 73 373 13 291 20 182 C 27 82 109 22 200 16 Z");
        double olcek = boyut / 400.0;
        sekil.setScaleX(olcek);
        sekil.setScaleY(olcek);
        sekil.setTranslateX((boyut - 400) / 2);
        sekil.setTranslateY((boyut - 400) / 2);
        return sekil;
    }

    private void oteliAc(Otel otel) {
        Secim.seciliOtel = otel;
        EkranYoneticisi.ac(EkranYoneticisi.OTEL_DETAY);
    }

    // ---------- Butonlar ----------

    @FXML
    private void odalariBul() {
        Secim.giris = girisSecici.getValue();
        Secim.cikis = cikisSecici.getValue();
        Secim.kisiSayisi = kisiGrubu.getSelectedToggle() == null
                ? 2
                : Integer.parseInt((String) kisiGrubu.getSelectedToggle().getUserData());

        // Oda arama ekranı şehri seçili otelden okuyor; seçilen şehrin ilk otelini veriyoruz
        String sehir = sehirKutusu.getValue() != null ? sehirKutusu.getValue() : seciliSehir;
        List<Otel> oteller = Servisler.otel().sehreGoreOteller(sehir);
        Secim.seciliOtel = oteller.isEmpty() ? null : oteller.get(0);

        EkranYoneticisi.ac(EkranYoneticisi.ODA_ARAMA);
    }

    @FXML
    private void sehirKutusuDegisti() {
        String sehir = sehirKutusu.getValue();
        if (sehir != null && !sehir.equals(seciliSehir)) {
            sehirSec(sehir);
        }
    }

    @FXML
    private void oneCikaniIncele() {
        if (oneCikanOtel != null) {
            oteliAc(oneCikanOtel);
        }
    }

    @FXML
    private void tumOteller() {
        Secim.seciliOtel = oneCikanOtel;
        EkranYoneticisi.ac(EkranYoneticisi.ODA_ARAMA);
    }

    @FXML
    private void sonrakiAn() {
        anSirasi = (anSirasi + 1) % ANLAR.length;
        anGoster();
    }

    @FXML
    private void oncekiAn() {
        anSirasi = (anSirasi - 1 + ANLAR.length) % ANLAR.length;
        anGoster();
    }

    private void anGoster() {
        anBaslik.setText(ANLAR[anSirasi][0]);
        anAlt.setText(ANLAR[anSirasi][1]);
    }
}
