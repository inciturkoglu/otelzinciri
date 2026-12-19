package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;

/** İlgili rezervasyon veya kullanıcı için yorum yapılamadığında fırlatılır. */
public class YorumYapilamazException extends OtelSistemiException {

    public YorumYapilamazException(String mesaj) {
        super(mesaj);
    }
}
