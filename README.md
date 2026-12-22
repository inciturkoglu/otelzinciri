# Nar Otelleri

Dört şehirde on butik otelden oluşan kurgusal bir otel zinciri için **dinamik fiyatlı rezervasyon sistemi**. Java 21 ve JavaFX 21 ile geliştirilmiş bir masaüstü uygulamasıdır.

Marmara Üniversitesi Bilgisayar Mühendisliği, Nesne Yönelimli Programlama (BLM2005) dersi dönem projesi, Grup 14.

![Keşfet ekranı](ekran-goruntuleri/kesfet.jpg)

## Özellikler

**Müşteri**
- Türkiye haritası ve otel vitriniyle otelleri keşfetme
- Şehir, tarih ve kişi sayısına göre boş oda arama; oda tipi, otel ve fiyata göre filtreleme
- Gece gece hesaplanan dinamik fiyat ve fiş görünümünde fiyat dökümü
- Rezervasyon yapma, konaklama kartı (bilet), iptal etme
- Tamamlanan konaklamalar için puan ve yorum bırakma

**Yönetici**
- Günlük özet paneli: doluluk, bugün gelen misafirler, otel otel doluluk
- Oda ekleme ve silme
- Oda ve gün bazlı doluluk takvimi
- Sezon, hafta sonu, doluluk ve erken rezervasyon fiyat kurallarını düzenleme
- Otel bazlı gelir raporu

| Oda arama | Fiyat dökümü | Yönetici paneli |
| --- | --- | --- |
| ![Oda arama](ekran-goruntuleri/oda-arama.jpg) | ![Fiyat dökümü](ekran-goruntuleri/fiyat-dokumu.jpg) | ![Yönetici paneli](ekran-goruntuleri/yonetici-paneli.jpg) |

## Çalıştırma

Bilgisayarda **Java 21** kurulu olması yeterlidir. Maven ve JavaFX, projedeki Maven Wrapper tarafından otomatik indirilir.

```bash
# Windows
mvnw.cmd javafx:run

# macOS / Linux
./mvnw javafx:run
```

| Hesap | Kullanıcı adı | Şifre |
| --- | --- | --- |
| Müşteri | `ahmet` | `123456` |
| Yönetici | `admin` | `admin123` |

Örnek veriler `data/ornek/` klasöründedir. Program ilk açılışta bunları `calisma-verisi/` klasörüne kopyalar ve değişiklikleri oraya yazar. Örnek verilere dönmek için `calisma-verisi/` klasörünü silmek yeterlidir.

## Proje yapısı

| Paket | İçerik |
| --- | --- |
| `ortak` | Paketler arası interface'ler, ekran geçişleri, ortak yardımcı sınıflar |
| `otel` | Otel ve oda modeli, Keşfet, otel detay ve yönetici ekranları |
| `rezervasyon` | Rezervasyon kuralları, oda arama, onay, bilet ve Rezervasyonlarım |
| `kullanici` | Giriş, kayıt, kullanıcı rolleri, yorum ve puanlama |
| `fiyat` | Dinamik fiyat kuralları, fiyat dökümü, gelir raporu |

## Ekip

| | Sorumlu olduğu bölüm |
| --- | --- |
| **İnci Türkoğlu** | Ortak altyapı, otel ve oda yönetimi, arayüz tasarımı |
| **Ayşe Nur Ekren** | Rezervasyon modülü |
| **Kadir Kuşkonmaz** | Kullanıcı yönetimi, dinamik fiyat, değerlendirme |

## Kaynaklar

Harita verisi [Natural Earth](https://www.naturalearthdata.com/) (kamuya açık). Fotoğraflar [Pexels](https://www.pexels.com/). Yazı tipleri Fraunces, DM Sans ve Courier Prime (SIL Open Font License, lisans dosyaları `fontlar/` klasöründe).
