package com.otelzinciri.otel;

import com.otelzinciri.ortak.EkranYoneticisi;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.Servisler;
import com.otelzinciri.rezervasyon.Rezervasyon;
import com.otelzinciri.rezervasyon.RezervasyonDurumu;
import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;

public class YoneticiPanelController
{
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

    @FXML public void odaYonetiminiAc()
    {
        EkranYoneticisi.ac(EkranYoneticisi.ODA_YONETIMI);
    }
}