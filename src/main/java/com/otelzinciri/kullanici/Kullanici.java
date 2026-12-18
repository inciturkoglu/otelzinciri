package com.otelzinciri.kullanici;

// BAŞLANGIÇ: Sözleşmedeki getter'lar hazır. Şifre kontrolü ve gerisini Kadir yazacak.
public abstract class Kullanici {

    private final String kullaniciAdi;
    private final String sifre;
    private final String adSoyad;
    private final String eposta;

    protected Kullanici(String kullaniciAdi, String sifre, String adSoyad, String eposta) {
        this.kullaniciAdi = kullaniciAdi;
        this.sifre = sifre;
        this.adSoyad = adSoyad;
        this.eposta = eposta;
    }

    /** Giriş yapınca açılacak ekranın yolu (EkranYoneticisi sabitlerinden biri). */
    public abstract String anaEkran();

    /** Girilen şifrenin kullanıcının kayıtlı şifresiyle eşleşip eşleşmediğini kontrol eder. */
    public boolean sifreDogruMu(String girilenSifre) {
        return sifre != null && sifre.equals(girilenSifre);
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getEposta() {
        return eposta;
    }
}
