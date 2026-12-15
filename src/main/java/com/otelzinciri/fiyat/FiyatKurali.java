package com.otelzinciri.fiyat;

import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.util.List;

/**
 * Tek bir gecelik fiyat kuralını tanımlar.
 * Kurallar aktif olduklarında mevcut gece fiyatını günceller ve uygulanan kural açıklamasını ekler.
 */
public interface FiyatKurali {

    /** Dosyada ve ayar ekranında kuralı tanımlayan benzersiz kod (ör. SEZON). */
    String getKod();

    /** Kullanıcıya ve yönetici ekranında gösterilen Türkçe kural adı. */
    String getAd();

    boolean isAktif();

    void setAktif(boolean aktif);

    /** Kuralın birincil yüzde parametresi (artış için pozitif, indirim için negatif). */
    double getDeger1();

    void setDeger1(double deger1);

    /** İkinci eşik/yön gerektiren kurallar için ikincil yüzde parametresi. */
    double getDeger2();

    void setDeger2(double deger2);

    /**
     * Kural koşulu sağlanıyorsa mevcut gece fiyatına oranı uygular.
     *
     * @param mevcutFiyat önceki kurallardan sonra oluşan gece fiyatı
     * @param oda fiyatlanan oda
     * @param giris rezervasyon giriş tarihi
     * @param gece fiyatlanan gece
     * @param uygulananKurallar kural uygulandığında açıklama eklenecek liste (null olabilir)
     * @return güncellenmiş gece fiyatı
     */
    double uygula(double mevcutFiyat, Oda oda, LocalDate giris, LocalDate gece, List<String> uygulananKurallar);

    /** Verilen fiyata yüzde artış/indirim uygular; sonucun sıfırın altına düşmesini engeller. */
    static double yuzdeUygula(double fiyat, double yuzde) {
        if (yuzde == 0) {
            return fiyat;
        }
        return Math.max(0.0, fiyat * (1.0 + yuzde / 100.0));
    }

    /** Kural dökümü için yüzde değerini okunabilir biçime çevirir (ör. +%30, -%15). */
    static String yuzdeEtiketi(double yuzde) {
        String isaret = yuzde > 0 ? "+" : "-";
        double mutlak = Math.abs(yuzde);
        if (mutlak == Math.rint(mutlak)) {
            return isaret + "%" + Math.round(mutlak);
        }
        return isaret + "%" + mutlak;
    }
}
