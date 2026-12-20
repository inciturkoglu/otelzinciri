package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Otel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Ana ekrandaki yorum vitrini: öne çıkan yorumlar iki bantta ters yönlere kayar.
 * Okumak için bandın üstüne gelince o bant durur.
 */
public class YorumVitriniController {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final int VITRIN_ADEDI = 12;
    private static final int ALINTI_SINIRI = 150;
    private static final double KART_GENISLIGI = 330; // stil.css'teki .yorum-karti genişliği
    private static final double ARALIK = 18;          // FXML'deki HBox spacing değeri
    private static final double KART_SURESI = 7;      // bir kart boyu kaç saniyede kayar
    private static final int EN_AZ_KART = 4;          // bant ekranı doldursun diye

    // Kartların sırayla alacağı renkler: kartın zemini + baş harf dairesi
    private static final String[][] RENKLER = {
        {"zemin-krem", "harf-koyu"},
        {"kart-erik", "harf-koyu"},
        {"zemin-mavi", "harf-erik"},
        {"zemin-pembe", "harf-koyu"},
        {"zemin-sari", "harf-erik"},
        {"kart-fume", "harf-erik"}
    };

    @FXML private VBox kokKutu;
    @FXML private Label ozetEtiketi;
    @FXML private Label bosDurumEtiketi;
    @FXML private Pane seritAKabi;
    @FXML private Pane seritBKabi;
    @FXML private HBox seritA;
    @FXML private HBox seritB;

    private final List<TranslateTransition> kaydirmalar = new ArrayList<>();

    @FXML
    private void initialize() {
        ozetiYaz();

        List<Yorum> yorumlar = Servisler.yorum().oneCikanYorumlar(VITRIN_ADEDI);
        if (yorumlar.isEmpty()) {
            bosDurumEtiketi.setVisible(true);
            bosDurumEtiketi.setManaged(true);
            gizle(seritAKabi);
            gizle(seritBKabi);
            return;
        }

        // Yorumları iki banda sırayla dağıt
        List<Yorum> ustBant = new ArrayList<>();
        List<Yorum> altBant = new ArrayList<>();
        for (int i = 0; i < yorumlar.size(); i++) {
            if (i % 2 == 0) {
                ustBant.add(yorumlar.get(i));
            } else {
                altBant.add(yorumlar.get(i));
            }
        }
        if (altBant.isEmpty()) {
            altBant.addAll(ustBant);
        }

        bandiKur(seritAKabi, seritA, ustBant, 0, false);
        bandiKur(seritBKabi, seritB, altBant, 3, true);

        // Ekran değişince animasyonlar dursun, geri gelince devam etsin
        kokKutu.sceneProperty().addListener((obs, eskiSahne, yeniSahne) -> {
            for (TranslateTransition kaydirma : kaydirmalar) {
                if (yeniSahne == null) {
                    kaydirma.stop();
                } else {
                    kaydirma.play();
                }
            }
        });
    }

    /** "10 otelde 20 yorum · ortalama ★ 4,1" */
    private void ozetiYaz() {
        int otelSayisi = 0;
        int yorumSayisi = 0;
        double puanToplami = 0;
        for (Otel otel : Servisler.otel().otelleriGetir()) {
            otelSayisi++;
            int adet = Servisler.yorum().otelYorumlari(otel).size();
            yorumSayisi += adet;
            puanToplami += Servisler.yorum().ortalamaPuan(otel) * adet;
        }
        if (yorumSayisi == 0) {
            ozetEtiketi.setText(otelSayisi + " otel · henüz yorum yok");
            return;
        }
        ozetEtiketi.setText(otelSayisi + " otelde " + yorumSayisi + " yorum · ortalama ★ "
                + String.format(TR, "%.1f", puanToplami / yorumSayisi));
    }

