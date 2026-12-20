package com.otelzinciri.otel;

import com.otelzinciri.Main;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Gorsel;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import java.net.URL;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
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

    // ---------- Harita ----------
    // Türkiye çizimi Natural Earth verisinden (kamu malı) üretildi: 600x306'lık alana basit bir izdüşümle.
    // Bir yerin (enlem, boylam) değerini aynı izdüşümle ekrandaki noktaya çeviriyoruz (bkz. haritaX, haritaY).
    private static final double HARITA_BATI = 25.3;   // haritanın sol kenarının boylamı
    private static final double HARITA_KUZEY = 42.4;  // haritanın üst kenarının enlemi
    private static final double OLCEK = 39.19;        // 1 derece enlem kaç piksel
    private static final double BOYLAM_CARPANI = Math.cos(Math.toRadians(39)); // boylamlar kuzeye doğru daralır
    private static final double PIN_YARICAPI = 20;

    // Otellerimizin olduğu şehirler (tıklanınca şehir seçilir): enlem, boylam
    private static final Map<String, double[]> SEHIR_KONUMLARI = new LinkedHashMap<>();
    // Otellerin kendi yerleri (üstüne gelince adı görünür, tıklanınca otel açılır)
    private static final Map<String, double[]> OTEL_KONUMLARI = new LinkedHashMap<>();
    // Yön bulmak için diğer büyük şehirler (sadece nokta ve isim)
    private static final Map<String, double[]> DIGER_SEHIRLER = new LinkedHashMap<>();

    static {
        SEHIR_KONUMLARI.put("İstanbul", new double[]{41.01, 28.98});
        SEHIR_KONUMLARI.put("İzmir", new double[]{38.42, 27.14});
        SEHIR_KONUMLARI.put("Antalya", new double[]{36.89, 30.70});
        SEHIR_KONUMLARI.put("Kapadokya", new double[]{38.64, 34.83});

        OTEL_KONUMLARI.put("Nar Galata", new double[]{41.026, 28.974});
        OTEL_KONUMLARI.put("Nar Moda", new double[]{40.984, 29.026});
        OTEL_KONUMLARI.put("Nar Bebek", new double[]{41.077, 29.043});
        OTEL_KONUMLARI.put("Nar Kordon", new double[]{38.437, 27.142});
        OTEL_KONUMLARI.put("Nar Alaçatı", new double[]{38.282, 26.376});
        OTEL_KONUMLARI.put("Nar Şirince", new double[]{37.944, 27.430});
        OTEL_KONUMLARI.put("Nar Kaleiçi", new double[]{36.884, 30.706});
        OTEL_KONUMLARI.put("Nar Kaş", new double[]{36.200, 29.640});
        OTEL_KONUMLARI.put("Nar Göreme", new double[]{38.643, 34.829});
        OTEL_KONUMLARI.put("Nar Uçhisar", new double[]{38.630, 34.805});

        DIGER_SEHIRLER.put("Edirne", new double[]{41.68, 26.56});
        DIGER_SEHIRLER.put("Çanakkale", new double[]{40.15, 26.41});
        DIGER_SEHIRLER.put("Bursa", new double[]{40.19, 29.06});
        DIGER_SEHIRLER.put("Eskişehir", new double[]{39.78, 30.52});
        DIGER_SEHIRLER.put("Ankara", new double[]{39.93, 32.86});
        DIGER_SEHIRLER.put("Konya", new double[]{37.87, 32.48});
        DIGER_SEHIRLER.put("Bodrum", new double[]{37.03, 27.43});
        DIGER_SEHIRLER.put("Adana", new double[]{37.00, 35.32});
        DIGER_SEHIRLER.put("Gaziantep", new double[]{37.07, 37.38});
        DIGER_SEHIRLER.put("Samsun", new double[]{41.29, 36.33});
        DIGER_SEHIRLER.put("Trabzon", new double[]{41.00, 39.72});
        DIGER_SEHIRLER.put("Erzurum", new double[]{39.90, 41.27});
        DIGER_SEHIRLER.put("Diyarbakır", new double[]{37.91, 40.24});
        DIGER_SEHIRLER.put("Van", new double[]{38.50, 43.38});
    }

    // "Şu an zincirde" kutusundaki anlar: başlık, alt yazı, fotoğraf, fotoğraf yoksa gösterilecek otel fotoğrafı
    private static final String[][] ANLAR = {
        {"Galata'da çatı akşamı", "Nar Galata · 19:30", "an-istanbul.jpg", "nar-galata.jpg"},
        {"Alaçatı'da gün batımı", "Nar Alaçatı · 17:42", "an-ege.jpg", "nar-alacati.jpg"},
        {"Göreme'de balonlar", "Nar Göreme · 06:50", "an-kapadokya.jpg", "nar-goreme.jpg"}
    };
    private static final Duration AN_SURESI = Duration.seconds(6);

    // "Dört adımda" bölümündeki kemerli fotoğraf için sırayla denenen oda fotoğrafları
    private static final String[] KEMER_FOTOLARI = {
        "oda-deniz-suit.jpg", "oda-sehir-suit.jpg", "oda-magara-suit.jpg",
        "oda-deniz-standart.jpg", "oda-sehir-standart.jpg", "oda-magara-standart.jpg"
    };

    @FXML private StackPane kahramanBlok;
    @FXML private Label ozetEtiketi;
    @FXML private Label miniAd;
    @FXML private Label miniAlt;
    @FXML private StackPane miniFoto;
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
    @FXML private StackPane anFoto;
    @FXML private ProgressBar anCubugu;
    @FXML private StackPane kemerFoto;

    @FXML private VBox otelListesi;
    @FXML private Group haritaAlani;

    private String seciliSehir;
    private Otel oneCikanOtel;
    private int anSirasi = 0;
    private Timeline anZamanlayici;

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

        // Harita, kenarlarda kesilen komşu ülkeler düzgün dursun diye köşeleri yuvarlak bir çerçeveye kırpılır
        Rectangle haritaKirpma = new Rectangle(600, 306);
        haritaKirpma.setArcWidth(48);
        haritaKirpma.setArcHeight(48);
        haritaAlani.setClip(haritaKirpma);

        // Büyük fotoğraf ve yanındaki küçük kart aynı oteli gösterir: sondan başlayıp fotoğrafı olan ilk otel
        if (!oteller.isEmpty()) {
            Otel vitrin = oteller.get(oteller.size() - 1);
            for (int i = oteller.size() - 1; i >= 0; i--) {
                if (Gorsel.varMi(oteller.get(i).getGorsel())) {
                    vitrin = oteller.get(i);
                    break;
                }
            }
            fotoKoy(kahramanFoto, vitrin.getGorsel(), 400, 400);
            miniAd.setText(vitrin.getAd());
            miniAlt.setText(vitrin.getSehir() + " · " + Format.para(enUcuzFiyat(vitrin)) + " / gece");
            // Küçük kartta o otelin bir odası (oda fotoğrafı yoksa otelin kendisi)
            String miniDosya = Gorsel.odaDosyasi(vitrin, OdaTipi.SUIT);
            if (!Gorsel.varMi(miniDosya)) {
                miniDosya = Gorsel.odaDosyasi(vitrin, OdaTipi.STANDART);
            }
            fotoKoy(miniFoto, Gorsel.varMi(miniDosya) ? miniDosya : vitrin.getGorsel(), 56, 56);
        }

        // "Dört adımda" bölümündeki kemer: bulunan ilk oda fotoğrafı, hiçbiri yoksa ilk otelin fotoğrafı
        String kemerDosya = oteller.isEmpty() ? null : oteller.get(0).getGorsel();
        for (String dosya : KEMER_FOTOLARI) {
            if (Gorsel.varMi(dosya)) {
                kemerDosya = dosya;
                break;
            }
        }
        fotoKoy(kemerFoto, kemerDosya, 310, 430);

        // "Şu an zincirde": 6 saniyede bir sonraki ana geçer, alttaki çubuk o sürede dolar
        anZamanlayici = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(anCubugu.progressProperty(), 0)),
                new KeyFrame(AN_SURESI, e -> anIlerle(), new KeyValue(anCubugu.progressProperty(), 1)));
        anZamanlayici.setCycleCount(Animation.INDEFINITE);
        anGoster();
        anZamanlayici.play();
        anFoto.sceneProperty().addListener((o, eskiSahne, yeniSahne) -> {
            if (yeniSahne == null) {
                anZamanlayici.stop();
            }
        });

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
        fotoKoy(oneCikanFoto, oneCikanOtel.getGorsel(), 500, 280);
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

    /** Enlem-boylamı haritadaki x koordinatına çevirir. */
    private double haritaX(double[] konum) {
        return (konum[1] - HARITA_BATI) * OLCEK * BOYLAM_CARPANI;
    }

    /** Enlem-boylamı haritadaki y koordinatına çevirir (kuzey yukarıda). */
    private double haritaY(double[] konum) {
        return (HARITA_KUZEY - konum[0]) * OLCEK;
    }

    private void haritaCiz() {
        // İlk iki eleman haritanın kendisi (FXML'deki SVGPath'ler); noktaları silip yeniden çiziyoruz
        haritaAlani.getChildren().removeIf(n -> n.getStyleClass().contains("harita-noktasi"));

        // 1. Yön bulmak için diğer şehirler: küçük gri nokta + isim
        for (Map.Entry<String, double[]> sehir : DIGER_SEHIRLER.entrySet()) {
            double x = haritaX(sehir.getValue());
            double y = haritaY(sehir.getValue());
            Circle nokta = new Circle(x, y, 3.2);
            nokta.getStyleClass().addAll("harita-noktasi", "harita-sehir-noktasi");
            Label isim = new Label(sehir.getKey());
            isim.getStyleClass().addAll("harita-noktasi", "harita-sehir-yazi");
            isim.setLayoutX(x + 6);
            isim.setLayoutY(y - 9);
            haritaAlani.getChildren().addAll(nokta, isim);
        }

        // 2. Otellerin kendi yerleri: erik nokta; uzakta kalanların (ör. Kaş) adı da yazılır
        for (Otel otel : Servisler.otel().otelleriGetir()) {
            double[] konum = OTEL_KONUMLARI.get(otel.getAd());
            if (konum == null) {
                continue; // haritada yeri tanımlı olmayan otel
            }
            double x = haritaX(konum);
            double y = haritaY(konum);
            Circle nokta = new Circle(x, y, 5);
            nokta.getStyleClass().addAll("harita-noktasi", "harita-otel-noktasi");
            Tooltip.install(nokta, new Tooltip(otel.getAd()));
            nokta.setOnMouseClicked(e -> oteliAc(otel));
            haritaAlani.getChildren().add(nokta);

            double[] sehirKonumu = SEHIR_KONUMLARI.get(otel.getSehir());
            if (sehirKonumu != null && Math.hypot(x - haritaX(sehirKonumu), y - haritaY(sehirKonumu)) > PIN_YARICAPI + 10) {
                Label isim = new Label(otel.getAd().replace("Nar ", ""));
                isim.getStyleClass().addAll("harita-noktasi", "harita-otel-yazi");
                isim.setLayoutX(x + 8);
                isim.setLayoutY(y - 4);
                haritaAlani.getChildren().add(isim);
            }
        }

        // 3. Otellerimizin olduğu şehirler: otel sayılı büyük pin + şehir adı; tıklanınca şehir seçilir
        for (String sehir : Servisler.otel().sehirler()) {
            double[] konum = SEHIR_KONUMLARI.get(sehir);
            if (konum == null) {
                continue; // haritada yeri tanımlı olmayan şehir
            }
            double x = haritaX(konum);
            double y = haritaY(konum);
            boolean secili = sehir.equals(seciliSehir);

            Circle daire = new Circle(PIN_YARICAPI);
            daire.getStyleClass().addAll("harita-pin", secili ? "harita-pin-erik" : "harita-pin-mavi");
            Label sayi = new Label(String.valueOf(Servisler.otel().sehreGoreOteller(sehir).size()));
            sayi.getStyleClass().add(secili ? "pin-yazi-acik" : "pin-yazi");

            StackPane pin = new StackPane();
            if (secili) {
                Circle halka = new Circle(PIN_YARICAPI);
                halka.getStyleClass().add("harita-nabiz");
                nabizAnimasyonu(halka);
                pin.getChildren().add(halka);
            }
            pin.getChildren().addAll(daire, sayi);
            pin.getStyleClass().add("harita-noktasi");
            pin.setLayoutX(x - PIN_YARICAPI);
            pin.setLayoutY(y - PIN_YARICAPI);
            pin.setOnMouseClicked(e -> sehirSec(sehir));

            Label isim = new Label(sehir);
            isim.getStyleClass().addAll("harita-noktasi", "harita-pin-sehir");
            isim.setLayoutX(x + PIN_YARICAPI + 4);
            isim.setLayoutY(y - PIN_YARICAPI - 12);
            isim.setOnMouseClicked(e -> sehirSec(sehir));

            haritaAlani.getChildren().addAll(pin, isim);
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
        } else if (kutu.getStyleClass().contains("kemer")) {
            gorunum.setClip(kemerKirpma(genislik, yukseklik));
        } else {
            Rectangle kose = new Rectangle(genislik, yukseklik);
            kose.setArcWidth(36);
            kose.setArcHeight(36);
            gorunum.setClip(kose);
        }
        kutu.getChildren().removeIf(n -> n instanceof Label); // "Otel fotoğrafı" yazısını kaldır
        kutu.getChildren().add(0, gorunum);
    }

    /** Üstü yarım daire, altı hafif yuvarlak kemer şekli (stil.css'teki .kemer ile aynı). */
    private SVGPath kemerKirpma(double genislik, double yukseklik) {
        double r = genislik / 2;
        SVGPath sekil = new SVGPath();
        sekil.setContent("M0 " + r + " A" + r + " " + r + " 0 0 1 " + genislik + " " + r
                + " L" + genislik + " " + (yukseklik - 28) + " Q" + genislik + " " + yukseklik + " " + (genislik - 28) + " " + yukseklik
                + " L28 " + yukseklik + " Q0 " + yukseklik + " 0 " + (yukseklik - 28) + " Z");
        return sekil;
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
        anIlerle();
        anZamanlayici.playFromStart();
    }

    @FXML
    private void oncekiAn() {
        anSirasi = (anSirasi - 1 + ANLAR.length) % ANLAR.length;
        anGoster();
        anZamanlayici.playFromStart();
    }

    /** Ortadaki oynat butonu: anlar kendiliğinden ilerliyorsa durdurur, duruyorsa devam ettirir. */
    @FXML
    private void oynatDurdur() {
        if (anZamanlayici.getStatus() == Animation.Status.RUNNING) {
            anZamanlayici.pause();
        } else {
            anZamanlayici.play();
        }
    }

    private void anIlerle() {
        anSirasi = (anSirasi + 1) % ANLAR.length;
        anGoster();
    }

    private void anGoster() {
        anBaslik.setText(ANLAR[anSirasi][0]);
        anAlt.setText(ANLAR[anSirasi][1]);
        String dosya = Gorsel.varMi(ANLAR[anSirasi][2]) ? ANLAR[anSirasi][2] : ANLAR[anSirasi][3];
        fotoKoy(anFoto, dosya, 244, 150);
    }
}
