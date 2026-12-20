package com.otelzinciri.ortak;

import com.otelzinciri.Main;
import com.otelzinciri.otel.Oda;
import com.otelzinciri.otel.OdaTipi;
import com.otelzinciri.otel.Otel;
import java.net.URL;
import java.util.Locale;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

/**
 * Otel fotoğraflarını ekrana koymak için ortak yardımcı.
 * Fotoğraf yoksa gri bir alan ve kısa bir yazı gösterir; varsa kutuyu tamamen kaplar (taşan kısım kesilir).
 * Fotoğraflar resources/com/otelzinciri/gorseller/ klasöründe:
 * otel fotoğrafının adı Otel.getGorsel() ile aynı, oda fotoğrafları oda-<bölge>-<tip>.jpg.
 */
public class Gorsel {

    private Gorsel() {
    }

    /** gorseller/ klasöründe bu adla bir fotoğraf var mı? */
    public static boolean varMi(String dosya) {
        return dosya != null && !dosya.isBlank() && Main.class.getResource("gorseller/" + dosya) != null;
    }

    /**
     * Bir oda tipinin fotoğrafının adı: oda-<bölge>-<tip>.jpg (ör. oda-deniz-suit.jpg).
     * Bölge otelin şehrinden gelir: İstanbul → sehir, Kapadokya → magara, diğerleri (İzmir, Antalya) → deniz.
     */
    public static String odaDosyasi(Otel otel, OdaTipi tip) {
        String bolge;
        if ("İstanbul".equals(otel.getSehir())) {
            bolge = "sehir";
        } else if ("Kapadokya".equals(otel.getSehir())) {
            bolge = "magara";
        } else {
            bolge = "deniz";
        }
        return "oda-" + bolge + "-" + tip.name().toLowerCase(Locale.ROOT) + ".jpg";
    }

    /** Odanın kendi tipinin fotoğrafı; o fotoğraf henüz yoksa otelin fotoğrafı. */
    public static StackPane odaFoto(Oda oda, double genislik, double yukseklik, double koseYaricapi) {
        String dosya = odaDosyasi(oda.getOtel(), oda.getTip());
        return foto(varMi(dosya) ? dosya : oda.getOtel().getGorsel(), genislik, yukseklik, koseYaricapi);
    }

    /** Kemer şeklinde fotoğraf (üstü yarım daire, altı hafif yuvarlak), stil.css'teki .kemer ile aynı. */
    public static StackPane kemerFoto(String dosya, double genislik, double yukseklik) {
        double r = genislik / 2;
        SVGPath kemer = new SVGPath();
        kemer.setContent("M0 " + r + " A" + r + " " + r + " 0 0 1 " + genislik + " " + r
                + " L" + genislik + " " + (yukseklik - 28) + " Q" + genislik + " " + yukseklik + " " + (genislik - 28) + " " + yukseklik
                + " L28 " + yukseklik + " Q0 " + yukseklik + " 0 " + (yukseklik - 28) + " Z");
        StackPane kutu = olustur(dosya, genislik, yukseklik, kemer);
        kutu.getStyleClass().add("kemer");
        return kutu;
    }

    /** Odanın kendi tipinin fotoğrafı kemer şeklinde; o fotoğraf yoksa otelin fotoğrafı. */
    public static StackPane odaKemerFoto(Oda oda, double genislik, double yukseklik) {
        String dosya = odaDosyasi(oda.getOtel(), oda.getTip());
        return kemerFoto(varMi(dosya) ? dosya : oda.getOtel().getGorsel(), genislik, yukseklik);
    }

    public static StackPane foto(String dosya, double genislik, double yukseklik, double koseYaricapi) {
        Rectangle kose = new Rectangle(genislik, yukseklik);
        kose.setArcWidth(koseYaricapi * 2);
        kose.setArcHeight(koseYaricapi * 2);
        return olustur(dosya, genislik, yukseklik, kose);
    }

    /** Ortak kısım: gri kutu, içinde (varsa) kutuyu kaplayan ve verilen şekle kırpılan fotoğraf. */
    private static StackPane olustur(String dosya, double genislik, double yukseklik, Node kirpma) {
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

        gorunum.setClip(kirpma);

        kutu.getChildren().add(gorunum);
        return kutu;
    }
}