    /**
     * Bir bandı kartlarla doldurur ve kaydırmaya başlar.
     * Kesintisiz dönmesi için kartlar iki kez eklenir; bant bir tur kayınca başa sarar ve fark edilmez.
     */
    private void bandiKur(Pane kap, HBox serit, List<Yorum> liste, int renkKaydir, boolean tersYon) {
        List<Yorum> tur = new ArrayList<>();
        while (tur.size() < EN_AZ_KART) {
            tur.addAll(liste);
        }
        for (int tekrar = 0; tekrar < 2; tekrar++) {
            for (int i = 0; i < tur.size(); i++) {
                serit.getChildren().add(kartOlustur(tur.get(i), RENKLER[(i + renkKaydir) % RENKLER.length]));
            }
        }

        // Kabın dışına taşan kartlar görünmesin
        Rectangle kirp = new Rectangle();
        kirp.widthProperty().bind(kap.widthProperty());
        kirp.heightProperty().bind(kap.heightProperty());
        kap.setClip(kirp);

        double turUzunlugu = tur.size() * (KART_GENISLIGI + ARALIK);
        TranslateTransition kaydirma = new TranslateTransition(Duration.seconds(tur.size() * KART_SURESI), serit);
        kaydirma.setFromX(tersYon ? -turUzunlugu : 0);
        kaydirma.setToX(tersYon ? 0 : -turUzunlugu);
        kaydirma.setInterpolator(Interpolator.LINEAR);
        kaydirma.setCycleCount(Animation.INDEFINITE);
        kaydirma.play();
        kaydirmalar.add(kaydirma);

        kap.setOnMouseEntered(e -> kaydirma.pause());
        kap.setOnMouseExited(e -> kaydirma.play());
    }

    private VBox kartOlustur(Yorum yorum, String[] renk) {
        Label tirnak = new Label("“");
        tirnak.getStyleClass().add("fiyat-dev");
        VBox.setMargin(tirnak, new Insets(0, 0, -22, 0));

        Label metin = new Label(kisaAlinti(yorum.getMetin()));
        metin.getStyleClass().add("yorum-metni");
        metin.setWrapText(true);
        VBox.setVgrow(metin, Priority.ALWAYS);

        String adSoyad = yorum.getMusteri().getAdSoyad();
        Label basHarf = new Label(basHarfler(adSoyad));
        basHarf.getStyleClass().addAll("harf", renk[1]);
        Label kim = new Label(kisaAd(adSoyad) + " · " + yorum.getOtel().getAd() + "  " + yildizlar(yorum.getPuan()));
        HBox altSatir = new HBox(10, basHarf, kim);
        altSatir.setAlignment(Pos.CENTER_LEFT);

        VBox kart = new VBox(10, tirnak, metin, altSatir);
        kart.getStyleClass().addAll("yorum-karti", renk[0]);
        kart.setMaxWidth(KART_GENISLIGI);
        return kart;
    }

    private void gizle(Pane kap) {
        kap.setVisible(false);
        kap.setManaged(false);
    }

    /** "Elif Demir" → "ED" */
    private String basHarfler(String adSoyad) {
        StringBuilder harfler = new StringBuilder();
        for (String parca : adSoyad.trim().split("\\s+")) {
            if (!parca.isEmpty() && harfler.length() < 2) {
                harfler.append(parca.charAt(0));
            }
        }
        return harfler.toString().toUpperCase(TR);
    }

    /** "Elif Demir" → "Elif D." */
    private String kisaAd(String adSoyad) {
        String[] parcalar = adSoyad.trim().split("\\s+");
        if (parcalar.length < 2) {
            return adSoyad;
        }
        return parcalar[0] + " " + parcalar[parcalar.length - 1].charAt(0) + ".";
    }

    private String yildizlar(int puan) {
        return "★".repeat(Math.max(0, Math.min(5, puan)));
    }

    private String kisaAlinti(String metin) {
        if (metin == null) {
            return "";
        }
        String temiz = metin.trim();
        if (temiz.length() <= ALINTI_SINIRI) {
            return temiz;
        }
        return temiz.substring(0, ALINTI_SINIRI - 1).trim() + "…";
    }
}
