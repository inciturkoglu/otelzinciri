package com.otelzinciri.fiyat;

import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.VeriKlasoru;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Fiyat kurallarını fiyat_kurallari.txt dosyasından UTF-8 olarak okur ve kaydeder.
 * Satır biçimi: kural;aktif;deger1;deger2
 */
public class FiyatKuraliDosyasi {

    private static final String DOSYA_ADI = "fiyat_kurallari.txt";
    private static final String AYRAC = ";";
    private static final int ALAN_SAYISI = 4;

    /** Çalışma klasöründeki fiyat_kurallari.txt dosyasından tüm kuralları yükler. */
    public List<FiyatKurali> tumunuOku() throws OtelSistemiException {
        Path dosya = VeriKlasoru.dosya(DOSYA_ADI);
        if (!Files.exists(dosya)) {
            throw new OtelSistemiException(
                    "Fiyat kuralları dosyası bulunamadı (" + DOSYA_ADI + "). Veri klasörünü kontrol edin.");
        }

        List<FiyatKurali> kurallar = new ArrayList<>();
        Set<String> gorulenKodlar = new HashSet<>();

        try (BufferedReader okuyucu = Files.newBufferedReader(dosya, StandardCharsets.UTF_8)) {
            String satir;
            int satirNo = 0;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                FiyatKurali kural = satirdanOlustur(satir, satirNo);
                if (!gorulenKodlar.add(kural.getKod())) {
                    throw new OtelSistemiException(
                            "Fiyat kuralları dosyasında tekrar eden kural kodu (satır "
                                    + satirNo + "): " + kural.getKod() + ".");
                }
                kurallar.add(kural);
            }
        } catch (IOException e) {
            throw new OtelSistemiException(
                    "Fiyat kuralları dosyası okunamadı. Dosya izinlerini ve erişimi kontrol edin.");
        }

        return kurallar;
    }

    /** Verilen kural listesini fiyat_kurallari.txt dosyasına güncel haliyle kaydeder. */
    public void tumunuKaydet(List<FiyatKurali> kurallar) throws OtelSistemiException {
        if (kurallar == null || kurallar.isEmpty()) {
            throw new OtelSistemiException("Kaydedilecek fiyat kuralı listesi boş olamaz.");
        }

        List<String> satirlar = new ArrayList<>(kurallar.size());
        Set<String> gorulenKodlar = new HashSet<>();

        for (FiyatKurali kural : kurallar) {
            if (kural == null) {
                throw new OtelSistemiException("Kaydedilecek kurallar arasında geçersiz kayıt var.");
            }
            String kod = kural.getKod();
            if (kod == null || kod.isBlank() || kod.contains(AYRAC) || kod.contains("\n") || kod.contains("\r")) {
                throw new OtelSistemiException("Geçersiz fiyat kuralı kodu: " + kod + ".");
            }
            if (!gorulenKodlar.add(kod)) {
                throw new OtelSistemiException("Tekrar eden fiyat kuralı kodu kaydedilemez: " + kod + ".");
            }
            if (!Double.isFinite(kural.getDeger1()) || !Double.isFinite(kural.getDeger2())) {
                throw new OtelSistemiException(
                        kural.getAd() + " için sayısal değerler geçerli olmalıdır.");
            }
            satirlar.add(String.join(
                    AYRAC,
                    kod,
                    Boolean.toString(kural.isAktif()),
                    sayiMetni(kural.getDeger1()),
                    sayiMetni(kural.getDeger2())));
        }

        Path dosya = VeriKlasoru.dosya(DOSYA_ADI);
        try {
            Path ustKlasor = dosya.getParent();
            if (ustKlasor != null) {
                Files.createDirectories(ustKlasor);
            }
            try (BufferedWriter yazici = Files.newBufferedWriter(
                    dosya,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                for (String satir : satirlar) {
                    yazici.write(satir);
                    yazici.newLine();
                }
            }
        } catch (IOException e) {
            throw new OtelSistemiException(
                    "Fiyat kuralları dosyaya kaydedilemedi. Dosya izinlerini kontrol edin.");
        }
    }

    private FiyatKurali satirdanOlustur(String satir, int satirNo) throws OtelSistemiException {
        String[] parcalar = satir.split(AYRAC, -1);
        if (parcalar.length != ALAN_SAYISI) {
            throw new OtelSistemiException(
                    "Fiyat kuralları dosyasında hatalı satır biçimi (satır " + satirNo
                            + "). Satırda 4 alan olmalıdır.");
        }

        String kod = parcalar[0].trim();
        boolean aktif = aktiflikCoz(parcalar[1].trim(), satirNo);
        double deger1 = sayiCoz(parcalar[2].trim(), satirNo);
        double deger2 = sayiCoz(parcalar[3].trim(), satirNo);

        return switch (kod) {
            case SezonKurali.KOD -> new SezonKurali(aktif, deger1, deger2);
            case HaftaSonuKurali.KOD -> new HaftaSonuKurali(aktif, deger1, deger2);
            case DolulukKurali.KOD -> new DolulukKurali(aktif, deger1, deger2);
            case ErkenRezervasyonKurali.KOD -> new ErkenRezervasyonKurali(aktif, deger1, deger2);
            default -> throw new OtelSistemiException(
                    "Fiyat kuralları dosyasında bilinmeyen kural kodu (satır " + satirNo + "): " + kod + ".");
        };
    }

    private boolean aktiflikCoz(String deger, int satirNo) throws OtelSistemiException {
        if ("true".equalsIgnoreCase(deger)) {
            return true;
        }
        if ("false".equalsIgnoreCase(deger)) {
            return false;
        }
        throw new OtelSistemiException(
                "Fiyat kuralları dosyasında geçersiz aktiflik değeri (satır " + satirNo + "): " + deger
                        + ". Değer true veya false olmalıdır.");
    }

    private double sayiCoz(String deger, int satirNo) throws OtelSistemiException {
        try {
            double sonuc = Double.parseDouble(deger);
            if (!Double.isFinite(sonuc)) {
                throw new OtelSistemiException(
                        "Fiyat kuralları dosyasında geçersiz sayısal değer (satır " + satirNo + "): " + deger + ".");
            }
            return sonuc;
        } catch (NumberFormatException e) {
            throw new OtelSistemiException(
                    "Fiyat kuralları dosyasında geçersiz sayısal değer (satır " + satirNo + "): " + deger + ".");
        }
    }

    private String sayiMetni(double deger) {
        if (deger == Math.rint(deger)) {
            return Long.toString(Math.round(deger));
        }
        return Double.toString(deger);
    }
}
