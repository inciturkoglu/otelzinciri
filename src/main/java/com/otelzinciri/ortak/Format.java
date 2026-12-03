package com.otelzinciri.ortak;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Format {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private Format() {
    }

    /** 2026-12-20 → "20.12.2026" */
    public static String tarih(LocalDate tarih) {
        return tarih == null ? "" : tarih.format(TARIH);
    }

    /** 1250.0 → "1.250,00 ₺" */
    public static String para(double tutar) {
        NumberFormat bicim = NumberFormat.getNumberInstance(TR);
        bicim.setMinimumFractionDigits(2);
        bicim.setMaximumFractionDigits(2);
        return bicim.format(tutar) + " ₺";
    }

    /** 0.25 → "%25" */
    public static String yuzde(double oran) {
        return "%" + Math.round(oran * 100);
    }
}
