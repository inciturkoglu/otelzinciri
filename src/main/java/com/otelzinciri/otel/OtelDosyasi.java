package com.otelzinciri.otel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.VeriKlasoru;

/** oteller.txt ve odalar.txt dosyalarını okuyup otel nesnelerini oluşturur. */
public class OtelDosyasi {

    private static final String OTEL_DOSYASI = "oteller.txt";
    private static final String ODA_DOSYASI = "odalar.txt";

    public List<Otel> yukle() throws OtelSistemiException {
        Map<Integer, Otel> oteller = new LinkedHashMap<>();
        otelleriOku(oteller);
        odalariOku(oteller);
        return new ArrayList<>(oteller.values());
    }

    // ---------- Oteller ----------

    private void otelleriOku(Map<Integer, Otel> oteller) throws OtelSistemiException {
        List<String> satirlar = satirlariOku(OTEL_DOSYASI);

        for (String satir : satirlar) {
            if (satir.isBlank()) {
                continue;
            }
            try {
                Otel otel = satirdanOtel(satir);
                oteller.put(otel.getNo(), otel);
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.err.println("Hatalı otel satırı atlandı: " + satir);
            }
        }
    }

    private Otel satirdanOtel(String satir) {
        String[] parca = satir.split(";");

        int no = Integer.parseInt(parca[0]);
        String ad = parca[1];
        String sehir = parca[2];
        int yildiz = Integer.parseInt(parca[3]);

        Otel otel = new Otel(no, ad, sehir, yildiz);
        otel.setSemt(parca[4]);
        for (String olanak : parca[5].split(",")) {
            otel.olanakEkle(olanak.trim());
        }
        otel.setGorsel(parca[6]);
        otel.setAciklama(parca[7]);
        return otel;
    }

    // ---------- Odalar ----------

    private void odalariOku(Map<Integer, Otel> oteller) throws OtelSistemiException {
        List<String> satirlar = satirlariOku(ODA_DOSYASI);

        for (String satir : satirlar) {
            if (satir.isBlank()) {
                continue;
            }
            try {
                String[] parca = satir.split(";");
                int otelNo = Integer.parseInt(parca[0]);

                Otel otel = oteller.get(otelNo);
                if (otel == null) {
                    System.err.println("Odası olan otel bulunamadı, satır atlandı: " + satir);
                    continue;
                }

                Oda oda = satirdanOda(parca, otel);
                otel.odaEkle(oda);
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                System.err.println("Hatalı oda satırı atlandı: " + satir);
            } catch (IllegalArgumentException e) {
                System.err.println(e.getMessage() + " Satır atlandı: " + satir);
            }
        }
    }

    private Oda satirdanOda(String[] parca, Otel otel) {
        int odaNo = Integer.parseInt(parca[1]);
        String tip = parca[2];
        int kapasite = Integer.parseInt(parca[3]);
        double tabanFiyat = Double.parseDouble(parca[4]);

        Oda oda;
        switch (tip) {
            case "STANDART":
                oda = new StandartOda(otel, odaNo, kapasite, tabanFiyat);
                break;
            case "AILE":
                oda = new AileOdasi(otel, odaNo, kapasite, tabanFiyat);
                break;
            case "SUIT":
                oda = new Suit(otel, odaNo, kapasite, tabanFiyat);
                break;
            default:
                throw new IllegalArgumentException("Bilinmeyen oda tipi: " + tip + ".");
        }

        if (parca.length > 5) {
            for (String ozellik : parca[5].split(",")) {
                oda.ozellikEkle(ozellik.trim());
            }
        }
        return oda;
    }

    /** Bütün otellerin odalarını odalar.txt'ye yazar: otelNo;odaNo;TIP;kapasite;fiyat;özellikler */
    public void odalariKaydet(List<Otel> oteller) throws OtelSistemiException {
        List<String> satirlar = new ArrayList<>();
        for (Otel otel : oteller) {
            for (Oda oda : otel.getOdalar()) {
                satirlar.add(otel.getNo() + ";" + oda.getOdaNo() + ";" + oda.getTip() + ";"
                        + oda.getKapasite() + ";" + fiyatYazisi(oda.getTabanFiyat()) + ";"
                        + String.join(",", oda.getOzellikler()));
            }
        }
        try {
            Files.write(VeriKlasoru.dosya(ODA_DOSYASI), satirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new OtelSistemiException("Odalar kaydedilemedi. Veri dosyasını kontrol edin.");
        }
    }

    /** 3200.0 → "3200", 3250.5 → "3250.5" (dosyadaki diğer satırlarla aynı biçim) */
    private String fiyatYazisi(double fiyat) {
        if (fiyat == Math.floor(fiyat)) {
            return String.valueOf((long) fiyat);
        }
        return String.valueOf(fiyat);
    }

    // ---------- Ortak ----------

    private List<String> satirlariOku(String dosyaAdi) throws OtelSistemiException {
        try {
            return Files.readAllLines(VeriKlasoru.dosya(dosyaAdi), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new OtelSistemiException(dosyaAdi + " okunamadı. Veri dosyasını kontrol edin.");
        }
    }
}