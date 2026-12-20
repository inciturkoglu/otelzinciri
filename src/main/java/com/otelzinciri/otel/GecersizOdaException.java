package com.otelzinciri.otel;

import com.otelzinciri.ortak.OtelSistemiException;

/**
 * Hatalı oda bilgisi girildiğinde fırlatılır: aynı oda numarası, 0 ya da negatif kapasite,
 * negatif fiyat, ileri tarihli rezervasyonu olan odayı silmeye çalışmak gibi.
 * Mesaj, kullanıcıya gösterilecek Türkçe cümledir.
 */
public class GecersizOdaException extends OtelSistemiException {

    public GecersizOdaException(String mesaj) {
        super(mesaj);
    }
}
