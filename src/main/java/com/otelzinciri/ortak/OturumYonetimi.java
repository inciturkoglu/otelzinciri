package com.otelzinciri.ortak;

import com.otelzinciri.kullanici.Kullanici;
import com.otelzinciri.kullanici.Musteri;

/** Kadir uygular (KullaniciServisi). İmzalar ortak karardır, tek başına değiştirmeyin. */
public interface OturumYonetimi {

    /** Başarılıysa kullanıcı aktif olur. */
    Kullanici girisYap(String kullaniciAdi, String sifre) throws OtelSistemiException;

    Musteri kayitOl(String kullaniciAdi, String sifre, String adSoyad, String eposta)
            throws OtelSistemiException;

    /** Giriş yapan kullanıcı; yoksa null. */
    Kullanici aktifKullanici();

    /** Rezervasyon dosyası yüklenirken kullanılır; yoksa null. */
    Musteri musteriBul(String kullaniciAdi);

    void cikisYap();
}
