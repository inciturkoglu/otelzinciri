package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Servisler;
import java.util.List;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Ana ekrandaki öne çıkan yorum vitrinini yönetir ve yorumlar arasında geçiş yapar. */
public class YorumVitriniController {

    private static final int VITRIN_ADEDI = 6;
    private static final int ALINTI_SINIRI = 180;
    private static final Duration GECIS_ARALIGI = Duration.seconds(4);
    private static final Duration SOLMA_SURESI = Duration.millis(260);

    @FXML private VBox kokKutu;
    @FXML private VBox yorumKarti;
    @FXML private Label sayacEtiketi;
    @FXML private Label bosDurumEtiketi;
    @FXML private Label misafirEtiketi;
    @FXML private Label otelEtiketi;
    @FXML private Label puanEtiketi;
    @FXML private Label metinEtiketi;
    @FXML private Label tarihEtiketi;

    private List<Yorum> yorumlar = List.of();
    private int aktifIndeks = 0;
    private Timeline zamanlayici;

    @FXML
    private void initialize() {
        yorumlar = Servisler.yorum().oneCikanYorumlar(VITRIN_ADEDI);

        if (yorumlar.isEmpty()) {
            yorumKarti.setVisible(false);
            yorumKarti.setManaged(false);
            bosDurumEtiketi.setVisible(true);
            bosDurumEtiketi.setManaged(true);
            sayacEtiketi.setText("");
            return;
        }

        yorumuGoster(0);

        if (yorumlar.size() > 1) {
            zamanlayiciBaslat();
        }

        kokKutu.sceneProperty().addListener((obs, eskiSahne, yeniSahne) -> {
            if (yeniSahne == null && zamanlayici != null) {
                zamanlayici.stop();
            } else if (yeniSahne != null && zamanlayici != null && yorumlar.size() > 1) {
                zamanlayici.play();
            }
        });
    }

    private void zamanlayiciBaslat() {
        zamanlayici = new Timeline(new KeyFrame(GECIS_ARALIGI, e -> sonrakiYorumaGec()));
        zamanlayici.setCycleCount(Animation.INDEFINITE);
        zamanlayici.play();
    }

    private void sonrakiYorumaGec() {
        int sonrakiIndeks = (aktifIndeks + 1) % yorumlar.size();

        FadeTransition soldur = new FadeTransition(SOLMA_SURESI, yorumKarti);
        soldur.setFromValue(1.0);
        soldur.setToValue(0.0);
        soldur.setOnFinished(e -> {
            aktifIndeks = sonrakiIndeks;
            yorumuGoster(aktifIndeks);

            FadeTransition goster = new FadeTransition(SOLMA_SURESI, yorumKarti);
            goster.setFromValue(0.0);
            goster.setToValue(1.0);
            goster.play();
        });
        soldur.play();
    }

    private void yorumuGoster(int indeks) {
        Yorum yorum = yorumlar.get(indeks);
        misafirEtiketi.setText(yorum.getMusteri().getAdSoyad());
        otelEtiketi.setText(yorum.getOtel().getAd() + " · " + yorum.getOtel().getSehir());
        puanEtiketi.setText(yildizMetni(yorum.getPuan()) + " " + yorum.getPuan() + "/5");
        metinEtiketi.setText("“" + kisaAlinti(yorum.getMetin()) + "”");
        tarihEtiketi.setText(Format.tarih(yorum.getTarih()));
        sayacEtiketi.setText((indeks + 1) + " / " + yorumlar.size());
    }

    private String yildizMetni(int puan) {
        int sinirli = Math.max(0, Math.min(5, puan));
        return "★".repeat(sinirli) + "☆".repeat(5 - sinirli);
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
