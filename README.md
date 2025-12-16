# Teacher Contract Notifier

Öğretmenlerin sözleşme bitiş tarihlerini takip eden ve bildirim gönderen Android uygulaması.

## Özellikler

- **Öğretmen Takibi:** İsim, Branş, Okul ve Sözleşme Bitiş Tarihi bilgileriyle öğretmen kaydı.
- **Excel İçe Aktarma:** `.xlsx` formatındaki dosyalardan toplu veri aktarımı.
- **Otomatik Bildirimler:** Sözleşme bitimine 7, 3 ve 1 gün kala otomatik bildirimler.
- **Görsel Tasarım:** Modern "Dark Mode" ve Neon tema.
- **Kategoriler:** Anaokulu, İlkokul ve Ortaokul bazlı listeleme.

## Kurulum ve Çalıştırma (Geliştiriciler İçin)

Arkadaşlarınızın bu projeyi kod olarak çalıştırabilmesi için bilgisayarlarında **Android Studio** kurulu olmalıdır.

1.  **Projeyi Klonlayın:**
    ```bash
    git clone https://github.com/fatihocalan-oss/TeacherContracts.git
    ```
2.  **Android Studio'da Açın:**
    - Android Studio'yu başlatın.
    - "Open" diyerek projenin klasörünü seçin.
3.  **Senkronizasyon:**
    - Gradle senkronizasyonunun bitmesini bekleyin.
4.  **Çalıştırın:**
    - Bir emülatör veya USB ile bağlı bir Android cihaz seçerek "Run" (Yeşil üçgen) tuşuna basın.

## APK Paylaşımı (Kullanıcılar İçin)

Eğer arkadaşlarınız geliştirici değilse ve sadece uygulamayı telefonlarına kurmak istiyorlarsa, onlara kaynak kodunu değil, **APK dosyasını** göndermelisiniz.

### APK Nasıl Oluşturulur?

1.  Android Studio'da en sağdaki **Gradle** sekmesini açın.
2.  `app > Tasks > build > assembleDebug` yolunu izleyin ve çift tıklayın.
3.  İşlem bittiğinde APK dosyası şurada oluşacaktır:
    `app/build/outputs/apk/debug/app-debug.apk`
4.  Bu dosyayı WhatsApp, E-posta veya GitHub Releases üzerinden arkadaşlarınıza gönderebilirsiniz.

## Kullanılan Teknolojiler

- Kotlin
- Jetpack Compose (UI)
- Room Database (Veritabanı)
- WorkManager (Bildirimler)
- Apache POI (Excel işlemleri)
