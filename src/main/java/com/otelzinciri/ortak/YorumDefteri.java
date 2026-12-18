package com.otelzinciri.ortak;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.kullanici.Yorum;
import com.otelzinciri.otel.Otel;
import com.otelzinciri.rezervasyon.Rezervasyon;
import java.util.List;

/** Kadir uygular (YorumServisi). İmzalar ortak karardır, tek başına değiştirmeyin. */
public interface YorumDefteri {

    /** Otelin yorumları, yeniden eskiye. */
    List<Yorum> otelYorumlari(Otel otel);

    /** 1-5 arası ortalama puan; hiç yorum yoksa 0. */
    double ortalamaPuan(Otel otel);

    /** Ana ekrandaki vitrin için öne çıkan yorumlar (yüksek puanlı ve yeni olanlar). */
    List<Yorum> oneCikanYorumlar(int adet);

    /** Sadece konaklaması bitmiş ve daha önce yorumlanmamış rezervasyon için true. */
    boolean yorumYapabilirMi(Rezervasyon rezervasyon);

    Yorum yorumEkle(Musteri musteri, Rezervasyon rezervasyon, int puan, String metin)
            throws OtelSistemiException;
}
