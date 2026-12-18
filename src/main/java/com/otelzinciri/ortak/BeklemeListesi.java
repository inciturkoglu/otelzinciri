package com.otelzinciri.ortak;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.util.List;

/** Ayşe uygular (BeklemeServisi). İmzalar ortak karardır, tek başına değiştirmeyin. */
public interface BeklemeListesi {

    /** Dolu oda için "boşalınca haber ver" kaydı açar. */
    void beklemeyeEkle(Musteri musteri, Oda oda, LocalDate giris, LocalDate cikis)
            throws OtelSistemiException;

    /** Müşterinin okunmamış bildirimleri (ör. "Liman Otel 101 numaralı oda boşaldı"). */
    List<String> bildirimler(Musteri musteri);

    /** Üst bardaki bildirim sayısı için. */
    int okunmamisSayisi(Musteri musteri);

    void okunduYap(Musteri musteri);
}
