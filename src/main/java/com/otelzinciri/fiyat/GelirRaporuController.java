package com.otelzinciri.fiyat;

import com.otelzinciri.kullanici.Musteri;
import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.OtelKatalogu;
import com.otelzinciri.ortak.RezervasyonDefteri;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.otel.Otel;
import com.otelzinciri.rezervasyon.Rezervasyon;
import com.otelzinciri.rezervasyon.RezervasyonDurumu;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Yönetici gelir raporu ekranını yönetir.
 * Oteller ve iptal edilmemiş rezervasyonlar üzerinden tarih filtreli gelir özeti,
 * çubuk grafik ve detay tabloları üretir.
 */
public class GelirRaporuController {

    private record OtelGelirSatiri(String otelAdi, String sehir, int rezervasyonSayisi, double toplamGelir) {
    }

    private record RezervasyonGelirSatiri(
            int no, String otelAdi, String musteriAdi, String tarihAraligi, String durum, double tutar) {
    }

    @FXML
    private DatePicker baslangicTarihiSecici;
    @FXML
    private DatePicker bitisTarihiSecici;

    @FXML
    private Label toplamGelirEtiketi;
    @FXML
    private Label gelirNotEtiketi;
    @FXML
    private Label rezervasyonSayisiEtiketi;
    @FXML
    private Label iptalSayisiEtiketi;
    @FXML
    private Label enYuksekOtelEtiketi;
    @FXML
    private Label ortalamaGelirEtiketi;

    @FXML
    private BarChart<String, Number> gelirGrafigi;
    @FXML
    private CategoryAxis otelEkseni;
    @FXML
    private NumberAxis gelirEkseni;

    @FXML
    private TableView<OtelGelirSatiri> otelTablosu;
    @FXML
    private TableColumn<OtelGelirSatiri, String> otelAdSutunu;
    @FXML
    private TableColumn<OtelGelirSatiri, String> otelSehirSutunu;
    @FXML
    private TableColumn<OtelGelirSatiri, String> otelAdetSutunu;
    @FXML
    private TableColumn<OtelGelirSatiri, String> otelGelirSutunu;

    @FXML
    private TableView<RezervasyonGelirSatiri> rezervasyonTablosu;
    @FXML
    private TableColumn<RezervasyonGelirSatiri, String> rezNoSutunu;
    @FXML
    private TableColumn<RezervasyonGelirSatiri, String> rezOtelSutunu;
    @FXML
    private TableColumn<RezervasyonGelirSatiri, String> rezMusteriSutunu;
    @FXML
    private TableColumn<RezervasyonGelirSatiri, String> rezTarihSutunu;
    @FXML
    private TableColumn<RezervasyonGelirSatiri, String> rezDurumSutunu;
    @FXML
    private TableColumn<RezervasyonGelirSatiri, String> rezTutarSutunu;

    @FXML
    private void initialize() {
        grafigiHazirla();
        tablolariHazirla();
        raporuYenile(null, null);
    }

    @FXML
    private void filtrele() {
        LocalDate baslangic = baslangicTarihiSecici.getValue();
        LocalDate bitis = bitisTarihiSecici.getValue();

        if (baslangic != null && bitis != null && baslangic.isAfter(bitis)) {
            Bildirim.hata("Başlangıç tarihi bitiş tarihinden sonra olamaz. Tarihleri kontrol edin.");
            return;
        }

        raporuYenile(baslangic, bitis);
    }

    @FXML
    private void tumunuGoster() {
        baslangicTarihiSecici.setValue(null);
        bitisTarihiSecici.setValue(null);
        raporuYenile(null, null);
    }

    private void grafigiHazirla() {
        gelirGrafigi.setAnimated(false);
        gelirGrafigi.setLegendVisible(false);
    }

