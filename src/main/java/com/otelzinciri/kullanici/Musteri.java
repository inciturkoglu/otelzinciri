package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.EkranYoneticisi;

public class Musteri extends Kullanici {

    public Musteri(String kullaniciAdi, String sifre, String adSoyad, String eposta) {
        super(kullaniciAdi, sifre, adSoyad, eposta);
    }

    @Override
    public String anaEkran() {
        return EkranYoneticisi.ODA_ARAMA;
    }
}
