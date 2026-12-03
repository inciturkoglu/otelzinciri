package com.otelzinciri.fiyat;

import com.otelzinciri.ortak.FiyatMotoru;
import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// GEÇİCİ: Şimdilik kural uygulamadan taban fiyat × gece sayısı veriyor.
// Kadir, FiyatKurali interface'i ve kurallarla gerçek halini yazacak.
public class FiyatHesaplayici implements FiyatMotoru {

    @Override
    public double toplamFiyat(Oda oda, LocalDate giris, LocalDate cikis) {
        double toplam = 0;
        for (GeceFiyati gece : fiyatDokumu(oda, giris, cikis)) {
            toplam += gece.getTutar();
        }
        return toplam;
    }

    @Override
    public List<GeceFiyati> fiyatDokumu(Oda oda, LocalDate giris, LocalDate cikis) {
        List<GeceFiyati> geceler = new ArrayList<>();
        for (LocalDate gece = giris; gece.isBefore(cikis); gece = gece.plusDays(1)) {
            geceler.add(new GeceFiyati(gece, oda.getTabanFiyat(), new ArrayList<>()));
        }
        return geceler;
    }
}
