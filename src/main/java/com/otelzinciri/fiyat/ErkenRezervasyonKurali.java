package com.otelzinciri.fiyat;

import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Giriş tarihinden en az 60 gün önce yapılan rezervasyonlarda indirim uygular. */
public class ErkenRezervasyonKurali implements FiyatKurali {

    public static final String KOD = "ERKEN_REZERVASYON";
    private static final long MIN_GUN_ONCE = 60;

    private boolean aktif;
    private double deger1;
    private double deger2;

    public ErkenRezervasyonKurali() {
        this(true, -15, 0);
    }

    public ErkenRezervasyonKurali(boolean aktif, double indirimYuzde, double deger2) {
        this.aktif = aktif;
        this.deger1 = indirimYuzde;
        this.deger2 = deger2;
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Erken rezervasyon kuralı";
    }

    @Override
    public boolean isAktif() {
        return aktif;
    }

    @Override
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public double getDeger1() {
        return deger1;
    }

    @Override
    public void setDeger1(double deger1) {
        this.deger1 = deger1;
    }

    @Override
    public double getDeger2() {
        return deger2;
    }

    @Override
    public void setDeger2(double deger2) {
        this.deger2 = deger2;
    }

    @Override
    public double uygula(double mevcutFiyat, Oda oda, LocalDate giris, LocalDate gece, List<String> uygulananKurallar) {
        if (!aktif || giris == null || deger1 == 0) {
            return mevcutFiyat;
        }

        long gunOnce = ChronoUnit.DAYS.between(LocalDate.now(), giris);
        if (gunOnce >= MIN_GUN_ONCE) {
            if (uygulananKurallar != null) {
                uygulananKurallar.add("Erken rezervasyon (" + FiyatKurali.yuzdeEtiketi(deger1) + ")");
            }
            return FiyatKurali.yuzdeUygula(mevcutFiyat, deger1);
        }

        return mevcutFiyat;
    }
}
