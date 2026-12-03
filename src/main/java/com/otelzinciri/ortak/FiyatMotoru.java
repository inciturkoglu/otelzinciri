package com.otelzinciri.ortak;

import com.otelzinciri.fiyat.GeceFiyati;
import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.util.List;

/** Kadir uygular (FiyatHesaplayici). İmzalar ortak karardır, tek başına değiştirmeyin. */
public interface FiyatMotoru {

    /** Bütün gecelerin toplamı (çıkış gecesi sayılmaz). */
    double toplamFiyat(Oda oda, LocalDate giris, LocalDate cikis);

    /** Gece gece fiyat ve uygulanan kurallar. */
    List<GeceFiyati> fiyatDokumu(Oda oda, LocalDate giris, LocalDate cikis);
}
