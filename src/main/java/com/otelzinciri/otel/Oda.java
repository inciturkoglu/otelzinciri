package com.otelzinciri.otel;

import java.util.ArrayList;
import java.util.List;

// BAŞLANGIÇ: Sözleşmedeki getter'lar hazır. Alt sınıfları (StandartOda, AileOdasi, Suit) ve gerisini İnci yazacak.
public abstract class Oda {

    private final Otel otel;
    private final int odaNo;
    private final int kapasite;
    private final double tabanFiyat;
    private final List<String> ozellikler = new ArrayList<>();

    protected Oda(Otel otel, int odaNo, int kapasite, double tabanFiyat) {
        this.otel = otel;
        this.odaNo = odaNo;
        this.kapasite = kapasite;
        this.tabanFiyat = tabanFiyat;
    }

    public abstract OdaTipi getTip();

    public Otel getOtel() {
        return otel;
    }

    public int getOtelNo() {
        return otel.getNo();
    }

    public int getOdaNo() {
        return odaNo;
    }

    public int getKapasite() {
        return kapasite;
    }

    public double getTabanFiyat() {
        return tabanFiyat;
    }

    public List<String> getOzellikler() {
        return ozellikler;
    }
}
