package com.otelzinciri.ortak;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.otel.Oda;
import com.otelzinciri.otel.Otel;
import com.otelzinciri.rezervasyon.Rezervasyon;
import java.time.LocalDate;
import java.util.List;

/** Ayşe uygular (RezervasyonServisi). İmzalar ortak karardır, tek başına değiştirmeyin. */
public interface RezervasyonDefteri {

    /** Tarih aralığında çakışan aktif rezervasyon yoksa true. */
    boolean odaMusaitMi(Oda oda, LocalDate giris, LocalDate cikis);

    /** O şehirde, kapasitesi yeten ve boş olan odalar. */
    List<Oda> musaitOdalariBul(String sehir, LocalDate giris, LocalDate cikis, int kisi);

    /** O gece dolu oda sayısı / toplam oda sayısı (0.0 - 1.0). */
    double dolulukOrani(Otel otel, LocalDate gece);

    Rezervasyon rezervasyonYap(Musteri musteri, Oda oda, LocalDate giris, LocalDate cikis, int kisi)
            throws OtelSistemiException;

    void iptalEt(int rezervasyonNo) throws OtelSistemiException;

    /** Yeniden eskiye sıralı. */
    List<Rezervasyon> musterininRezervasyonlari(Musteri musteri);

    List<Rezervasyon> oteldekiRezervasyonlar(Otel otel);
}
