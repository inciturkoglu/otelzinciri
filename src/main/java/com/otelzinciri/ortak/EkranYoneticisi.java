package com.otelzinciri.ortak;

import com.otelzinciri.Main;
import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class EkranYoneticisi {

    // Ekran yolları (src/main/resources/com/otelzinciri/ altına göre)
    public static final String GIRIS = "kullanici/giris.fxml";
    public static final String KAYIT = "kullanici/kayit.fxml";
    public static final String ODA_ARAMA = "rezervasyon/oda-arama.fxml";
    public static final String REZERVASYON_ONAY = "rezervasyon/rezervasyon-onay.fxml";
    public static final String REZERVASYONLARIM = "rezervasyon/rezervasyonlarim.fxml";
    public static final String FIYAT_DOKUMU = "fiyat/fiyat-dokumu.fxml";
    public static final String YONETICI_PANEL = "otel/yonetici-panel.fxml";
    public static final String ODA_YONETIMI = "otel/oda-yonetimi.fxml";
    public static final String DOLULUK_TAKVIMI = "otel/doluluk-takvimi.fxml";
    public static final String FIYAT_KURALLARI = "fiyat/fiyat-kurallari.fxml";
    public static final String GELIR_RAPORU = "fiyat/gelir-raporu.fxml";
    public static final String KESFET = "otel/kesfet.fxml";
    public static final String OTEL_DETAY = "otel/otel-detay.fxml";
    public static final String BILET = "rezervasyon/bilet.fxml";
    public static final String YORUM_YAZ = "kullanici/yorum-yaz.fxml";

    private static final String BASLIK = "Otel Zinciri";
    private static final double GENISLIK = 1100;
    private static final double YUKSEKLIK = 720;

    private static Stage anaPencere;
    private static Scene sahne;

    // "Geri" butonları için: şu an açık ekran ve ondan önceki ekran
    private static String simdikiEkran;
    private static String oncekiEkran;

    private EkranYoneticisi() {
    }

    public static void baslat(Stage stage) {
        anaPencere = stage;
        anaPencere.setTitle(BASLIK);
        anaPencere.setMinWidth(GENISLIK);
        anaPencere.setMinHeight(YUKSEKLIK);
    }

    /** Ana penceredeki ekranı değiştirir. */
    public static void ac(String ekran) {
        Parent kok = yukle(ekran);
        if (kok == null) {
            return;
        }
        if (sahne == null) {
            sahne = new Scene(kok, GENISLIK, YUKSEKLIK);
            stilEkle(sahne);
            anaPencere.setScene(sahne);
            anaPencere.show();
        } else {
            sahne.setRoot(kok);
        }
        oncekiEkran = simdikiEkran;
        simdikiEkran = ekran;
    }

    /** Bir önceki ekrana döner. Önceki ekran yoksa ya da giriş/kayıt ekranıysa Keşfet açılır. */
    public static void geriDon() {
        if (oncekiEkran == null || oncekiEkran.equals(GIRIS) || oncekiEkran.equals(KAYIT)) {
            ac(KESFET);
        } else {
            ac(oncekiEkran);
        }
    }

    /** Ayrı küçük bir pencere açar ve kapanana kadar bekler. */
    public static void pencereAc(String ekran, String baslik) {
        Parent kok = yukle(ekran);
        if (kok == null) {
            return;
        }
        Stage pencere = new Stage();
        pencere.initOwner(anaPencere);
        pencere.initModality(Modality.APPLICATION_MODAL);
        pencere.setTitle(baslik);
        Scene kucukSahne = new Scene(kok);
        stilEkle(kucukSahne);
        pencere.setScene(kucukSahne);
        pencere.showAndWait();
    }

    /**
     * Giriş isteyen bir işlemden önce çağrılır. Kullanıcı giriş yapmamışsa dönülecek ekranı
     * Secim.girisSonrasiEkran'a yazar, giriş ekranını açar ve true döner; giriş yapılmışsa false döner.
     * Kullanım: if (EkranYoneticisi.girisGerekiyorMu(EkranYoneticisi.REZERVASYON_ONAY)) { return; }
     */
    public static boolean girisGerekiyorMu(String donulecekEkran) {
        if (Servisler.oturum().aktifKullanici() != null) {
            return false;
        }
        Secim.girisSonrasiEkran = donulecekEkran;
        ac(GIRIS);
        return true;
    }

    public static Stage anaPencere() {
        return anaPencere;
    }

    private static Parent yukle(String ekran) {
        URL adres = Main.class.getResource(ekran);
        if (adres == null) {
            Bildirim.hata("Ekran dosyası bulunamadı: " + ekran);
            return null;
        }
        try {
            return new FXMLLoader(adres).load();
        } catch (IOException e) {
            e.printStackTrace();
            Bildirim.hata("Ekran açılamadı: " + ekran + "\n" + e.getMessage());
            return null;
        }
    }

    static String stilAdresi() {
        URL adres = Main.class.getResource("stil.css");
        return adres == null ? null : adres.toExternalForm();
    }

    private static void stilEkle(Scene s) {
        String stil = stilAdresi();
        if (stil != null) {
            s.getStylesheets().add(stil);
        }
    }
}
