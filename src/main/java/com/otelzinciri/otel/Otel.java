package com.otelzinciri.otel;

import java.util.ArrayList;
import java.util.List;

public class Otel {

    private final int no;
    private final String ad;
    private final String sehir;
    private final int yildiz;
    private final List<Oda> odalar = new ArrayList<>();
    private String aciklama = "";
    private String semt = "";
    private final List<String> olanaklar = new ArrayList<>();
    private String gorsel = "";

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

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public String getSemt() {
        return semt;
    }

    public void setSemt(String semt) {
        this.semt = semt;
    }

    public List<String> getOlanaklar() {
        return olanaklar;
    }

    /** gorseller/oteller/ klasöründeki dosyanın adı (ör. "liman-otel.jpg"); yoksa boş. */
    public String getGorsel() {
        return gorsel;
    }

    public void setGorsel(String gorsel) {
        this.gorsel = gorsel;
    }

    public void olanakEkle(String olanak) {
        olanaklar.add(olanak);
    }

    public void odaEkle(Oda oda) {
        odalar.add(oda);
    }

    public void odaSil(Oda oda) {
        odalar.remove(oda);
    }
}
