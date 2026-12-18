package com.otelzinciri.fiyat;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Servisler;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Yöneticinin dinamik fiyat kurallarını görüntüleyip güncelleyebildiği ekranı yönetir. */
public class FiyatKurallariController {

    private final FiyatKuraliDosyasi kuraliDosyasi = new FiyatKuraliDosyasi();
    private final Map<String, FiyatKurali> kuralHaritasi = new LinkedHashMap<>();

    @FXML
    private Label sezonAdEtiketi;
    @FXML
    private TextField sezonYazAlani;
    @FXML
    private TextField sezonKisAlani;
    @FXML
    private CheckBox sezonAktifKutusu;

    @FXML
    private Label haftaSonuAdEtiketi;
    @FXML
    private TextField haftaSonuAlani;
    @FXML
    private CheckBox haftaSonuAktifKutusu;

    @FXML
    private Label dolulukAdEtiketi;
    @FXML
    private TextField dolulukYuksekAlani;
    @FXML
    private TextField dolulukDusukAlani;
    @FXML
    private CheckBox dolulukAktifKutusu;

    @FXML
    private Label erkenRezervasyonAdEtiketi;
    @FXML
    private TextField erkenRezervasyonAlani;
    @FXML
    private CheckBox erkenRezervasyonAktifKutusu;

    @FXML
    private Button kaydetButonu;

    @FXML
    private void initialize() {
        if (!(Servisler.fiyat() instanceof FiyatHesaplayici hesaplayici)) {
            kaydetButonu.setDisable(true);
            Bildirim.hata("Fiyat motoru beklenen yapıda değil. Kurallar yüklenemedi.");
            return;
        }

        List<FiyatKurali> kurallar = hesaplayici.getKurallar();
        kuralHaritasi.clear();
        for (FiyatKurali kural : kurallar) {
            kuralHaritasi.put(kural.getKod(), kural);
        }

        if (!formuDoldur()) {
            kaydetButonu.setDisable(true);
            Bildirim.hata("Tüm fiyat kuralları yüklenemedi. fiyat_kurallari.txt dosyasını kontrol edin.");
        }
    }

    @FXML
    private void kaydet() {
        if (!(Servisler.fiyat() instanceof FiyatHesaplayici hesaplayici)) {
            Bildirim.hata("Fiyat motoruna erişilemedi. Değişiklikler kaydedilemedi.");
            return;
        }

        try {
            double sezonYaz = yuzdeCoz(sezonYazAlani.getText(), "Sezon (Yaz)");
            double sezonKis = yuzdeCoz(sezonKisAlani.getText(), "Sezon (Kış)");
            double haftaSonu = yuzdeCoz(haftaSonuAlani.getText(), "Hafta sonu");
            double dolulukYuksek = yuzdeCoz(dolulukYuksekAlani.getText(), "Yüksek doluluk");
            double dolulukDusuk = yuzdeCoz(dolulukDusukAlani.getText(), "Düşük doluluk");
            double erkenRezervasyon = yuzdeCoz(erkenRezervasyonAlani.getText(), "Erken rezervasyon");

            FiyatKurali sezon = kuralGetir(SezonKurali.KOD);
            FiyatKurali haftaSonuKurali = kuralGetir(HaftaSonuKurali.KOD);
            FiyatKurali doluluk = kuralGetir(DolulukKurali.KOD);
            FiyatKurali erken = kuralGetir(ErkenRezervasyonKurali.KOD);

            sezon.setAktif(sezonAktifKutusu.isSelected());
            sezon.setDeger1(sezonYaz);
            sezon.setDeger2(sezonKis);

            haftaSonuKurali.setAktif(haftaSonuAktifKutusu.isSelected());
            haftaSonuKurali.setDeger1(haftaSonu);

            doluluk.setAktif(dolulukAktifKutusu.isSelected());
            doluluk.setDeger1(dolulukYuksek);
            doluluk.setDeger2(dolulukDusuk);

            erken.setAktif(erkenRezervasyonAktifKutusu.isSelected());
            erken.setDeger1(erkenRezervasyon);

            kuraliDosyasi.tumunuKaydet(List.copyOf(kuralHaritasi.values()));
            hesaplayici.kurallariYenile();

            Bildirim.basari("Fiyat kuralları kaydedildi ve hesaplama motoru güncellendi.");
        } catch (OtelSistemiException e) {
            Bildirim.hata(e.getMessage());
        }
    }

    private boolean formuDoldur() {
        FiyatKurali sezon = kuralHaritasi.get(SezonKurali.KOD);
        FiyatKurali haftaSonu = kuralHaritasi.get(HaftaSonuKurali.KOD);
        FiyatKurali doluluk = kuralHaritasi.get(DolulukKurali.KOD);
        FiyatKurali erken = kuralHaritasi.get(ErkenRezervasyonKurali.KOD);

        if (sezon == null || haftaSonu == null || doluluk == null || erken == null) {
            return false;
        }

        sezonAdEtiketi.setText(sezon.getAd());
        sezonYazAlani.setText(sayiMetni(sezon.getDeger1()));
        sezonKisAlani.setText(sayiMetni(sezon.getDeger2()));
        sezonAktifKutusu.setSelected(sezon.isAktif());

        haftaSonuAdEtiketi.setText(haftaSonu.getAd());
        haftaSonuAlani.setText(sayiMetni(haftaSonu.getDeger1()));
        haftaSonuAktifKutusu.setSelected(haftaSonu.isAktif());

        dolulukAdEtiketi.setText(doluluk.getAd());
        dolulukYuksekAlani.setText(sayiMetni(doluluk.getDeger1()));
        dolulukDusukAlani.setText(sayiMetni(doluluk.getDeger2()));
        dolulukAktifKutusu.setSelected(doluluk.isAktif());

        erkenRezervasyonAdEtiketi.setText(erken.getAd());
        erkenRezervasyonAlani.setText(sayiMetni(erken.getDeger1()));
        erkenRezervasyonAktifKutusu.setSelected(erken.isAktif());

        return true;
    }

    private FiyatKurali kuralGetir(String kod) throws OtelSistemiException {
        FiyatKurali kural = kuralHaritasi.get(kod);
        if (kural == null) {
            throw new OtelSistemiException("Beklenen fiyat kuralı bulunamadı: " + kod + ".");
        }
        return kural;
    }

    private double yuzdeCoz(String metin, String alanAdi) throws OtelSistemiException {
        if (metin == null || metin.isBlank()) {
            throw new OtelSistemiException(alanAdi + " değeri boş olamaz. Lütfen bir sayı girin.");
        }
        try {
            double deger = Double.parseDouble(metin.trim().replace(',', '.'));
            if (!Double.isFinite(deger)) {
                throw new OtelSistemiException(alanAdi + " için geçerli bir sayı girin.");
            }
            if (deger < -100) {
                throw new OtelSistemiException(
                        alanAdi + " değeri -100'den küçük olamaz. Yüzde değerini kontrol edin.");
            }
            return deger;
        } catch (NumberFormatException e) {
            throw new OtelSistemiException(
                    alanAdi + " için geçerli bir sayı girin (ör. 20 veya -15).");
        }
    }

    private String sayiMetni(double deger) {
        if (deger == Math.rint(deger)) {
            return Long.toString(Math.round(deger));
        }
        return Double.toString(deger);
    }
}
