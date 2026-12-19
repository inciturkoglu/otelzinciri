package com.otelzinciri.otel;

public class StandartOda extends Oda
{

    public StandartOda(Otel otel,int odaNo, int kapasite, double tabanFiyat) {
        super(otel,odaNo,kapasite,tabanFiyat);
    }

    @Override
    public OdaTipi getTip()
    {
        return OdaTipi.STANDART;
    }
}
