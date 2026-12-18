package com.otelzinciri.fiyat;

import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

/**
 * Sezon fiyat kuralı: yaz aylarında (Haziran-Ağustos) artış,
 * kış aylarında (Aralık-Şubat) indirim uygular.
 */
public class SezonKurali implements FiyatKurali {

    public static final String KOD = "SEZON";

    private boolean aktif;
    private double deger1;
    private double deger2;

    public SezonKurali() {
        this(true, 30, -15);
    }

    public SezonKurali(boolean aktif, double yazYuzde, double kisYuzde) {
        this.aktif = aktif;
        this.deger1 = yazYuzde;
        this.deger2 = kisYuzde;
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Sezon kuralı";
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
        if (!aktif || gece == null) {
            return mevcutFiyat;
        }

        Month ay = gece.getMonth();
        if (ay == Month.JUNE || ay == Month.JULY || ay == Month.AUGUST) {
            if (deger1 == 0) {
                return mevcutFiyat;
            }
            if (uygulananKurallar != null) {
                uygulananKurallar.add("Yaz sezonu (" + FiyatKurali.yuzdeEtiketi(deger1) + ")");
            }
            return FiyatKurali.yuzdeUygula(mevcutFiyat, deger1);
        }

        if (ay == Month.DECEMBER || ay == Month.JANUARY || ay == Month.FEBRUARY) {
            if (deger2 == 0) {
                return mevcutFiyat;
            }
            if (uygulananKurallar != null) {
                uygulananKurallar.add("Kış sezonu (" + FiyatKurali.yuzdeEtiketi(deger2) + ")");
            }
            return FiyatKurali.yuzdeUygula(mevcutFiyat, deger2);
        }

        return mevcutFiyat;
    }
}
