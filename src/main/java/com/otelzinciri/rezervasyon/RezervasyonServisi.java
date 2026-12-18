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
    private final List<Rezervasyon> rezervasyonlar = new ArrayList<>();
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
                tarihleriKontrolEt(giris, cikis);
                return null;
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

    private void tarihleriKontrolEt(LocalDate giris, LocalDate cikis) throws GecersizTarihException {
        if (!cikis.isAfter(giris)) {
            throw new GecersizTarihException("Giriş tarihi, çıkış tarihinden sonra veya aynı gün olamaz. Lütfen tarihleri kontrol edin.");
        }
        if (giris.isBefore(LocalDate.now())) {
            throw new GecersizTarihException("Giriş tarihi bugünden önce olamaz. Lütfen tarihleri kontrol edin.");
        }
    }
}
