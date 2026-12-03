package com.otelzinciri.ortak;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Program verisini calisma-verisi/ klasöründe tutar.
 * İlk açılışta data/ornek/ içindeki dosyalar oraya kopyalanır.
 * calisma-verisi/ Git'e gönderilmez; sıfırlamak için klasörü silmek yeterli.
 */
public class VeriKlasoru {

    private static final Path ORNEK = Paths.get("data", "ornek");
    private static final Path CALISMA = Paths.get("calisma-verisi");

    private VeriKlasoru() {
    }

    public static void hazirla() {
        try {
            Files.createDirectories(CALISMA);
            if (!Files.isDirectory(ORNEK)) {
                return;
            }
            try (DirectoryStream<Path> dosyalar = Files.newDirectoryStream(ORNEK, "*.txt")) {
                for (Path ornekDosya : dosyalar) {
                    Path hedef = CALISMA.resolve(ornekDosya.getFileName());
                    if (!Files.exists(hedef)) {
                        Files.copy(ornekDosya, hedef);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Veri klasörü hazırlanamadı: " + e.getMessage());
        }
    }

    /** Örn. VeriKlasoru.dosya("odalar.txt") */
    public static Path dosya(String ad) {
        return CALISMA.resolve(ad);
    }
}
