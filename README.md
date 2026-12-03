# Kurcala

Bir iş ya da proje fikrini sorularla kurcalayıp gözden kaçanları ortaya çıkaran
Android uygulaması. İnternetsiz çalışır, izin istemez, veriler telefonda kalır.

## Değiştirmek istersen

| Ne | Dosya |
|---|---|
| Sorular ve başlıklar | `app/src/main/assets/sorular.json` |
| Renkler, geçişler, köşeler | `app/src/main/java/io/github/amcolorblind/kurcala/arayuz/Tema.kt` |
| Ekran yazıları | `app/src/main/java/io/github/amcolorblind/kurcala/arayuz/Metinler.kt` |

`sorular.json` kuralları:
- Her sorunun `id` değeri benzersiz olmalı. **Var olan id'leri değiştirme**, kayıtlı cevaplar onlara bağlı.
- `secenekler` boş olabilir; o zaman yalnız not yazılır.
- `eger`: soru yalnız adı geçen sorunun cevabı listedekilerden biriyse görünür.
  O soru aynı başlıkta ve daha yukarıda olmalı.

Her gönderimde GitHub Actions testleri koşar; hatalı bir düzenleme testte yakalanır.

## Üçüncü taraf bileşenler

- Kotlin, AndroidX, Jetpack Compose, kotlinx.serialization: Apache 2.0
- JUnit 4 (yalnız testte): Eclipse Public License 1.0
- Derleme adımları: actions/* ve gradle/actions (MIT), reactivecircus/android-emulator-runner (Apache 2.0)

© 2026 AmColorblind. Tüm hakları saklıdır. Bkz. [LICENSE](LICENSE).
Uygulamadaki sorular hukuki ya da mali danışmanlık değildir.
