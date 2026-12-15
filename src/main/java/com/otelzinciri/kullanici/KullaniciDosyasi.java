package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.VeriKlasoru;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Kullanıcı kayıtlarını kullanicilar.txt dosyasından UTF-8 olarak okur ve sona ekler.
 * Satır biçimi: rol;kullaniciAdi;sifre;adSoyad;eposta
 */
public class KullaniciDosyasi {

    private static final String DOSYA_ADI = "kullanicilar.txt";
    private static final String AYRAC = ";";
    private static final String ROL_YONETICI = "YONETICI";
    private static final String ROL_MUSTERI = "MUSTERI";
    private static final int ALAN_SAYISI = 5;

    /** Çalışma klasöründeki kullanicilar.txt dosyasından tüm kullanıcıları yükler. */
    public List<Kullanici> tumunuOku() throws OtelSistemiException {
        Path dosya = VeriKlasoru.dosya(DOSYA_ADI);
        if (!Files.exists(dosya)) {
            throw new OtelSistemiException(
                    "Kullanıcı dosyası bulunamadı (" + DOSYA_ADI + "). Veri klasörünü kontrol edin.");
        }

        List<Kullanici> kullanicilar = new ArrayList<>();
        try (BufferedReader okuyucu = Files.newBufferedReader(dosya, StandardCharsets.UTF_8)) {
            String satir;
            int satirNo = 0;
            while ((satir = okuyucu.readLine()) != null) {
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }
                kullanicilar.add(satirdanOlustur(satir, satirNo));
            }
        } catch (IOException e) {
            throw new OtelSistemiException(
                    "Kullanıcı dosyası okunamadı. Dosya izinlerini ve erişimi kontrol edin.");
        }
        return kullanicilar;
    }

    /** Yeni kullanıcıyı mevcut kayıtları bozmadan dosyanın sonuna ekler. */
    public void ekle(Kullanici kullanici, String sifre) throws OtelSistemiException {
        if (kullanici == null || sifre == null) {
            throw new OtelSistemiException("Kaydedilecek kullanıcı bilgisi eksik.");
        }

        String rol;
        if (kullanici instanceof Yonetici) {
            rol = ROL_YONETICI;
        } else if (kullanici instanceof Musteri) {
            rol = ROL_MUSTERI;
        } else {
            throw new OtelSistemiException("Desteklenmeyen kullanıcı türü.");
        }
        alanGecerliMi(kullanici.getKullaniciAdi(), "Kullanıcı adı");
        alanGecerliMi(sifre, "Şifre");
        alanGecerliMi(kullanici.getAdSoyad(), "Ad soyad");
        alanGecerliMi(kullanici.getEposta(), "E-posta");

        String satir = String.join(AYRAC,
                rol,
                kullanici.getKullaniciAdi(),
                sifre,
                kullanici.getAdSoyad(),
                kullanici.getEposta());

        Path dosya = VeriKlasoru.dosya(DOSYA_ADI);
        try {
            Path ustKlasor = dosya.getParent();
            if (ustKlasor != null) {
                Files.createDirectories(ustKlasor);
            }
            boolean basinaSatirSonuGerekli = dosyaSatirSonuylaBitmiyorMu(dosya);
            try (BufferedWriter yazici = Files.newBufferedWriter(
                    dosya,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                if (basinaSatirSonuGerekli) {
                    yazici.newLine();
                }
                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            throw new OtelSistemiException(
                    "Yeni kullanıcı dosyaya kaydedilemedi. Dosya izinlerini kontrol edin.");
        }
    }

    private Kullanici satirdanOlustur(String satir, int satirNo) throws OtelSistemiException {
        String[] parcalar = satir.split(AYRAC, -1);
        if (parcalar.length != ALAN_SAYISI) {
            throw new OtelSistemiException(
                    "Kullanıcı dosyasında hatalı biçim (satır " + satirNo + "). Satırda 5 alan olmalıdır.");
        }

        String rol = parcalar[0].trim();
        String kullaniciAdi = parcalar[1].trim();
        String sifre = parcalar[2];
        String adSoyad = parcalar[3].trim();
        String eposta = parcalar[4].trim();

        if (kullaniciAdi.isEmpty() || sifre.isEmpty()) {
            throw new OtelSistemiException(
                    "Kullanıcı dosyasında eksik kullanıcı adı veya şifre var (satır " + satirNo + ").");
        }

        if (ROL_YONETICI.equals(rol)) {
            return new Yonetici(kullaniciAdi, sifre, adSoyad, eposta);
        }
        if (ROL_MUSTERI.equals(rol)) {
            return new Musteri(kullaniciAdi, sifre, adSoyad, eposta);
        }
        throw new OtelSistemiException(
                "Kullanıcı dosyasında geçersiz rol (satır " + satirNo + "): " + rol + ".");
    }

    private void alanGecerliMi(String deger, String alanAdi) throws OtelSistemiException {
        if (deger == null) {
            throw new OtelSistemiException(alanAdi + " bilgisi boş olamaz.");
        }
        if (deger.contains(AYRAC) || deger.contains("\n") || deger.contains("\r")) {
            throw new OtelSistemiException(
                    alanAdi + " alanında ';' veya satır sonu karakteri kullanılamaz.");
        }
    }

    private boolean dosyaSatirSonuylaBitmiyorMu(Path dosya) throws IOException {
        if (!Files.exists(dosya) || Files.size(dosya) == 0) {
            return false;
        }
        try (SeekableByteChannel kanal = Files.newByteChannel(dosya, StandardOpenOption.READ)) {
            kanal.position(kanal.size() - 1);
            ByteBuffer tampon = ByteBuffer.allocate(1);
            int okunan = kanal.read(tampon);
            return okunan == 1 && tampon.get(0) != '\n';
        }
    }
}
