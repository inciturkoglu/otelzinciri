package com.otelzinciri.rezervasyon;

import com.otelzinciri.ortak.OtelSistemiException;

public class IptalEdilemezException extends OtelSistemiException {
    public IptalEdilemezException(String mesaj) {
        super(mesaj);
    }
}
