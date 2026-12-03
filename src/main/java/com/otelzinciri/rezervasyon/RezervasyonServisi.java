package com.otelzinciri.rezervasyon;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.RezervasyonDefteri;
import com.otelzinciri.otel.Oda;
import com.otelzinciri.otel.Otel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// GEÇİCİ: Diğerleri hemen çalışabilsin diye sahte cevaplar veriyor. Ayşe gerçek halini yazacak.
public class RezervasyonServisi implements RezervasyonDefteri {

    @Override
    public boolean odaMusaitMi(Oda oda, LocalDate giris, LocalDate cikis) {
        return true;
    }

    @Override
    public List<Oda> musaitOdalariBul(String sehir, LocalDate giris, LocalDate cikis, int kisi) {
        return new ArrayList<>();
    }

    @Override
    public double dolulukOrani(Otel otel, LocalDate gece) {
        return 0.5;
    }

    @Override
    public Rezervasyon rezervasyonYap(Musteri musteri, Oda oda, LocalDate giris, LocalDate cikis, int kisi)
            throws OtelSistemiException {
        throw new OtelSistemiException("Rezervasyon özelliği henüz hazır değil.");
    }

    @Override
    public void iptalEt(int rezervasyonNo) throws OtelSistemiException {
        throw new OtelSistemiException("İptal özelliği henüz hazır değil.");
    }

    @Override
    public List<Rezervasyon> musterininRezervasyonlari(Musteri musteri) {
        return new ArrayList<>();
    }

    @Override
    public List<Rezervasyon> oteldekiRezervasyonlar(Otel otel) {
        return new ArrayList<>();
    }
}
