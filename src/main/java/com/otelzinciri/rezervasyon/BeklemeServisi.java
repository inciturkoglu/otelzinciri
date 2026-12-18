package com.otelzinciri.rezervasyon;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.ortak.BeklemeListesi;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// GEÇİCİ: Diğerleri hemen çalışabilsin diye boş cevaplar veriyor. Ayşe gerçek halini yazacak.
public class BeklemeServisi implements BeklemeListesi {

    @Override
    public void beklemeyeEkle(Musteri musteri, Oda oda, LocalDate giris, LocalDate cikis)
            throws OtelSistemiException {
        throw new OtelSistemiException("Bekleme listesi henüz hazır değil.");
    }

    @Override
    public List<String> bildirimler(Musteri musteri) {
        return new ArrayList<>();
    }

    @Override
    public int okunmamisSayisi(Musteri musteri) {
        return 0;
    }

    @Override
    public void okunduYap(Musteri musteri) {
    }
}
