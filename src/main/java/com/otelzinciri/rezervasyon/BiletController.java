package com.otelzinciri.rezervasyon;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Secim;
import com.otelzinciri.otel.OdaTipi;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.Printer;
import javafx.scene.transform.Scale;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;

public class BiletController {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter GUN_AY = DateTimeFormatter.ofPattern("d MMM", TR);
    private static final DateTimeFormatter HAFTA_GUNU = DateTimeFormatter.ofPattern("EEEE", TR);

    @FXML
    private HBox biletKarti;
    @FXML
    private Label girisEtiketi;
    @FXML
    private Label girisGunEtiketi;
    @FXML
    private Label cikisEtiketi;
    @FXML
    private Label cikisGunEtiketi;
    @FXML
    private Label geceEtiketi;
    @FXML
    private Label otelEtiketi;
    @FXML
    private Label odaEtiketi;
    @FXML
    private Label misafirEtiketi;
    @FXML
    private Label fiyatEtiketi;
    @FXML
    private Label noEtiketi;
    @FXML
    private Label barkodEtiketi;

    @FXML
    public void initialize() {
        Rezervasyon r = Secim.sonRezervasyon;
        if (r == null) {
            otelEtiketi.setText("Gösterilecek bilet yok.");
            return;
        }

        girisEtiketi.setText(kisaTarih(r.getGiris()));
        girisGunEtiketi.setText(haftaGunu(r.getGiris()) + " · 14:00");
        cikisEtiketi.setText(kisaTarih(r.getCikis()));
        cikisGunEtiketi.setText(haftaGunu(r.getCikis()) + " · 12:00");
        geceEtiketi.setText(r.geceSayisi() + " gece");

        otelEtiketi.setText(r.getOda().getOtel().getAd());
        odaEtiketi.setText(r.getOda().getOdaNo() + " · " + tipYazisi(r.getOda().getTip()));
        misafirEtiketi.setText(kisaAd(r.getMusteri().getAdSoyad(), r.getKisiSayisi()));
        fiyatEtiketi.setText(Format.para(r.getToplamFiyat()));

        String no = String.format("%04d", r.getNo());
        noEtiketi.setText("R-" + no);
        barkodEtiketi.setText("*R" + no + "*");
    }

    /** 2026-12-24 → "24 ARA" */
    private String kisaTarih(LocalDate tarih) {
        return tarih.format(GUN_AY).toUpperCase(TR);
    }

    /** 2026-12-24 → "Perşembe" */
    private String haftaGunu(LocalDate tarih) {
        String gun = tarih.format(HAFTA_GUNU);
        return gun.substring(0, 1).toUpperCase(TR) + gun.substring(1);
    }

    /** "Ahmet Yılmaz", 2 kişi → "Ahmet Y. +1" */
    private String kisaAd(String adSoyad, int kisi) {
        String[] parcalar = adSoyad.trim().split(" ");
        String sonuc = parcalar[0];
        if (parcalar.length > 1) {
            sonuc += " " + parcalar[parcalar.length - 1].charAt(0) + ".";
        }
        if (kisi > 1) {
            sonuc += " +" + (kisi - 1);
        }
        return sonuc;
    }

    private String tipYazisi(OdaTipi tip) {
        return switch (tip) {
            case STANDART -> "Standart";
            case AILE -> "Aile";
            case SUIT -> "Suit";
        };
    }

    @FXML
    private void yazdir() {
        PrinterJob is = PrinterJob.createPrinterJob();
        if (is == null) {
            Bildirim.hata("Yazıcı bulunamadı. Bilgisayarınıza bir yazıcı ya da PDF yazıcısı ekleyip tekrar deneyin.");
            return;
        }

        Printer yazici = is.getPrinter();
        PageLayout yatay = yazici.createPageLayout(Paper.A4, PageOrientation.LANDSCAPE, Printer.MarginType.DEFAULT);
        is.getJobSettings().setPageLayout(yatay);

        if (!is.showPrintDialog(biletKarti.getScene().getWindow())) {
            return;
        }

        SnapshotParameters ayar = new SnapshotParameters();
        ayar.setTransform(new Scale(2, 2));
        WritableImage resim = biletKarti.snapshot(ayar, null);

        PageLayout sayfa = is.getJobSettings().getPageLayout();
        ImageView biletResmi = new ImageView(resim);
        biletResmi.setPreserveRatio(true);
        biletResmi.setFitWidth(sayfa.getPrintableWidth());
        biletResmi.setFitHeight(sayfa.getPrintableHeight());

        if (is.printPage(biletResmi)) {
            is.endJob();
            Bildirim.basari("Bilet yazdırıldı.");
        } else {
            Bildirim.hata("Bilet yazdırılamadı. Tekrar deneyin.");
        }
    }

    @FXML
    private void rezervasyonlarim() {
        EkranYoneticisi.ac(EkranYoneticisi.REZERVASYONLARIM);
    }

    @FXML
    private void kesfet() {
        EkranYoneticisi.ac(EkranYoneticisi.KESFET);
    }
}