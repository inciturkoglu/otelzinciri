package com.otelzinciri.ortak;

import com.otelzinciri.Main;
import java.net.URL;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

/**
 * Otel fotoğraflarını ekrana koymak için ortak yardımcı.
 * Fotoğraf yoksa gri bir alan ve kısa bir yazı gösterir; varsa kutuyu tamamen kaplar (taşan kısım kesilir).
 * Fotoğraflar resources/com/otelzinciri/gorseller/ klasöründe, adı Otel.getGorsel() ile aynı.
 */
public class Gorsel {

    private Gorsel() {
    }

    public static StackPane foto(String dosya, double genislik, double yukseklik, double koseYaricapi) {
        StackPane kutu = new StackPane();
        kutu.getStyleClass().add("foto-yer");
        kutu.setMinSize(genislik, yukseklik);
        kutu.setPrefSize(genislik, yukseklik);
        kutu.setMaxSize(genislik, yukseklik);

        URL adres = (dosya == null || dosya.isBlank()) ? null : Main.class.getResource("gorseller/" + dosya);
        if (adres == null) {
            Label yazi = new Label("Fotoğraf");
            yazi.getStyleClass().add("soluk");
            kutu.getChildren().add(yazi);
            return kutu;
        }

        Image resim = new Image(adres.toExternalForm(), true);
        ImageView gorunum = new ImageView(resim);
        gorunum.setFitWidth(genislik);
        gorunum.setFitHeight(yukseklik);
        gorunum.setSmooth(true);

        // Resim yüklenince ortasından kutu oranında bir parça alıyoruz ("kapla")
        resim.progressProperty().addListener((o, eski, yeni) -> {
            if (yeni.doubleValue() >= 1.0 && resim.getWidth() > 0) {
                double oran = Math.max(genislik / resim.getWidth(), yukseklik / resim.getHeight());
                double w = genislik / oran;
                double h = yukseklik / oran;
                gorunum.setViewport(new Rectangle2D((resim.getWidth() - w) / 2, (resim.getHeight() - h) / 2, w, h));
            }
        });

        Rectangle kose = new Rectangle(genislik, yukseklik);
        kose.setArcWidth(koseYaricapi * 2);
        kose.setArcHeight(koseYaricapi * 2);
        gorunum.setClip(kose);

        kutu.getChildren().add(gorunum);
        return kutu;
    }
}
