package com.otelzinciri.otel;

import com.otelzinciri.ortak.Bildirim;
import com.otelzinciri.ortak.Format;
import com.otelzinciri.ortak.OtelSistemiException;
import com.otelzinciri.ortak.Servisler;
import java.util.Arrays;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/** Oda yönetimi: otel seç, odalarını tabloda gör, yeni oda ekle ya da seçili odayı sil. */
public class OdaYonetimiController {

    @FXML private ComboBox<Otel> otelKutusu;
    @FXML private Label otelBilgiEtiketi;
    @FXML private Label odaSayisiEtiketi;
    @FXML private TableView<Oda> odaTablosu;
    @FXML private TableColumn<Oda, String> noSutunu;
    @FXML private TableColumn<Oda, String> tipSutunu;
    @FXML private TableColumn<Oda, String> kapasiteSutunu;
    @FXML private TableColumn<Oda, String> fiyatSutunu;
    @FXML private TableColumn<Oda, String> ozellikSutunu;
    @FXML private TextField odaNoAlani;
    @FXML private ComboBox<OdaTipi> tipKutusu;
    @FXML private TextField kapasiteAlani;
    @FXML private TextField fiyatAlani;
    @FXML private TextField ozellikAlani;

    // Ekleme ve silme sözleşmede (OtelKatalogu) yok; bunlar otel paketinin kendi sınıfında.
    private OtelZinciri zincir;

    @FXML
    private void initialize() {
        zincir = (OtelZinciri) Servisler.otel();

        // Açılır listelerde nesnenin kendisi tutulur, ekranda adı görünür
        otelKutusu.setConverter(new StringConverter<Otel>() {
            @Override
            public String toString(Otel otel) {
                return otel == null ? "" : otel.getAd() + " · " + otel.getSehir();
            }

            @Override
            public Otel fromString(String metin) {
                return null;
            }
        });
        tipKutusu.setConverter(new StringConverter<OdaTipi>() {
            @Override
            public String toString(OdaTipi tip) {
                return tip == null ? "" : tipYazisi(tip);
            }

            @Override
            public OdaTipi fromString(String metin) {
                return null;
            }
        });
        tipKutusu.getItems().setAll(OdaTipi.values());
        tipKutusu.setValue(OdaTipi.STANDART);

        // Tablo sütunları: her satır bir Oda, her sütun onun bir bilgisi
        noSutunu.setCellValueFactory(veri -> new SimpleStringProperty(String.valueOf(veri.getValue().getOdaNo())));
        tipSutunu.setCellValueFactory(veri -> new SimpleStringProperty(tipYazisi(veri.getValue().getTip())));
        kapasiteSutunu.setCellValueFactory(veri -> new SimpleStringProperty(String.valueOf(veri.getValue().getKapasite())));
        fiyatSutunu.setCellValueFactory(veri -> new SimpleStringProperty(Format.para(veri.getValue().getTabanFiyat())));
        ozellikSutunu.setCellValueFactory(veri -> new SimpleStringProperty(String.join(", ", veri.getValue().getOzellikler())));
        odaTablosu.setPlaceholder(new Label("Bu otelde henüz oda yok."));

        List<Otel> oteller = zincir.otelleriGetir();
        otelKutusu.getItems().setAll(oteller);
        if (!oteller.isEmpty()) {
            otelKutusu.setValue(oteller.get(0));
        }
        tabloyuDoldur();
    }

    @FXML
    private void otelSecildi() {
        tabloyuDoldur();
    }

    private void tabloyuDoldur() {
        Otel otel = otelKutusu.getValue();
        if (otel == null) {
            odaTablosu.getItems().clear();
            otelBilgiEtiketi.setText("Otel seçilmedi");
            odaSayisiEtiketi.setText("");
            return;
        }
        odaTablosu.getItems().setAll(otel.getOdalar());
        otelBilgiEtiketi.setText(otel.getAd());
        odaSayisiEtiketi.setText(otel.getOdalar().size() + " oda");
    }

    @FXML
    private void odaEkle() {
        try {
            int odaNo = tamSayiOku(odaNoAlani, "Oda numarası");
            int kapasite = tamSayiOku(kapasiteAlani, "Kişi sayısı");
            double fiyat = ondalikOku(fiyatAlani, "Gecelik fiyat");
            List<String> ozellikler = Arrays.asList(ozellikAlani.getText().split(","));

            Oda oda = zincir.odaEkle(otelKutusu.getValue(), tipKutusu.getValue(), odaNo, kapasite, fiyat, ozellikler);

            tabloyuDoldur();
            odaTablosu.getSelectionModel().select(oda);
            formuTemizle();
            Bildirim.basari(oda.getOdaNo() + " numaralı oda eklendi.");
        } catch (OtelSistemiException e) {
            // GecersizOdaException da buraya düşer (OtelSistemiException'dan türüyor)
            Bildirim.hata(e.getMessage());
        }
    }

    @FXML
    private void odaSil() {
        Oda secili = odaTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            Bildirim.hata("Önce tablodan silinecek odayı seçin.");
            return;
        }
        if (!Bildirim.onayla(secili.getOdaNo() + " numaralı oda silinsin mi?")) {
            return;
        }
        try {
            zincir.odaSil(otelKutusu.getValue(), secili);
            tabloyuDoldur();
            Bildirim.basari(secili.getOdaNo() + " numaralı oda silindi.");
        } catch (OtelSistemiException e) {
            Bildirim.hata(e.getMessage());
        }
    }

    /** Alandaki yazıyı tam sayıya çevirir; olmazsa kullanıcıya anlaşılır bir hata verir. */
    private int tamSayiOku(TextField alan, String alanAdi) throws GecersizOdaException {
        try {
            return Integer.parseInt(alan.getText().trim());
        } catch (NumberFormatException e) {
            throw new GecersizOdaException(alanAdi + " bir tam sayı olmalı.");
        }
    }

    /** "3200" ya da "3200,50" gibi bir fiyatı sayıya çevirir. */
    private double ondalikOku(TextField alan, String alanAdi) throws GecersizOdaException {
        try {
            return Double.parseDouble(alan.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new GecersizOdaException(alanAdi + " bir sayı olmalı.");
        }
    }

    private void formuTemizle() {
        odaNoAlani.clear();
        kapasiteAlani.clear();
        fiyatAlani.clear();
        ozellikAlani.clear();
        tipKutusu.setValue(OdaTipi.STANDART);
    }

    private String tipYazisi(OdaTipi tip) {
        switch (tip) {
            case AILE:
                return "Aile odası";
            case SUIT:
                return "Suit";
            default:
                return "Standart";
        }
    }
}
