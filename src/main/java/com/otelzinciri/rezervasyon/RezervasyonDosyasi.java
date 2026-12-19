package com.otelzinciri.rezervasyon;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.ortak.VeriKlasoru;
import com.otelzinciri.otel.Oda;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RezervasyonDosyasi {

    private static final String DOSYA_ADI = "rezervasyonlar.txt";

    public static List<Rezervasyon> yukle() {
        List<Rezervasyon> liste = new ArrayList<>();
        Path yol = VeriKlasoru.dosya(DOSYA_ADI);
        if (!Files.exists(yol)) {
            return liste;
        }

        try {
            List<String> satirlar = Files.readAllLines(yol, StandardCharsets.UTF_8);
            for (String satir : satirlar) {
                String temiz = satir.trim();
                if (temiz.isEmpty() || temiz.startsWith("#")) {
                    continue;
                }
                try {
                    String[] p = temiz.split(";");
                    if (p.length < 10) {
                        System.err.println("Eksik alanlı satır atlandı: " + temiz);
                        continue;
                    }

                    int no = Integer.parseInt(p[0]);
                    Musteri musteri = Servisler.oturum().musteriBul(p[1]);
                    int otelNo = Integer.parseInt(p[2]);
                    int odaNo = Integer.parseInt(p[3]);
                    Oda oda = Servisler.otel().odaBul(otelNo, odaNo);
                    if (musteri == null || oda == null) {
                        System.err.println("Müşteri ya da oda bulunamadı, satır atlandı: " + temiz);
                        continue;
                    }

                    LocalDate giris = LocalDate.parse(p[4]);
                    LocalDate cikis = LocalDate.parse(p[5]);
                    int kisi = Integer.parseInt(p[6]);
                    double toplamFiyat = Double.parseDouble(p[7]);
                    RezervasyonDurumu durum = RezervasyonDurumu.valueOf(p[8]);
                    LocalDate olusturma = LocalDate.parse(p[9]);

                    Rezervasyon r = new Rezervasyon(no, musteri, oda, giris, cikis, kisi, toplamFiyat, durum,
                            olusturma);
                    liste.add(r);
                } catch (RuntimeException e) {
                    System.err.println("Bozuk satır atlandı: " + temiz + " (" + e.getMessage() + ")");
                }
            }
        } catch (IOException e) {
            System.err.println("Rezervasyonlar okunamadı: " + e.getMessage());
        }
        return liste;
    }

    public static void kaydet(List<Rezervasyon> rezervasyonlar) {
        Path yol = VeriKlasoru.dosya(DOSYA_ADI);
        List<String> satirlar = new ArrayList<>();
        for (Rezervasyon r : rezervasyonlar) {
            String satir = r.getNo() + ";"
                    + r.getMusteri().getKullaniciAdi() + ";"
                    + r.getOda().getOtelNo() + ";"
                    + r.getOda().getOdaNo() + ";"
                    + r.getGiris() + ";"
                    + r.getCikis() + ";"
                    + r.getKisiSayisi() + ";"
                    + r.getToplamFiyat() + ";"
                    + r.getDurum().name() + ";"
                    + r.getOlusturmaTarihi();
            satirlar.add(satir);
        }

        try {
            Files.write(yol, satirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Rezervasyonlar kaydedilemedi: " + e.getMessage());
        }
    }
}
