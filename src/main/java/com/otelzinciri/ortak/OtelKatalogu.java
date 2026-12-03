package com.otelzinciri.ortak;

import com.otelzinciri.otel.Oda;
import com.otelzinciri.otel.Otel;
import java.util.List;

/** İnci uygular (OtelZinciri). İmzalar ortak karardır, tek başına değiştirmeyin. */
public interface OtelKatalogu {

    List<Otel> otelleriGetir();

    List<Otel> sehreGoreOteller(String sehir);

    /** Alfabetik şehir listesi. */
    List<String> sehirler();

    /** Bulamazsa null döner. */
    Oda odaBul(int otelNo, int odaNo);
}
