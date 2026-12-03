package com.otelzinciri.otel;

import com.otelzinciri.ortak.OtelKatalogu;
import java.util.ArrayList;
import java.util.List;

// GEÇİCİ: Şimdilik boş liste döndürür. İnci, oteller.txt ve odalar.txt'i okuyacak şekilde dolduracak.
public class OtelZinciri implements OtelKatalogu {

    private final List<Otel> oteller = new ArrayList<>();

    @Override
    public List<Otel> otelleriGetir() {
        return new ArrayList<>(oteller);
    }

    @Override
    public List<Otel> sehreGoreOteller(String sehir) {
        return new ArrayList<>();
    }

    @Override
    public List<String> sehirler() {
        return new ArrayList<>();
    }

    @Override
    public Oda odaBul(int otelNo, int odaNo) {
        return null;
    }
}
