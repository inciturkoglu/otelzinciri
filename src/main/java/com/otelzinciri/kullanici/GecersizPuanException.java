package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;

/** Yorum puanı geçerli aralıkta (1-5) olmadığında fırlatılır. */
public class GecersizPuanException extends OtelSistemiException {

    public GecersizPuanException(String mesaj) {
        super(mesaj);
    }
}
