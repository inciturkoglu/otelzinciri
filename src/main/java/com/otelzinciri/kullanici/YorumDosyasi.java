package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.VeriKlasoru;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Yorum kayıtlarını yorumlar.txt dosyasından UTF-8 olarak okur ve dosyaya yazar.
 * Satır biçimi: no;kullaniciAdi;otelNo;rezervasyonNo;puan;tarih;metin
 */
public class YorumDosyasi {

    private static final String DOSYA_ADI = "yorumlar.txt";
    private static final String AYRAC = ";";
    private static final int ALAN_SAYISI = 7;

    /** Yorum dosyasındaki boş olmayan satırları ayrıştırarak ham alan dizileri olarak döndürür. */
    public List<String[]> oku() throws OtelSistemiException {
        Path dosya = VeriKlasoru.dosya(DOSYA_ADI);
        List<String[]> satirlar = new ArrayList<>();
        if (!Files.exists(dosya)) {
            return satirlar;
        }

        try (BufferedReader okuyucu = Files.newBufferedReader(dosya, StandardCharsets.UTF_8)) {
            String satir;
            int satirNo = 0;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                String[] parcalar = satir.split(AYRAC, ALAN_SAYISI);
                if (parcalar.length != ALAN_SAYISI) {
                    throw new OtelSistemiException(
                            "Yorum dosyasında hatalı biçim (satır " + satirNo + "). Satırda 7 alan olmalıdır.");
                }
                satirlar.add(parcalar);
            }
        } catch (IOException e) {
            throw new OtelSistemiException(
                    "Yorum dosyası okunamadı. Dosya izinlerini ve erişimi kontrol edin.");
        }
        return satirlar;
    }

    /** Verilen yorum listesini UTF-8 olarak yorumlar.txt dosyasına kaydeder. */
    public void kaydet(List<Yorum> yorumlar) throws OtelSistemiException {
        if (yorumlar == null) {
            throw new OtelSistemiException("Kaydedilecek yorum listesi boş olamaz.");
        }

        Path dosya = VeriKlasoru.dosya(DOSYA_ADI);
        try {
            Path ustKlasor = dosya.getParent();
            if (ustKlasor != null) {
                Files.createDirectories(ustKlasor);
            }
            try (BufferedWriter yazici = Files.newBufferedWriter(dosya, StandardCharsets.UTF_8)) {
                for (Yorum yorum : yorumlar) {
                    if (yorum == null || yorum.getMusteri() == null || yorum.getOtel() == null || yorum.getTarih() == null) {
                        throw new OtelSistemiException("Kaydedilecek yorum bilgisi eksik.");
                    }
                    String metin = yorum.getMetin() == null ? "" : yorum.getMetin().replace("\r", " ").replace("\n", " ");
                    String satir = String.join(AYRAC,
                            String.valueOf(yorum.getNo()),
                            yorum.getMusteri().getKullaniciAdi(),
                            String.valueOf(yorum.getOtel().getNo()),
                            String.valueOf(yorum.getRezervasyonNo()),
                            String.valueOf(yorum.getPuan()),
                            yorum.getTarih().toString(),
                            metin);
                    yazici.write(satir);
                    yazici.newLine();
                }
            }
        } catch (IOException e) {
            throw new OtelSistemiException(
                    "Yorumlar dosyaya kaydedilemedi. Dosya izinlerini kontrol edin.");
        }
    }
}
