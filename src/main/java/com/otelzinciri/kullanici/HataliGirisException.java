package com.otelzinciri.kullanici;

import com.otelzinciri.ortak.OtelSistemiException;

/** Kullanıcı adı veya şifre doğrulaması başarısız olduğunda fırlatılır. */
public class HataliGirisException extends OtelSistemiException {

    public HataliGirisException(String mesaj) {
        super(mesaj);
    }
}
