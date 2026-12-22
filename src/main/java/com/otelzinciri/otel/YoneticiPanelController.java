package com.otelzinciri.otel;

import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.rezervasyon.Rezervasyon;
import com.otelzinciri.rezervasyon.RezervasyonDurumu;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class YoneticiPanelController
{
    /** Kart taşmasın diye "Bugün gelenler" listesinde gösterilen en fazla misafir sayısı. */
    private static final int EN_FAZLA_GELEN = 7;

    @FXML private Label tarihEtiketi;
    @FXML private Label dolulukEtiketi;
    @FXML private ProgressBar dolulukCubugu;
    @FXML private Label girisSayisiEtiketi;
    @FXML private Label gelirEtiketi;
    @FXML private Label otelSayisiEtiketi;
    @FXML private Label odaSayisiEtiketi;
    @FXML private Label enDoluEtiketi;
    @FXML private VBox dolulukListesi;
    @FXML private VBox gelenlerListesi;

    @FXML public void initialize()
    {
        tarihEtiketi.setText("BUGÜN · " + Format.tarih(LocalDate.now()));
        kartlariDoldur();
        dolulukCubuklariniCiz();
        gelenleriListele();
    }

    /** Dört özet kartını doldurur: bu geceki doluluk, bugün giriş, bu ayın geliri, otel ve oda sayısı. */
    private void kartlariDoldur()
    {
        LocalDate bugun = LocalDate.now();
        List<Otel> oteller = Servisler.otel().otelleriGetir();

        int toplamOda = 0;
        double doluOda = 0;
        int girisSayisi = 0;
        double gelir = 0;

        for (Otel otel : oteller)
        {
            int odaSayisi = otel.getOdalar().size();
            toplamOda += odaSayisi;
            doluOda += Servisler.rezervasyon().dolulukOrani(otel, bugun) * odaSayisi;

            for (Rezervasyon r : Servisler.rezervasyon().oteldekiRezervasyonlar(otel))
            {
                if (r.getDurum() == RezervasyonDurumu.IPTAL)
                {
                    continue;
                }
                if (r.getGiris().equals(bugun))
                {
                    girisSayisi++;
                }
                if (r.getGiris().getMonth() == bugun.getMonth() && r.getGiris().getYear() == bugun.getYear())
                {
                    gelir += r.getToplamFiyat();
                }
            }
        }

        double oran = toplamOda == 0 ? 0 : doluOda / toplamOda;
        dolulukEtiketi.setText(Format.yuzde(oran));
        dolulukCubugu.setProgress(oran);
        girisSayisiEtiketi.setText(String.valueOf(girisSayisi));
        gelirEtiketi.setText(Format.para(gelir));
        otelSayisiEtiketi.setText(oteller.size() + " otel");
        odaSayisiEtiketi.setText(toplamOda + " oda");
    }

    /** "Otel otel doluluk" kartı: her otel için ad · çubuk · yüzde. %80'in üstü erik renkli. */
    private void dolulukCubuklariniCiz()
    {
        LocalDate bugun = LocalDate.now();
        dolulukListesi.getChildren().clear();

        Otel enDolu = null;
        double enYuksekOran = -1;

        for (Otel otel : Servisler.otel().otelleriGetir())
        {
            double oran = Servisler.rezervasyon().dolulukOrani(otel, bugun);

            Label adEtiketi = new Label(otel.getAd());
            adEtiketi.setMinWidth(110);

            ProgressBar cubuk = new ProgressBar(oran);
            cubuk.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(cubuk, Priority.ALWAYS);
            if (oran >= 0.8)
            {
                cubuk.getStyleClass().add("doluluk-yuksek");
            }

            Label yuzdeEtiketi = new Label(Format.yuzde(oran));
            yuzdeEtiketi.getStyleClass().add("kod-yazi");
            yuzdeEtiketi.setMinWidth(44);
            yuzdeEtiketi.setAlignment(Pos.CENTER_RIGHT);

            HBox satir = new HBox(10, adEtiketi, cubuk, yuzdeEtiketi);
            satir.setAlignment(Pos.CENTER_LEFT);
            dolulukListesi.getChildren().add(satir);

            if (oran > enYuksekOran)
            {
                enYuksekOran = oran;
                enDolu = otel;
            }
        }

        if (enDolu == null || enYuksekOran <= 0)
        {
            enDoluEtiketi.setText("");
        }
        else if (enYuksekOran >= 1)
        {
            enDoluEtiketi.setText(enDolu.getAd() + " tamamen dolu!");
        }
        else
        {
            enDoluEtiketi.setText("En dolu: " + enDolu.getAd());
        }
    }

    /** "Bugün gelenler" kartı: girişi bugün olan (iptal edilmemiş) rezervasyonlar. */
    private void gelenleriListele()
    {
        LocalDate bugun = LocalDate.now();
        gelenlerListesi.getChildren().clear();
        int gelenSayisi = 0;

        for (Otel otel : Servisler.otel().otelleriGetir())
        {
            for (Rezervasyon r : Servisler.rezervasyon().oteldekiRezervasyonlar(otel))
            {
                if (r.getDurum() == RezervasyonDurumu.IPTAL || !r.getGiris().equals(bugun))
                {
                    continue;
                }
                gelenSayisi++;
                if (gelenSayisi > EN_FAZLA_GELEN)
                {
                    continue;
                }
                Label isimEtiketi = new Label(r.getMusteri().getAdSoyad());
                isimEtiketi.getStyleClass().add("satir-baslik");

                Region bosluk = new Region();
                HBox.setHgrow(bosluk, Priority.ALWAYS);

                Label yerEtiketi = new Label(otel.getAd() + " · " + r.getOda().getOdaNo());
                yerEtiketi.getStyleClass().add("soluk");

                HBox satir = new HBox(8, isimEtiketi, bosluk, yerEtiketi);
                satir.setAlignment(Pos.CENTER_LEFT);
                gelenlerListesi.getChildren().add(satir);
            }
        }

        if (gelenSayisi > EN_FAZLA_GELEN)
        {
            Label fazlasi = new Label("+ " + (gelenSayisi - EN_FAZLA_GELEN) + " misafir daha");
            fazlasi.getStyleClass().add("soluk");
            gelenlerListesi.getChildren().add(fazlasi);
        }

        if (gelenlerListesi.getChildren().isEmpty())
        {
            Label bos = new Label("Bugün giriş yok.");
            bos.getStyleClass().add("bos-durum");
            gelenlerListesi.getChildren().add(bos);
        }
    }

    @FXML public void odaYonetiminiAc()
    {
        EkranYoneticisi.ac(EkranYoneticisi.ODA_YONETIMI);
    }
}