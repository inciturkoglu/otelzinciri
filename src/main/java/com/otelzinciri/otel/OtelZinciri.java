package com.otelzinciri.otel;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.otelzinciri.ortak.OtelKatalogu;
import com.otelzinciri.ortak.OtelSistemiException;

/** Zincirdeki bütün otelleri tutar; diğer parçalar otellere bu sınıf üzerinden ulaşır. */
public class OtelZinciri implements OtelKatalogu {

    private final List<Otel> oteller = new ArrayList<>();

    public OtelZinciri() {
        try {
            oteller.addAll(new OtelDosyasi().yukle());
        } catch (OtelSistemiException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public List<Otel> otelleriGetir() {
        return new ArrayList<>(oteller);
    }

    @Override
    public List<Otel> sehreGoreOteller(String sehir) {
        List<Otel> sonuc = new ArrayList<>();
        for (Otel otel : oteller) {
            if (otel.getSehir().equalsIgnoreCase(sehir)) {
                sonuc.add(otel);
            }
        }
        return sonuc;
    }

    @Override
    public List<String> sehirler() {
        List<String> sonuc = new ArrayList<>();
        for (Otel otel : oteller) {
            if (!sonuc.contains(otel.getSehir())) {
                sonuc.add(otel.getSehir());
            }
        }
        sonuc.sort(Collator.getInstance(Locale.forLanguageTag("tr-TR")));
        return sonuc;
    }

    @Override
    public Oda odaBul(int otelNo, int odaNo) {
        for (Otel otel : oteller) {
            if (otel.getNo() == otelNo) {
                for (Oda oda : otel.getOdalar()) {
                    if (oda.getOdaNo() == odaNo) {
                        return oda;
                    }
                }
            }
        }
        return null;
    }
}