package com.otelzinciri.fiyat;

import com.otelzinciri.ortak.FiyatMotoru;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Fiyat kurallarını {@link FiyatKuraliDosyasi} üzerinden bir kez belleğe yükler
 * ve her gece için taban fiyattan başlayarak aktif kuralları ardışık uygular.
 */
public class FiyatHesaplayici implements FiyatMotoru {

    private final FiyatKuraliDosyasi kuraliDosyasi = new FiyatKuraliDosyasi();
    private final List<FiyatKurali> kurallar = new ArrayList<>();
    private OtelSistemiException yuklemeHatasi;

    public FiyatHesaplayici() {
        baslangicYukle();
    }

    private void baslangicYukle() {
        try {
            kurallariYenile();
        } catch (OtelSistemiException e) {
            yuklemeHatasi = e;
            System.err.println("Fiyat kuralları yüklenemedi: " + e.getMessage());
        }
    }

    /** Kural dosyasını yeniden okuyarak bellekteki kural listesini günceller. */
    public void kurallariYenile() throws OtelSistemiException {
        List<FiyatKurali> yuklenen = kuraliDosyasi.tumunuOku();
        kurallar.clear();
        kurallar.addAll(yuklenen);
        yuklemeHatasi = null;
    }

    public List<FiyatKurali> getKurallar() {
        return new ArrayList<>(kurallar);
    }

    @Override
    public double toplamFiyat(Oda oda, LocalDate giris, LocalDate cikis) {
        double toplam = 0;
        for (GeceFiyati gece : fiyatDokumu(oda, giris, cikis)) {
            toplam += gece.getTutar();
        }
        return yuvarla(toplam);
    }

    @Override
    public List<GeceFiyati> fiyatDokumu(Oda oda, LocalDate giris, LocalDate cikis) {
        girdiKontrol(oda, giris, cikis);

        List<GeceFiyati> geceler = new ArrayList<>();
        for (LocalDate gece = giris; gece.isBefore(cikis); gece = gece.plusDays(1)) {
            double fiyat = oda.getTabanFiyat();
            List<String> uygulananKurallar = new ArrayList<>();
            for (FiyatKurali kural : kurallar) {
                if (kural.isAktif()) {
                    fiyat = kural.uygula(fiyat, oda, giris, gece, uygulananKurallar);
                }
            }
            geceler.add(new GeceFiyati(gece, yuvarla(fiyat), uygulananKurallar));
        }
        return geceler;
    }

    private void girdiKontrol(Oda oda, LocalDate giris, LocalDate cikis) {
        if (yuklemeHatasi != null) {
            throw new IllegalStateException(yuklemeHatasi.getMessage(), yuklemeHatasi);
        }
        if (oda == null) {
            throw new IllegalArgumentException("Oda bilgisi boş olamaz. Lütfen bir oda seçin.");
        }
        double tabanFiyat = oda.getTabanFiyat();
        if (!Double.isFinite(tabanFiyat) || tabanFiyat < 0) {
            throw new IllegalArgumentException("Oda taban fiyatı geçersiz veya negatif olamaz.");
        }
        if (giris == null || cikis == null) {
            throw new IllegalArgumentException("Giriş ve çıkış tarihleri seçilmelidir.");
        }
        if (!giris.isBefore(cikis)) {
            throw new IllegalArgumentException(
                    "Çıkış tarihi giriş tarihinden sonra olmalıdır. Tarihleri kontrol edin.");
        }
    }

    private double yuvarla(double tutar) {
        return Math.round(tutar * 100.0) / 100.0;
    }
}
