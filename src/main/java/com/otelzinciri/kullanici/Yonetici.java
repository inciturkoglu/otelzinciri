package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.EkranYoneticisi;

public class Yonetici extends Kullanici {

    public Yonetici(String kullaniciAdi, String sifre, String adSoyad, String eposta) {
        super(kullaniciAdi, sifre, adSoyad, eposta);
    }

    @Override
    public String anaEkran() {
        return EkranYoneticisi.YONETICI_PANEL;
    }
}
