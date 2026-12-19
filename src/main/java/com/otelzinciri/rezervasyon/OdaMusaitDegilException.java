package com.otelzinciri.rezervasyon;

import com.otelzinciri.ortak.OtelSistemiException;

public class OdaMusaitDegilException extends OtelSistemiException {
    public OdaMusaitDegilException(String mesaj) {
        super(mesaj);
    }
}