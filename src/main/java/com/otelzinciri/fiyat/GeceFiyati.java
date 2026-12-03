package com.otelzinciri.fiyat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// BAŞLANGIÇ: Fiyat dökümündeki bir satır (bir gece). Kadir geliştirecek.
public class GeceFiyati {

    private final LocalDate tarih;
    private final double tutar;
    private final List<String> uygulananKurallar;

    public GeceFiyati(LocalDate tarih, double tutar, List<String> uygulananKurallar) {
        this.tarih = tarih;
        this.tutar = tutar;
        this.uygulananKurallar = new ArrayList<>(uygulananKurallar);
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public double getTutar() {
        return tutar;
    }

    public List<String> getUygulananKurallar() {
        return uygulananKurallar;
    }
}
