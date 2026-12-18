package com.otelzinciri.rezervasyon;

import com.otelzinciri.ortak.OtelSistemiException;

public class GecersizTarihException extends OtelSistemiException {
    public GecersizTarihException(String mesaj) {
        super(mesaj);
    }
}