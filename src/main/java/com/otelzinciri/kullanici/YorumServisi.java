package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.ortak.YorumDefteri;
import com.otelzinciri.otel.Otel;
import com.otelzinciri.rezervasyon.Rezervasyon;
import com.otelzinciri.rezervasyon.RezervasyonDurumu;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Yorum ekleme, listeleme, puan hesaplama ve dosya kalıcılığını yönetir. */
public class YorumServisi implements YorumDefteri {

    private static final Comparator<Yorum> TARIH_VE_NO_AZALAN = Comparator
            .comparing(Yorum::getTarih, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(Comparator.comparingInt(Yorum::getNo).reversed());

    private static final Comparator<Yorum> PUAN_TARIH_VE_NO_AZALAN = Comparator
            .comparingInt(Yorum::getPuan).reversed()
            .thenComparing(Yorum::getTarih, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(Comparator.comparingInt(Yorum::getNo).reversed());

    private final YorumDosyasi yorumDosyasi = new YorumDosyasi();
    private final List<Yorum> yorumlar = new ArrayList<>();
    private boolean yuklendi;
    private int sonrakiNo = 1;

    private void yukle() {
        if (yuklendi) {
            return;
        }
        yuklendi = true;

        List<String[]> satirlar;
        try {
            satirlar = yorumDosyasi.oku();
        } catch (OtelSistemiException e) {
            System.err.println("Yorumlar yüklenemedi: " + e.getMessage());
            return;
        }

        List<Otel> oteller = Servisler.otel().otelleriGetir();
        int enBuyukNo = 0;

        for (String[] parcalar : satirlar) {
            try {
                int no = Integer.parseInt(parcalar[0].trim());
                String kullaniciAdi = parcalar[1].trim();
                int otelNo = Integer.parseInt(parcalar[2].trim());
                int rezervasyonNo = Integer.parseInt(parcalar[3].trim());
                int puan = Integer.parseInt(parcalar[4].trim());
                LocalDate tarih = LocalDate.parse(parcalar[5].trim());
                String metin = parcalar[6];

                Musteri musteri = Servisler.oturum().musteriBul(kullaniciAdi);
                Otel otel = otelBul(oteller, otelNo);
                if (musteri == null || otel == null) {
                    continue;
                }

                yorumlar.add(new Yorum(no, musteri, otel, rezervasyonNo, puan, metin, tarih));
                if (no > enBuyukNo) {
                    enBuyukNo = no;
                }
            } catch (NumberFormatException | DateTimeParseException e) {
                System.err.println("Hatalı yorum satırı atlandı: " + e.getMessage());
            }
        }
        sonrakiNo = enBuyukNo + 1;
    }

    private Otel otelBul(List<Otel> oteller, int otelNo) {
        if (oteller == null) {
            return null;
        }
        for (Otel otel : oteller) {
            if (otel != null && otel.getNo() == otelNo) {
                return otel;
            }
        }
        return null;
    }

    @Override
    public List<Yorum> otelYorumlari(Otel otel) {
        yukle();
        List<Yorum> sonuc = new ArrayList<>();
        if (otel == null) {
            return sonuc;
        }
        for (Yorum yorum : yorumlar) {
            if (yorum.getOtel().getNo() == otel.getNo()) {
                sonuc.add(yorum);
            }
        }
        sonuc.sort(TARIH_VE_NO_AZALAN);
        return sonuc;
    }

    @Override
    public double ortalamaPuan(Otel otel) {
        if (otel == null) {
            return 0;
        }
        yukle();
        int toplam = 0;
        int adet = 0;
        for (Yorum yorum : yorumlar) {
            if (yorum.getOtel().getNo() == otel.getNo()) {
                toplam += yorum.getPuan();
                adet++;
            }
        }
        return adet == 0 ? 0 : (double) toplam / adet;
    }

    @Override
    public List<Yorum> oneCikanYorumlar(int adet) {
        if (adet <= 0) {
            return new ArrayList<>();
        }
        yukle();
        List<Yorum> sirali = new ArrayList<>(yorumlar);
        sirali.sort(PUAN_TARIH_VE_NO_AZALAN);
        return new ArrayList<>(sirali.subList(0, Math.min(adet, sirali.size())));
    }

    @Override
    public boolean yorumYapabilirMi(Rezervasyon rezervasyon) {
        yukle();
        if (rezervasyon == null || rezervasyon.getDurum() != RezervasyonDurumu.TAMAMLANDI) {
            return false;
        }
        for (Yorum yorum : yorumlar) {
            if (yorum.getRezervasyonNo() == rezervasyon.getNo()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Yorum yorumEkle(Musteri musteri, Rezervasyon rezervasyon, int puan, String metin)
            throws OtelSistemiException {
        yukle();
        if (musteri == null || rezervasyon == null) {
            throw new YorumYapilamazException("Yorum eklemek için müşteri ve rezervasyon bilgisi gereklidir.");
        }
        if (rezervasyon.getMusteri() == null
                || !musteri.getKullaniciAdi().equals(rezervasyon.getMusteri().getKullaniciAdi())) {
            throw new YorumYapilamazException("Yalnızca kendi rezervasyonunuz için yorum yapabilirsiniz.");
        }
        if (!yorumYapabilirMi(rezervasyon)) {
            throw new YorumYapilamazException("Bu rezervasyon için yorum yapılamaz.");
        }
        if (puan < 1 || puan > 5) {
            throw new GecersizPuanException("Puan 1 ile 5 arasında olmalıdır.");
        }
        if (metin == null || metin.isBlank()) {
            throw new YorumYapilamazException("Yorum metni boş olamaz.");
        }
        if (rezervasyon.getOda() == null || rezervasyon.getOda().getOtel() == null) {
            throw new YorumYapilamazException("Rezervasyona ait otel bilgisi bulunamadı.");
        }

        String temizMetin = metin.trim().replace(";", ",").replace("\r", " ").replace("\n", " ");
        Yorum yeniYorum = new Yorum(
                sonrakiNo,
                musteri,
                rezervasyon.getOda().getOtel(),
                rezervasyon.getNo(),
                puan,
                temizMetin,
                LocalDate.now());

        yorumlar.add(yeniYorum);
        try {
            yorumDosyasi.kaydet(yorumlar);
        } catch (OtelSistemiException e) {
            yorumlar.remove(yorumlar.size() - 1);
            throw e;
        }
        sonrakiNo++;
        return yeniYorum;
    }
}
