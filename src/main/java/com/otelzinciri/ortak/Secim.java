package com.otelzinciri.ortak;

import com.otelzinciri.otel.Oda;
import com.otelzinciri.rezervasyon.Rezervasyon;
import java.time.LocalDate;

/** Ekranlar arasında seçili bilgiyi taşır. Ekranı açmadan önce doldurun. */
public class Secim {

    public static Oda seciliOda;
    public static LocalDate giris;
    public static LocalDate cikis;
    public static int kisiSayisi;
    public static Rezervasyon sonRezervasyon;

    private Secim() {
    }

    public static void temizle() {
        seciliOda = null;
        giris = null;
        cikis = null;
        kisiSayisi = 0;
        sonRezervasyon = null;
    }
}
