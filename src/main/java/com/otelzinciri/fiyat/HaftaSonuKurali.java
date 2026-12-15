package com.otelzinciri.fiyat;

import com.otelzinciri.otel.Oda;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

/** Cuma ve Cumartesi geceleri için hafta sonu fiyat artışı uygular. */
public class HaftaSonuKurali implements FiyatKurali {

    public static final String KOD = "HAFTA_SONU";

    private boolean aktif;
    private double deger1;
    private double deger2;

    public HaftaSonuKurali() {
        this(true, 20, 0);
    }

    public HaftaSonuKurali(boolean aktif, double artisYuzde, double deger2) {
        this.aktif = aktif;
        this.deger1 = artisYuzde;
        this.deger2 = deger2;
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Hafta sonu kuralı";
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
        if (!aktif || gece == null || deger1 == 0) {
            return mevcutFiyat;
        }

        DayOfWeek gun = gece.getDayOfWeek();
        if (gun == DayOfWeek.FRIDAY || gun == DayOfWeek.SATURDAY) {
            if (uygulananKurallar != null) {
                uygulananKurallar.add("Hafta sonu (" + FiyatKurali.yuzdeEtiketi(deger1) + ")");
            }
            return FiyatKurali.yuzdeUygula(mevcutFiyat, deger1);
        }

        return mevcutFiyat;
    }
}