    private void tablolariHazirla() {
        otelTablosu.setPlaceholder(new Label("Gösterilecek otel verisi bulunmuyor."));
        otelTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        otelAdSutunu.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().otelAdi()));
        otelSehirSutunu.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().sehir()));
        otelAdetSutunu.setCellValueFactory(
                v -> new SimpleStringProperty(Integer.toString(v.getValue().rezervasyonSayisi())));
        otelGelirSutunu.setCellValueFactory(
                v -> new SimpleStringProperty(Format.para(v.getValue().toplamGelir())));

        rezervasyonTablosu.setPlaceholder(new Label("Gösterilecek rezervasyon bulunmuyor."));
        rezervasyonTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        rezNoSutunu.setCellValueFactory(
                v -> new SimpleStringProperty(Integer.toString(v.getValue().no())));
        rezOtelSutunu.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().otelAdi()));
        rezMusteriSutunu.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().musteriAdi()));
        rezTarihSutunu.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().tarihAraligi()));
        rezDurumSutunu.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().durum()));
        rezTutarSutunu.setCellValueFactory(
                v -> new SimpleStringProperty(Format.para(v.getValue().tutar())));
    }

    private void raporuYenile(LocalDate baslangic, LocalDate bitis) {
        OtelKatalogu otelServisi = Servisler.otel();
        RezervasyonDefteri rezervasyonServisi = Servisler.rezervasyon();

        List<Otel> oteller = otelServisi == null || otelServisi.otelleriGetir() == null
                ? List.of()
                : otelServisi.otelleriGetir();

        List<OtelGelirSatiri> otelSatirlari = new ArrayList<>();
        List<RezervasyonGelirSatiri> rezervasyonSatirlari = new ArrayList<>();
        XYChart.Series<String, Number> grafikSerisi = new XYChart.Series<>();
        grafikSerisi.setName("Gelir");

        double genelToplamGelir = 0.0;
        int genelGecerliSayisi = 0;
        int genelIptalSayisi = 0;
        String enYuksekOtelAdi = "-";
        double enYuksekOtelGeliri = 0.0;

        for (Otel otel : oteller) {
            if (otel == null) {
                continue;
            }
            String otelAdi = otel.getAd() == null || otel.getAd().isBlank() ? "Otel #" + otel.getNo() : otel.getAd();
            String sehir = otel.getSehir() == null ? "-" : otel.getSehir();

            List<Rezervasyon> otelRezervasyonlari = rezervasyonServisi == null
                    ? List.of()
                    : rezervasyonServisi.oteldekiRezervasyonlar(otel);
            if (otelRezervasyonlari == null) {
                otelRezervasyonlari = List.of();
            }

            double otelGeliri = 0.0;
            int otelGecerliSayisi = 0;

            for (Rezervasyon rez : otelRezervasyonlari) {
                if (rez == null || !tarihAraligindaMi(rez.getGiris(), baslangic, bitis)) {
                    continue;
                }
                if (rez.getDurum() == RezervasyonDurumu.IPTAL) {
                    genelIptalSayisi++;
                    continue;
                }

                double tutar = gecerliTutar(rez.getToplamFiyat());
                otelGeliri += tutar;
                otelGecerliSayisi++;
                rezervasyonSatirlari.add(new RezervasyonGelirSatiri(
                        rez.getNo(),
                        otelAdi,
                        musteriAdiGetir(rez.getMusteri()),
                        tarihAraligiMetni(rez.getGiris(), rez.getCikis()),
                        durumMetni(rez.getDurum()),
                        tutar));
            }

            otelGeliri = yuvarla(otelGeliri);
            genelToplamGelir += otelGeliri;
            genelGecerliSayisi += otelGecerliSayisi;

            if (otelGecerliSayisi > 0 && (enYuksekOtelAdi.equals("-") || otelGeliri > enYuksekOtelGeliri)) {
                enYuksekOtelGeliri = otelGeliri;
                enYuksekOtelAdi = otelAdi;
            }

            otelSatirlari.add(new OtelGelirSatiri(otelAdi, sehir, otelGecerliSayisi, otelGeliri));
            grafikSerisi.getData().add(new XYChart.Data<>(otelAdi, otelGeliri));
        }

        genelToplamGelir = yuvarla(genelToplamGelir);
        double ortalama = genelGecerliSayisi > 0 ? yuvarla(genelToplamGelir / genelGecerliSayisi) : 0.0;

        otelTablosu.getItems().setAll(otelSatirlari);
        rezervasyonTablosu.getItems().setAll(rezervasyonSatirlari);
        gelirGrafigi.getData().clear();
        if (!grafikSerisi.getData().isEmpty()) {
            gelirGrafigi.getData().add(grafikSerisi);
        }

        ozetiGuncelle(
                genelToplamGelir,
                genelGecerliSayisi,
                genelIptalSayisi,
                enYuksekOtelAdi,
                ortalama,
                baslangic,
                bitis);
    }

    private void ozetiGuncelle(
            double toplamGelir,
            int gecerliSayisi,
            int iptalSayisi,
            String enYuksekOtelAdi,
            double ortalama,
            LocalDate baslangic,
            LocalDate bitis) {
        toplamGelirEtiketi.setText(Format.para(toplamGelir));
        rezervasyonSayisiEtiketi.setText(Integer.toString(gecerliSayisi));
        iptalSayisiEtiketi.setText("İptal (hariç): " + iptalSayisi);
        enYuksekOtelEtiketi.setText(enYuksekOtelAdi);
        ortalamaGelirEtiketi.setText("Ortalama: " + Format.para(ortalama));
        gelirNotEtiketi.setText(filtreAciklamasi(baslangic, bitis));
    }

    private boolean tarihAraligindaMi(LocalDate giris, LocalDate baslangic, LocalDate bitis) {
        if (baslangic == null && bitis == null) {
            return true;
        }
        if (giris == null) {
            return false;
        }
        if (baslangic != null && giris.isBefore(baslangic)) {
            return false;
        }
        if (bitis != null && giris.isAfter(bitis)) {
            return false;
        }
        return true;
    }

    private double gecerliTutar(double tutar) {
        if (!Double.isFinite(tutar) || tutar < 0) {
            return 0.0;
        }
        return tutar;
    }

    private double yuvarla(double tutar) {
        return Math.round(tutar * 100.0) / 100.0;
    }

    private String musteriAdiGetir(Musteri musteri) {
        if (musteri == null) {
            return "-";
        }
        String adSoyad = musteri.getAdSoyad();
        if (adSoyad != null && !adSoyad.isBlank()) {
            return adSoyad;
        }
        return musteri.getKullaniciAdi() != null ? musteri.getKullaniciAdi() : "-";
    }

    private String tarihAraligiMetni(LocalDate giris, LocalDate cikis) {
        return Format.tarih(giris) + " - " + Format.tarih(cikis);
    }

    private String durumMetni(RezervasyonDurumu durum) {
        if (durum == null) {
            return "-";
        }
        return switch (durum) {
            case AKTIF -> "Aktif";
            case IPTAL -> "İptal";
            case GIRIS_YAPILDI -> "Giriş yapıldı";
            case TAMAMLANDI -> "Tamamlandı";
        };
    }

    private String filtreAciklamasi(LocalDate baslangic, LocalDate bitis) {
        if (baslangic == null && bitis == null) {
            return "Tüm tarihler • İptal edilenler hariç";
        }
        if (baslangic != null && bitis != null) {
            return Format.tarih(baslangic) + " - " + Format.tarih(bitis) + " • İptal edilenler hariç";
        }
        if (baslangic != null) {
            return Format.tarih(baslangic) + " sonrası • İptal edilenler hariç";
        }
        return Format.tarih(bitis) + " öncesi • İptal edilenler hariç";
    }
}
