package com.otelzinciri.ortak;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class Bildirim {

    private Bildirim() {
    }

    public static void hata(String mesaj) {
        goster(Alert.AlertType.ERROR, "Hata", mesaj);
    }

    public static void basari(String mesaj) {
        goster(Alert.AlertType.INFORMATION, "Bilgi", mesaj);
    }

    /** Evet/Hayır sorar; kullanıcı onaylarsa true döner. */
    public static boolean onayla(String soru) {
        Alert pencere = olustur(Alert.AlertType.CONFIRMATION, "Onay", soru);
        Optional<ButtonType> cevap = pencere.showAndWait();
        return cevap.isPresent() && cevap.get() == ButtonType.OK;
    }

    private static void goster(Alert.AlertType tur, String baslik, String mesaj) {
        olustur(tur, baslik, mesaj).showAndWait();
    }

    private static Alert olustur(Alert.AlertType tur, String baslik, String mesaj) {
        Alert pencere = new Alert(tur);
        pencere.setTitle(baslik);
        pencere.setHeaderText(null);
        pencere.setContentText(mesaj);
        if (EkranYoneticisi.anaPencere() != null && EkranYoneticisi.anaPencere().isShowing()) {
            pencere.initOwner(EkranYoneticisi.anaPencere());
        }
        String stil = EkranYoneticisi.stilAdresi();
        if (stil != null) {
            pencere.getDialogPane().getStylesheets().add(stil);
        }
        pencere.getDialogPane().getStyleClass().add("bildirim");
        return pencere;
    }
}
