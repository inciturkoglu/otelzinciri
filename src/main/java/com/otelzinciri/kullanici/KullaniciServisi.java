package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.OturumYonetimi;

// GEÇİCİ: Herkes ekranlarını deneyebilsin diye şifresiz test girişi yapıyor:
// kullanıcı adı "admin" ise yönetici, başka bir şeyse müşteri olarak girer.
// Kadir, kullanicilar.txt'i okuyan gerçek halini yazacak.
public class KullaniciServisi implements OturumYonetimi {

    private Kullanici aktif;

    @Override
    public Kullanici girisYap(String kullaniciAdi, String sifre) throws OtelSistemiException {
        if (kullaniciAdi == null || kullaniciAdi.isBlank()) {
            throw new OtelSistemiException("Kullanıcı adı boş olamaz.");
        }
        if (kullaniciAdi.equals("admin")) {
            aktif = new Yonetici("admin", "", "Test Yönetici", "");
        } else {
            aktif = new Musteri(kullaniciAdi, "", "Test Müşteri", "");
        }
        return aktif;
    }

    @Override
    public Musteri kayitOl(String kullaniciAdi, String sifre, String adSoyad, String eposta)
            throws OtelSistemiException {
        throw new OtelSistemiException("Kayıt özelliği henüz hazır değil.");
    }

    @Override
    public Kullanici aktifKullanici() {
        return aktif;
    }

    @Override
    public Musteri musteriBul(String kullaniciAdi) {
        return null;
    }

    @Override
    public void cikisYap() {
        aktif = null;
    }
}
