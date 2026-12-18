package com.otelzinciri.kullanici;

import com.otelzinciri.otel.Otel;
import java.time.LocalDate;

// BAŞLANGIÇ: Sözleşmedeki getter'lar hazır. Gerisini Kadir yazacak.
public class Yorum {

    private final int no;
    private final Musteri musteri;
    private final Otel otel;
    private final int rezervasyonNo;
    private final int puan;
    private final String metin;
    private final LocalDate tarih;

    public Yorum(int no, Musteri musteri, Otel otel, int rezervasyonNo, int puan, String metin, LocalDate tarih) {
        this.no = no;
        this.musteri = musteri;
        this.otel = otel;
        this.rezervasyonNo = rezervasyonNo;
        this.puan = puan;
        this.metin = metin;
        this.tarih = tarih;
    }

    public int getNo() {
        return no;
    }

    public Musteri getMusteri() {
        return musteri;
    }

    public Otel getOtel() {
        return otel;
    }

    public int getRezervasyonNo() {
        return rezervasyonNo;
    }

    /** 1-5 arası. */
    public int getPuan() {
        return puan;
    }

    public String getMetin() {
        return metin;
    }

    public LocalDate getTarih() {
        return tarih;
    }
}
