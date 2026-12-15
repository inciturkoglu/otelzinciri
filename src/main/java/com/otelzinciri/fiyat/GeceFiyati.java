package com.otelzinciri.fiyat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Fiyat dökümündeki tek bir geceye ait tarih, hesaplanan tutar ve uygulanan kuralları tutar. */
public class GeceFiyati {

    private final LocalDate tarih;
    private final double tutar;
    private final List<String> uygulananKurallar;

    public GeceFiyati(LocalDate tarih, double tutar, List<String> uygulananKurallar) {
        this.tarih = tarih;
        this.tutar = tutar;
        this.uygulananKurallar = uygulananKurallar == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(uygulananKurallar));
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

    /** Uygulanan kuralları tablo gösterimi için tek metin olarak döndürür. */
    public String getKurallarMetni() {
        return uygulananKurallar.isEmpty() ? "Standart tarife" : String.join(", ", uygulananKurallar);
    }
}
