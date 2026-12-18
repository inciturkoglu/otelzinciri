package com.otelzinciri.rezervasyon;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.otel.Oda;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// BAŞLANGIÇ: Sözleşmedeki getter'lar hazır. İkinci constructor'ı (dosyadan yükleme) ve gerisini Ayşe yazacak.
public class Rezervasyon {

    private final int no;
    private final Musteri musteri;
    private final Oda oda;
    private final LocalDate giris;
    private final LocalDate cikis;
    private final int kisiSayisi;
    private final double toplamFiyat;
    private RezervasyonDurumu durum;
    private final LocalDate olusturmaTarihi;

    public Rezervasyon(int no, Musteri musteri, Oda oda, LocalDate giris, LocalDate cikis,
            int kisiSayisi, double toplamFiyat) {
        this.no = no;
        this.musteri = musteri;
        this.oda = oda;
        this.giris = giris;
        this.cikis = cikis;
        this.kisiSayisi = kisiSayisi;
        this.toplamFiyat = toplamFiyat;
        this.durum = RezervasyonDurumu.AKTIF;
        this.olusturmaTarihi = LocalDate.now();
    
    }

    public Rezervasyon(int no, Musteri musteri, Oda oda, LocalDate giris, LocalDate cikis,
        int kisiSayisi, double toplamFiyat, RezervasyonDurumu durum, LocalDate olusturmaTarihi) {
    this.no = no;
    this.musteri = musteri;
    this.oda = oda;
    this.giris = giris;
    this.cikis = cikis;
    this.kisiSayisi = kisiSayisi;
    this.toplamFiyat = toplamFiyat;
    this.durum = durum;
    this.olusturmaTarihi = olusturmaTarihi;
    }

    public int getNo() {
        return no;
    }

    public Musteri getMusteri() {
        return musteri;
    }

    public Oda getOda() {
        return oda;
    }

    public LocalDate getGiris() {
        return giris;
    }

    public LocalDate getCikis() {
        return cikis;
    }

    public int getKisiSayisi() {
        return kisiSayisi;
    }

    public double getToplamFiyat() {
        return toplamFiyat;
    }

    public RezervasyonDurumu getDurum() {
        return durum;
    }

    public LocalDate getOlusturmaTarihi() {
    return olusturmaTarihi;
    }

    public long geceSayisi() {
        return ChronoUnit.DAYS.between(giris, cikis);
    }

    public void iptalEt() {
        this.durum = RezervasyonDurumu.IPTAL;
    }

    public void tamamla() {
        this.durum = RezervasyonDurumu.TAMAMLANDI;
    }
}
