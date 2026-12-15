package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.OturumYonetimi;
import java.util.ArrayList;
import java.util.List;

/**
 * Kullanıcı girişi, kayıt ve oturum yönetimini {@link KullaniciDosyasi} üzerinden yürütür.
 * Kullanıcılar açılışta bir kez belleğe yüklenir; yeni kayıtlar hem dosyaya hem belleğe eklenir.
 */
public class KullaniciServisi implements OturumYonetimi {

    private final KullaniciDosyasi kullaniciDosyasi = new KullaniciDosyasi();
    private final List<Kullanici> kullanicilar = new ArrayList<>();
    private OtelSistemiException yuklemeHatasi;
    private Kullanici aktif;

    public KullaniciServisi() {
        kullanicilariYukle();
    }

    private void kullanicilariYukle() {
        try {
            kullanicilar.clear();
            kullanicilar.addAll(kullaniciDosyasi.tumunuOku());
            yuklemeHatasi = null;
        } catch (OtelSistemiException e) {
            yuklemeHatasi = e;
            System.err.println("Kullanıcı verileri yüklenemedi: " + e.getMessage());
        }
    }

    @Override
    public Kullanici girisYap(String kullaniciAdi, String sifre) throws OtelSistemiException {
        if (yuklemeHatasi != null) {
            throw yuklemeHatasi;
        }
        if (kullaniciAdi == null || kullaniciAdi.isBlank()) {
            throw new HataliGirisException("Kullanıcı adı boş olamaz. Lütfen kullanıcı adınızı girin.");
        }
        if (sifre == null || sifre.isBlank()) {
            throw new HataliGirisException("Şifre boş olamaz. Lütfen şifrenizi girin.");
        }

        Kullanici kullanici = kullaniciBul(kullaniciAdi.trim());
        if (kullanici == null) {
            throw new HataliGirisException(
                    "Bu kullanıcı adına sahip bir hesap bulunamadı. Bilgilerinizi kontrol edin.");
        }
        if (!kullanici.sifreDogruMu(sifre)) {
            throw new HataliGirisException("Şifre hatalı. Şifrenizi kontrol edip tekrar deneyin.");
        }

        aktif = kullanici;
        return aktif;
    }

    @Override
    public Musteri kayitOl(String kullaniciAdi, String sifre, String adSoyad, String eposta)
            throws OtelSistemiException {
        if (yuklemeHatasi != null) {
            throw yuklemeHatasi;
        }

        String temizKullaniciAdi = zorunluAlanKontrol(kullaniciAdi, "Kullanıcı adı");
        zorunluAlanKontrol(sifre, "Şifre");
        String temizAdSoyad = zorunluAlanKontrol(adSoyad, "Ad soyad");
        String temizEposta = zorunluAlanKontrol(eposta, "E-posta");

        if (kullaniciBul(temizKullaniciAdi) != null) {
            throw new KullaniciZatenVarException(
                    "Bu kullanıcı adı zaten kayıtlı. Lütfen farklı bir kullanıcı adı seçin.");
        }

        Musteri yeniMusteri = new Musteri(temizKullaniciAdi, sifre, temizAdSoyad, temizEposta);
        kullaniciDosyasi.ekle(yeniMusteri, sifre);
        kullanicilar.add(yeniMusteri);
        return yeniMusteri;
    }

    @Override
    public Kullanici aktifKullanici() {
        return aktif;
    }

    @Override
    public Musteri musteriBul(String kullaniciAdi) {
        if (kullaniciAdi == null || kullaniciAdi.isBlank()) {
            return null;
        }
        Kullanici bulunan = kullaniciBul(kullaniciAdi.trim());
        return bulunan instanceof Musteri musteri ? musteri : null;
    }

    @Override
    public void cikisYap() {
        aktif = null;
    }

    private Kullanici kullaniciBul(String kullaniciAdi) {
        for (Kullanici kullanici : kullanicilar) {
            if (kullanici.getKullaniciAdi().equals(kullaniciAdi)) {
                return kullanici;
            }
        }
        return null;
    }

    private String zorunluAlanKontrol(String deger, String alanAdi) throws OtelSistemiException {
        if (deger == null || deger.isBlank()) {
            throw new OtelSistemiException(alanAdi + " boş olamaz. Lütfen tüm alanları doldurun.");
        }
        if (deger.contains(";") || deger.contains("\n") || deger.contains("\r")) {
            throw new OtelSistemiException(
                    alanAdi + " alanında ';' veya satır sonu karakteri kullanılamaz.");
        }
        return deger.trim();
    }
}
