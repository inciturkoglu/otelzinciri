package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Otel;
import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Otel detay sayfasında seçili otelin ortalama puanını, puan dağılımını ve yorum listesini gösterir. */
public class OtelYorumlariController {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    @FXML private HBox ozetKutusu;
    @FXML private Label ortalamaEtiketi;
    @FXML private Label ortalamaYildizEtiketi;
    @FXML private Label toplamEtiketi;
    @FXML private VBox dagilimKutusu;
    @FXML private Label bosDurumEtiketi;
    @FXML private VBox yorumListesi;

    @FXML
    private void initialize() {
        Otel otel = Secim.seciliOtel;
        if (otel == null) {
            bosDurumGoster("Yorumları görüntülemek için bir otel seçin.");
            return;
        }

        List<Yorum> yorumlar = Servisler.yorum().otelYorumlari(otel);
        double ortalama = Servisler.yorum().ortalamaPuan(otel);

        if (yorumlar.isEmpty()) {
            bosDurumGoster("Bu otel için henüz yorum yapılmamış. Konaklamanız sonrası ilk yorumu siz bırakabilirsiniz.");
            return;
        }

        ozetGoster(yorumlar, ortalama);
        dagilimGoster(yorumlar);
        yorumlariListele(yorumlar);
    }

    private void bosDurumGoster(String mesaj) {
        ozetKutusu.setVisible(false);
        ozetKutusu.setManaged(false);
        yorumListesi.getChildren().clear();
        bosDurumEtiketi.setText(mesaj);
        bosDurumEtiketi.setVisible(true);
        bosDurumEtiketi.setManaged(true);
    }

    private void ozetGoster(List<Yorum> yorumlar, double ortalama) {
        ozetKutusu.setVisible(true);
        ozetKutusu.setManaged(true);
        bosDurumEtiketi.setVisible(false);
        bosDurumEtiketi.setManaged(false);

        ortalamaEtiketi.setText(String.format(TR, "%.1f", ortalama));
        ortalamaYildizEtiketi.setText(yildizMetni((int) Math.round(ortalama)));
        toplamEtiketi.setText(yorumlar.size() + " yorum");
    }

    private void dagilimGoster(List<Yorum> yorumlar) {
        dagilimKutusu.getChildren().clear();
        int[] sayilar = new int[6];
        for (Yorum yorum : yorumlar) {
            int puan = yorum.getPuan();
            if (puan >= 1 && puan <= 5) {
                sayilar[puan]++;
            }
        }

        int toplam = yorumlar.size();
        for (int puan = 5; puan >= 1; puan--) {
            int adet = sayilar[puan];
            double oran = toplam == 0 ? 0.0 : (double) adet / toplam;

            Label puanEtiketi = new Label(puan + " ★");
            puanEtiketi.getStyleClass().add("form-etiket");
            puanEtiketi.setMinWidth(32);

            ProgressBar cubuk = new ProgressBar(oran);
            cubuk.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(cubuk, Priority.ALWAYS);

            Label adetEtiketi = new Label(String.valueOf(adet));
            adetEtiketi.getStyleClass().add("soluk");
            adetEtiketi.setMinWidth(24);
            adetEtiketi.setAlignment(Pos.CENTER_RIGHT);

            HBox satir = new HBox(10, puanEtiketi, cubuk, adetEtiketi);
            satir.setAlignment(Pos.CENTER_LEFT);
            dagilimKutusu.getChildren().add(satir);
        }
    }

    private void yorumlariListele(List<Yorum> yorumlar) {
        yorumListesi.getChildren().clear();
        for (int i = 0; i < yorumlar.size(); i++) {
            yorumListesi.getChildren().add(yorumKartiOlustur(yorumlar.get(i), i));
        }
    }

    // Kartların sırayla alacağı renkler: kart zemini + baş harf dairesi (ana ekrandaki yorum bandıyla aynı dil)
    private static final String[][] RENKLER = {
        {"kart-sari", "harf-erik"}, {"kart-mavi", "harf-koyu"}, {"kart-pembe", "harf-koyu"}, {"kart-yesil", "harf-erik"}
    };

    private VBox yorumKartiOlustur(Yorum yorum, int sira) {
        String[] renk = RENKLER[sira % RENKLER.length];

        Label basHarf = new Label(basHarfler(yorum.getMusteri().getAdSoyad()));
        basHarf.getStyleClass().addAll("harf", renk[1]);

        Label misafirEtiketi = new Label(yorum.getMusteri().getAdSoyad());
        misafirEtiketi.getStyleClass().add("alt-baslik");

        Label tarihEtiketi = new Label(Format.tarih(yorum.getTarih()));
        tarihEtiketi.getStyleClass().add("soluk");

        VBox solBilgi = new VBox(2, misafirEtiketi, tarihEtiketi);

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Label puanEtiketi = new Label(yildizMetni(yorum.getPuan()) + " " + yorum.getPuan() + "/5");
        puanEtiketi.getStyleClass().addAll("rozet", "rozet-koyu");

        HBox ustSatir = new HBox(12, basHarf, solBilgi, bosluk, puanEtiketi);
        ustSatir.setAlignment(Pos.CENTER_LEFT);

        Label metinEtiketi = new Label(yorum.getMetin());
        metinEtiketi.getStyleClass().add("yorum-metni");
        metinEtiketi.setWrapText(true);

        VBox kart = new VBox(10, ustSatir, metinEtiketi);
        kart.getStyleClass().addAll("kart", renk[0]);
        return kart;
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

    private String yildizMetni(int puan) {
        int sinirli = Math.max(0, Math.min(5, puan));
        return "★".repeat(sinirli) + "☆".repeat(5 - sinirli);
    }
}
