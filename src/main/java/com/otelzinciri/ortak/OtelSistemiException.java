package com.otelzinciri.ortak;

/** Projedeki bütün özel istisnaların atası. Mesaj, kullanıcıya gösterilecek Türkçe cümledir. */
public class OtelSistemiException extends Exception {

    public OtelSistemiException(String mesaj) {
        super(mesaj);
    }
}
