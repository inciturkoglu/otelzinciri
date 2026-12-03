package com.otelzinciri.otel;

import java.util.ArrayList;
import java.util.List;

// BAŞLANGIÇ: Sözleşmedeki getter'lar hazır. Gerisini İnci yazacak.
public class Otel {

    private final int no;
    private final String ad;
    private final String sehir;
    private final int yildiz;
    private final List<Oda> odalar = new ArrayList<>();

    public Otel(int no, String ad, String sehir, int yildiz) {
        this.no = no;
        this.ad = ad;
        this.sehir = sehir;
        this.yildiz = yildiz;
    }

    public int getNo() {
        return no;
    }

    public String getAd() {
        return ad;
    }

    public String getSehir() {
        return sehir;
    }

    public int getYildiz() {
        return yildiz;
    }

    public List<Oda> getOdalar() {
        return odalar;
    }
}
