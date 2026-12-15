package com.otelzinciri.fiyat;

import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.util.List;

/**
 * Otelin ilgili gecedeki doluluk oranına göre fiyat artışı (%80 üzeri)
 * veya indirimi (%30 altı) uygular.
 */
public class DolulukKurali implements FiyatKurali {

    public static final String KOD = "DOLULUK";
    private static final double YUKSEK_DOLULUK_ESIGI = 0.80;
    private static final double DUSUK_DOLULUK_ESIGI = 0.30;

    private boolean aktif;
    private double deger1;
    private double deger2;

    public DolulukKurali() {
        this(true, 25, -10);
    }

    public DolulukKurali(boolean aktif, double yuksekDolulukYuzde, double dusukDolulukYuzde) {
        this.aktif = aktif;
        this.deger1 = yuksekDolulukYuzde;
        this.deger2 = dusukDolulukYuzde;
    }

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Doluluk kuralı";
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
        if (!aktif || oda == null || oda.getOtel() == null || gece == null) {
            return mevcutFiyat;
        }

        double doluluk = Servisler.rezervasyon().dolulukOrani(oda.getOtel(), gece);
        if (doluluk > YUKSEK_DOLULUK_ESIGI) {
            if (deger1 == 0) {
                return mevcutFiyat;
            }
            if (uygulananKurallar != null) {
                uygulananKurallar.add("Yüksek doluluk (" + FiyatKurali.yuzdeEtiketi(deger1) + ")");
            }
            return FiyatKurali.yuzdeUygula(mevcutFiyat, deger1);
        }

        if (doluluk < DUSUK_DOLULUK_ESIGI) {
            if (deger2 == 0) {
                return mevcutFiyat;
            }
            if (uygulananKurallar != null) {
                uygulananKurallar.add("Düşük doluluk (" + FiyatKurali.yuzdeEtiketi(deger2) + ")");
            }
            return FiyatKurali.yuzdeUygula(mevcutFiyat, deger2);
        }

        return mevcutFiyat;
    }
}
