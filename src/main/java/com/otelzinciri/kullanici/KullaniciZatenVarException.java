package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;

/** Sistemde zaten kayıtlı bir kullanıcı adıyla yeniden kayıt olunmak istendiğinde fırlatılır. */
public class KullaniciZatenVarException extends OtelSistemiException {

    public KullaniciZatenVarException(String mesaj) {
        super(mesaj);
    }
}
