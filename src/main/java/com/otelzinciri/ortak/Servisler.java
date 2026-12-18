package com.otelzinciri.ortak;

import com.otelzinciri.fiyat.FiyatHesaplayici;
import com.otelzinciri.kullanici.KullaniciServisi;
import com.otelzinciri.kullanici.YorumServisi;
import com.otelzinciri.otel.OtelZinciri;
import com.otelzinciri.rezervasyon.BeklemeServisi;
import com.otelzinciri.rezervasyon.RezervasyonServisi;

/** Servislere tek erişim noktası. Kimse başkasının servisini new ile oluşturmaz. */
public class Servisler {

    private static OtelKatalogu otel;
    private static OturumYonetimi oturum;
    private static FiyatMotoru fiyat;
    private static RezervasyonDefteri rezervasyon;
    private static YorumDefteri yorum;
    private static BeklemeListesi bekleme;

    private Servisler() {
    }

    /** Sıra önemli: rezervasyonlar oda ve müşterilere, yorumlar ve bekleme listesi rezervasyonlara bağlı. */
    public static void kur() {
        otel = new OtelZinciri();
        oturum = new KullaniciServisi();
        fiyat = new FiyatHesaplayici();
        rezervasyon = new RezervasyonServisi();
        yorum = new YorumServisi();
        bekleme = new BeklemeServisi();
    }

    public static OtelKatalogu otel() {
        return otel;
    }

    public static OturumYonetimi oturum() {
        return oturum;
    }

    public static FiyatMotoru fiyat() {
        return fiyat;
    }

    public static RezervasyonDefteri rezervasyon() {
        return rezervasyon;
    }

    public static YorumDefteri yorum() {
        return yorum;
    }

    public static BeklemeListesi bekleme() {
        return bekleme;
    }
}
