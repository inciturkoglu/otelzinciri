package com.otelzinciri.ortak;

import com.otelzinciri.fiyat.FiyatHesaplayici;
import com.otelzinciri.kullanici.KullaniciServisi;
import com.otelzinciri.otel.OtelZinciri;
import com.otelzinciri.rezervasyon.RezervasyonServisi;

/** Dört servise tek erişim noktası. Kimse başkasının servisini new ile oluşturmaz. */
public class Servisler {

    private static OtelKatalogu otel;
    private static OturumYonetimi oturum;
    private static FiyatMotoru fiyat;
    private static RezervasyonDefteri rezervasyon;

    private Servisler() {
    }

    /** Sıra önemli: rezervasyonlar oda ve müşterilere bağlı olduğu için en son yüklenir. */
    public static void kur() {
        otel = new OtelZinciri();
        oturum = new KullaniciServisi();
        fiyat = new FiyatHesaplayici();
        rezervasyon = new RezervasyonServisi();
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
}
