package com.otelzinciri.otel;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.otelzinciri.ortak.OtelKatalogu;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.rezervasyon.Rezervasyon;
import com.otelzinciri.rezervasyon.RezervasyonDurumu;
import java.time.LocalDate;

/** Zincirdeki bütün otelleri tutar; diğer parçalar otellere bu sınıf üzerinden ulaşır. */
public class OtelZinciri implements OtelKatalogu {

    private final List<Otel> oteller = new ArrayList<>();

    public OtelZinciri() {
        try {
            oteller.addAll(new OtelDosyasi().yukle());
        } catch (OtelSistemiException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public List<Otel> otelleriGetir() {
        return new ArrayList<>(oteller);
    }

    @Override
    public List<Otel> sehreGoreOteller(String sehir) {
        List<Otel> sonuc = new ArrayList<>();
        for (Otel otel : oteller) {
            if (otel.getSehir().equalsIgnoreCase(sehir)) {
                sonuc.add(otel);
            }
        }
        return sonuc;
    }

    @Override
    public List<String> sehirler() {
        List<String> sonuc = new ArrayList<>();
        for (Otel otel : oteller) {
            if (!sonuc.contains(otel.getSehir())) {
                sonuc.add(otel.getSehir());
            }
        }
        sonuc.sort(Collator.getInstance(Locale.forLanguageTag("tr-TR")));
        return sonuc;
    }

    @Override
    public Oda odaBul(int otelNo, int odaNo) {
        for (Otel otel : oteller) {
            if (otel.getNo() == otelNo) {
                for (Oda oda : otel.getOdalar()) {
                    if (oda.getOdaNo() == odaNo) {
                        return oda;
                    }
                }
            }
        }
        return null;
    }

    // ---------- Yönetici: oda ekleme ve silme (oda yönetimi ekranı kullanır) ----------

    /**
     * Otele yeni oda ekler ve odalar.txt'ye kaydeder.
     * Bilgiler hatalıysa GecersizOdaException fırlatır, oda eklenmez.
     */
    public Oda odaEkle(Otel otel, OdaTipi tip, int odaNo, int kapasite, double tabanFiyat, List<String> ozellikler)
            throws OtelSistemiException {
        if (otel == null) {
            throw new GecersizOdaException("Önce bir otel seçin.");
        }
        if (tip == null) {
            throw new GecersizOdaException("Oda tipini seçin.");
        }
        if (odaNo <= 0) {
            throw new GecersizOdaException("Oda numarası 0'dan büyük olmalı.");
        }
        if (kapasite <= 0) {
            throw new GecersizOdaException("Oda en az 1 kişilik olmalı.");
        }
        if (tabanFiyat < 0) {
            throw new GecersizOdaException("Gecelik fiyat negatif olamaz.");
        }
        for (Oda mevcut : otel.getOdalar()) {
            if (mevcut.getOdaNo() == odaNo) {
                throw new GecersizOdaException(otel.getAd() + " otelinde " + odaNo + " numaralı oda zaten var.");
            }
        }

        Oda oda = odaOlustur(otel, tip, odaNo, kapasite, tabanFiyat);
        for (String ozellik : ozellikler) {
            if (!ozellik.isBlank()) {
                oda.ozellikEkle(ozellik.trim());
            }
        }
        otel.odaEkle(oda);
        new OtelDosyasi().odalariKaydet(oteller);
        return oda;
    }

    /** Odayı siler ve dosyaya kaydeder. İleri tarihli (iptal edilmemiş) rezervasyonu olan oda silinmez. */
    public void odaSil(Otel otel, Oda oda) throws OtelSistemiException {
        LocalDate bugun = LocalDate.now();
        for (Rezervasyon r : Servisler.rezervasyon().oteldekiRezervasyonlar(otel)) {
            boolean ayniOda = r.getOda().getOdaNo() == oda.getOdaNo();
            boolean bitmemis = r.getCikis().isAfter(bugun);
            if (ayniOda && bitmemis && r.getDurum() != RezervasyonDurumu.IPTAL) {
                throw new GecersizOdaException(oda.getOdaNo() + " numaralı odanın bitmemiş bir rezervasyonu var, silinemez.");
            }
        }
        otel.odaSil(oda);
        new OtelDosyasi().odalariKaydet(oteller);
    }

    /** Tipine göre doğru alt sınıfı kurar (StandartOda, AileOdasi, Suit). */
    private Oda odaOlustur(Otel otel, OdaTipi tip, int odaNo, int kapasite, double tabanFiyat) {
        switch (tip) {
            case AILE:
                return new AileOdasi(otel, odaNo, kapasite, tabanFiyat);
            case SUIT:
                return new Suit(otel, odaNo, kapasite, tabanFiyat);
            default:
                return new StandartOda(otel, odaNo, kapasite, tabanFiyat);
        }
    }
}