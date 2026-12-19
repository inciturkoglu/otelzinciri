package com.otelzinciri.otel;

public class AileOdasi extends Oda
{

    public AileOdasi(Otel otel,int odaNo, int kapasite, double tabanFiyat) {
        super(otel,odaNo,kapasite,tabanFiyat);
    }

    @Override
    public OdaTipi getTip()
    {
        return OdaTipi.AILE;
    }
}
