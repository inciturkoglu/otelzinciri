package com.otelzinciri.otel;

import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Servisler;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.text.TextAlignment;
import javafx.util.StringConverter;

/** Doluluk takvimi: seçilen otelin odaları satırlarda, 14 gün sütunlarda. Dolu hücre pembe, boş hücre yeşil. */
public class DolulukTakvimiController {

    private static final int GUN_SAYISI = 14;
    private static final String[] GUNLER = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"}; // Pazartesi = 1

    @FXML private ComboBox<Otel> otelKutusu;
    @FXML private Label araligiEtiketi;
    @FXML private GridPane takvimIzgarasi;

    private LocalDate baslangic = LocalDate.now();

    @FXML
    private void initialize() {
        otelKutusu.setConverter(new StringConverter<Otel>() {
            @Override
            public String toString(Otel otel) {
                return otel == null ? "" : otel.getAd() + " · " + otel.getSehir();
            }

            @Override
            public Otel fromString(String metin) {
                return null;
            }
        });

        List<Otel> oteller = Servisler.otel().otelleriGetir();
        otelKutusu.getItems().setAll(oteller);
        if (!oteller.isEmpty()) {
            otelKutusu.setValue(oteller.get(0));
        }
        ciz();
    }

    @FXML
    private void otelSecildi() {
        ciz();
    }

    @FXML
    private void oncekiHafta() {
        baslangic = baslangic.minusDays(7);
        ciz();
    }

    @FXML
    private void sonrakiHafta() {
        baslangic = baslangic.plusDays(7);
        ciz();
    }

    @FXML
    private void bugun() {
        baslangic = LocalDate.now();
        ciz();
    }

    /** Izgarayı baştan çizer: gün başlıkları, her oda için bir satır, en altta günlük doluluk. */
    private void ciz() {
        takvimIzgarasi.getChildren().clear();
        araligiEtiketi.setText(Format.tarih(baslangic) + " – " + Format.tarih(baslangic.plusDays(GUN_SAYISI - 1)));

        Otel otel = otelKutusu.getValue();
        if (otel == null) {
            return;
        }
        LocalDate bugun = LocalDate.now();

        // 1. satır: günler ("21" ve altında "Pzt")
        for (int g = 0; g < GUN_SAYISI; g++) {
            LocalDate gun = baslangic.plusDays(g);
            Label gunEtiketi = new Label(gun.getDayOfMonth() + "\n" + GUNLER[gun.getDayOfWeek().getValue() - 1]);
            gunEtiketi.getStyleClass().add(gun.equals(bugun) ? "erik-yazi" : "soluk");
            gunEtiketi.setMinWidth(36);
            gunEtiketi.setAlignment(Pos.CENTER);
            gunEtiketi.setTextAlignment(TextAlignment.CENTER);
            takvimIzgarasi.add(gunEtiketi, g + 1, 0);
        }

        // Her oda bir satır; her hücre o gece boş mu dolu mu
        List<Oda> odalar = new ArrayList<>(otel.getOdalar());
        odalar.sort(Comparator.comparingInt(Oda::getOdaNo));
        int satir = 1;
        for (Oda oda : odalar) {
            Label odaEtiketi = new Label(oda.getOdaNo() + " · " + kisaTip(oda.getTip()));
            odaEtiketi.setMinWidth(90);
            takvimIzgarasi.add(odaEtiketi, 0, satir);

            for (int g = 0; g < GUN_SAYISI; g++) {
                LocalDate gun = baslangic.plusDays(g);
                boolean bos = Servisler.rezervasyon().odaMusaitMi(oda, gun, gun.plusDays(1));

                Label hucre = new Label();
                hucre.getStyleClass().addAll("takvim-hucre", bos ? "takvim-bos" : "takvim-dolu");
                if (gun.equals(bugun)) {
                    hucre.getStyleClass().add("takvim-bugun");
                }
                hucre.setTooltip(new Tooltip("Oda " + oda.getOdaNo() + " · " + Format.tarih(gun) + " · " + (bos ? "boş" : "dolu")));
                takvimIzgarasi.add(hucre, g + 1, satir);
            }
            satir++;
        }

        // Son satır: o günün otel genelindeki doluluk yüzdesi
        Label dolulukBasligi = new Label("Doluluk");
        dolulukBasligi.getStyleClass().add("form-etiket");
        takvimIzgarasi.add(dolulukBasligi, 0, satir);
        for (int g = 0; g < GUN_SAYISI; g++) {
            LocalDate gun = baslangic.plusDays(g);
            Label yuzde = new Label(Format.yuzde(Servisler.rezervasyon().dolulukOrani(otel, gun)));
            yuzde.getStyleClass().add("soluk");
            yuzde.setMinWidth(36);
            yuzde.setAlignment(Pos.CENTER);
            takvimIzgarasi.add(yuzde, g + 1, satir);
        }
    }

    private String kisaTip(OdaTipi tip) {
        switch (tip) {
            case AILE:
                return "Aile";
            case SUIT:
                return "Suit";
            default:
                return "Std";
        }
    }
}
