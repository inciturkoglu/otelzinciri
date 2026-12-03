module com.otelzinciri {
    requires javafx.controls;
    requires javafx.fxml;

    // FXML controller'lara, TableView de model sınıflarının getter'larına erişebilsin diye
    opens com.otelzinciri to javafx.fxml;
    opens com.otelzinciri.ortak to javafx.fxml;
    opens com.otelzinciri.otel to javafx.fxml, javafx.base;
    opens com.otelzinciri.rezervasyon to javafx.fxml, javafx.base;
    opens com.otelzinciri.kullanici to javafx.fxml, javafx.base;
    opens com.otelzinciri.fiyat to javafx.fxml, javafx.base;

    exports com.otelzinciri;
    exports com.otelzinciri.ortak;
    exports com.otelzinciri.otel;
    exports com.otelzinciri.rezervasyon;
    exports com.otelzinciri.kullanici;
    exports com.otelzinciri.fiyat;
}
