package com.otelzinciri.rezervasyon;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.RezervasyonDefteri;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Oda;
import com.otelzinciri.otel.Otel;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// GEÇİCİ: Diğerleri hemen çalışabilsin diye sahte cevaplar veriyor. Ayşe gerçek halini yazacak.
public class RezervasyonServisi implements RezervasyonDefteri {
    private final List<Rezervasyon> rezervasyonlar = new ArrayList<>();
    private boolean yuklendiMi = false;
    @Override
    public boolean odaMusaitMi(Oda oda, LocalDate giris, LocalDate cikis) {
        yukleGerekirse();
         for (Rezervasyon r : rezervasyonlar) {
                    if (r.getOda().getOtelNo() == oda.getOtelNo() && r.getOda().getOdaNo() == oda.getOdaNo() && r.getDurum() == RezervasyonDurumu.AKTIF && 
                        giris.isBefore(r.getCikis()) && cikis.isAfter(r.getGiris())) {
                            return false;
                        }
                    }
        return true;
    }

    @Override
    public List<Oda> musaitOdalariBul(String sehir, LocalDate giris, LocalDate cikis, int kisi) {
        yukleGerekirse();
        List<Oda> musaitOdalar = new ArrayList<>();
        List<Otel> oteller = Servisler.otel().sehreGoreOteller(sehir);
        for (Otel otel : oteller) {
            for (Oda oda : otel.getOdalar()) {
                if (oda.getKapasite() >= kisi && odaMusaitMi(oda, giris, cikis)) {
                    musaitOdalar.add(oda);
                }
            }
        }
        return musaitOdalar;
    }

    @Override
    public double dolulukOrani(Otel otel, LocalDate gece) {
        yukleGerekirse();
        int toplamOda = otel.getOdalar().size();
        if (toplamOda == 0) {
            return 0.0;
        }
        int doluSayisi = 0;
        for (Rezervasyon r : rezervasyonlar) {
            if (r.getOda().getOtelNo() == otel.getNo()
                    && r.getDurum() == RezervasyonDurumu.AKTIF
                    && !gece.isBefore(r.getGiris())
                    && gece.isBefore(r.getCikis())) {
                doluSayisi++;
            }
        }
        return (double) doluSayisi / toplamOda;
    }

    @Override
    public Rezervasyon rezervasyonYap(Musteri musteri, Oda oda, LocalDate giris, LocalDate cikis, int kisi) throws OtelSistemiException {
        yukleGerekirse();
        tarihleriKontrolEt(giris, cikis);

        if (kisi <= 0 || kisi > oda.getKapasite()) {
            throw new OtelSistemiException("Kişi sayısı bu odanın kapasitesine uygun değil. En fazla "
            + oda.getKapasite() + " kişi seçebilirsiniz.");
        }   

        if (!odaMusaitMi(oda, giris, cikis)) {
            throw new OdaMusaitDegilException("Seçtiğiniz oda bu tarihlerde dolu. Başka bir oda veya tarih seçin.");
        }

        double toplamFiyat = Servisler.fiyat().toplamFiyat(oda, giris, cikis);

        int enBuyukNo = 0;
        for (Rezervasyon r : rezervasyonlar) {
            if (r.getNo() > enBuyukNo) {
                enBuyukNo = r.getNo();
            }
        }
        int yeniNo = enBuyukNo + 1;

        Rezervasyon yeni = new Rezervasyon(yeniNo, musteri, oda, giris, cikis, kisi, toplamFiyat);
        rezervasyonlar.add(yeni);
        RezervasyonDosyasi.kaydet(rezervasyonlar);
        return yeni;
    }


    @Override
    public void iptalEt(int rezervasyonNo) throws OtelSistemiException {
        yukleGerekirse();
        Rezervasyon bulunan = null;
        for (Rezervasyon r : rezervasyonlar) {
            if (r.getNo() == rezervasyonNo) {
                bulunan = r;
                break;
            }
        }

        if (bulunan == null) {
            throw new IptalEdilemezException("Rezervasyon bulunamadı. Listeyi yenileyip tekrar deneyin.");
        }

        if (bulunan.getDurum() != RezervasyonDurumu.AKTIF) {
            throw new IptalEdilemezException("Sadece aktif rezervasyonlar iptal edilebilir.");
        }

        long kalanGun = ChronoUnit.DAYS.between(LocalDate.now(), bulunan.getGiris());
        if (kalanGun < 1) {
            throw new IptalEdilemezException("Girişe 1 günden az kaldığı için bu rezervasyon iptal edilemez.");
        }

        bulunan.iptalEt();
        RezervasyonDosyasi.kaydet(rezervasyonlar);
    }

    @Override
    public List<Rezervasyon> musterininRezervasyonlari(Musteri musteri) {
        yukleGerekirse();
        List<Rezervasyon> sonuc = new ArrayList<>();
        for (Rezervasyon r : rezervasyonlar) {
            if (r.getMusteri().getKullaniciAdi().equals(musteri.getKullaniciAdi())) {
                sonuc.add(r);
            }
        }
        sonuc.sort((a, b) -> b.getGiris().compareTo(a.getGiris()));
        return sonuc;
    }

    @Override
    public List<Rezervasyon> oteldekiRezervasyonlar(Otel otel) {
        yukleGerekirse();
        List<Rezervasyon> sonuc = new ArrayList<>();
        for (Rezervasyon r : rezervasyonlar) {
            if (r.getOda().getOtelNo() == otel.getNo()) {
                sonuc.add(r);
                }
            }
            return sonuc;
        }
    private void tarihleriKontrolEt(LocalDate giris, LocalDate cikis) throws GecersizTarihException {
        if (giris == null || cikis == null) {
            throw new GecersizTarihException("Giriş ve çıkış tarihlerini seçmelisiniz. Lütfen tarihleri kontrol edin.");
        }
        if (!cikis.isAfter(giris)) {
            throw new GecersizTarihException("Giriş tarihi, çıkış tarihinden sonra veya aynı gün olamaz. Lütfen tarihleri kontrol edin.");
        }
        if (giris.isBefore(LocalDate.now())) {
            throw new GecersizTarihException("Giriş tarihi bugünden önce olamaz. Lütfen tarihleri kontrol edin.");
        }
    }

    private void yukleGerekirse() {
        if (yuklendiMi) {
            return;
        }
        yuklendiMi = true;
        rezervasyonlar.addAll(RezervasyonDosyasi.yukle());

        boolean degisti = false;
        LocalDate bugun = LocalDate.now();
        for (Rezervasyon r : rezervasyonlar) {
            if (r.getDurum() == RezervasyonDurumu.AKTIF && r.getCikis().isBefore(bugun)) {
                r.tamamla();
                degisti = true;
            }
        }
        if (degisti) {
            RezervasyonDosyasi.kaydet(rezervasyonlar);
        }
    }
}
