package com.otelzinciri.otel;

public class Suit extends Oda
{

    public Suit(Otel otel,int odaNo, int kapasite, double tabanFiyat) {
        super(otel,odaNo,kapasite,tabanFiyat);
    }

    @Override
    public OdaTipi getTip()
    {
        return OdaTipi.SUIT;
    }
}
