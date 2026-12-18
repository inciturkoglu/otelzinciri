package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.YorumDefteri;
import com.otelzinciri.otel.Otel;
import com.otelzinciri.rezervasyon.Rezervasyon;
import java.util.ArrayList;
import java.util.List;

// GEÇİCİ: Diğerleri hemen çalışabilsin diye boş cevaplar veriyor. Kadir gerçek halini yazacak.
public class YorumServisi implements YorumDefteri {

    @Override
    public List<Yorum> otelYorumlari(Otel otel) {
        return new ArrayList<>();
    }

    @Override
    public double ortalamaPuan(Otel otel) {
        return 0;
    }

    @Override
    public List<Yorum> oneCikanYorumlar(int adet) {
        return new ArrayList<>();
    }

    @Override
    public boolean yorumYapabilirMi(Rezervasyon rezervasyon) {
        return false;
    }

    @Override
    public Yorum yorumEkle(Musteri musteri, Rezervasyon rezervasyon, int puan, String metin)
            throws OtelSistemiException {
        throw new OtelSistemiException("Yorum özelliği henüz hazır değil.");
    }
}
