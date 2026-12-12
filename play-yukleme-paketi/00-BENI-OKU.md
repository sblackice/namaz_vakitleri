# Kolay Namaz Vakti — Google Play Yükleme Paketi

Sürüm: 1.0 (sürüm kodu 1) · Paket adı: `tr.kolay.namazvakti` · Hedef Android: 16 (API 36), en düşük: Android 7.0
.aab SHA-256: `6db23c07b182be37d2c00ede63a658c75270fd230eb1615b697d9a6ed68c9bae`

## Klasörde ne var?
| Klasör / dosya | Ne işe yarar? |
|---|---|
| `1-YUKLENECEK-DOSYA/KolayNamazVakti.aab` | Play Console'a yüklenecek uygulama paketi (yükleme anahtarıyla imzalı) |
| `2-metinler/play-store-metin.md` | Uygulama adı, kısa ve uzun açıklama (kopyala-yapıştır) |
| `2-metinler/gizlilik-politikasi.md` | Gizlilik politikası (Play bir bağlantı ister) |
| `3-gorseller/uygulama-simgesi-512x512.png` | Mağaza simgesi |
| `3-gorseller/one-cikan-gorsel-1024x500.png` | Öne çıkan görsel (zorunlu) |
| `3-gorseller/telefon-ekran-goruntuleri/` | 6 ekran görüntüsü (yan boşluklar eklendi, oran 9:16) |
| `GIZLI-anahtar-yedegi/` | **Yükleme anahtarı ve şifresi. Kimseyle paylaşmayın, güvenli yere yedekleyin.** |

## Yapılacaklar sırası (Play Console)
1. Uygulama oluştur (ad: Kolay Namaz Vakti, Türkçe, Uygulama, Ücretsiz).
2. Mağaza girişi: metinleri ve görselleri `2-metinler` ve `3-gorseller` içinden yükleyin.
3. Gizlilik politikası bağlantısı: dosyayı internette bir adrese koyup o adresi yazın (GitHub'da ana dala alındıktan sonra bağlantı çalışır).
4. Uygulama içeriği formları: reklam yok, konum izni var (yalnızca düğmeye basınca), tam zamanlı alarm izni beyanı.
5. Test → Kapalı test: .aab dosyasını yükleyin. Kişisel hesapta yayından önce 12 test kullanıcısı ve 14 gün şartı olabilir.
6. Yayın: şartlar tamamlanınca Üretim'e başvurun.

## Doğrulanamayanlar
- .aab dosyasını gerçek telefonda veya emülatörde denemedim; yalnızca bundletool ile doğruladım.
- Namaz vakti uygulamasının `USE_EXACT_ALARM` iznine Play'de izin verilip verilmediğini doğrulayamadım.
- Ekran görüntüleri eski sürümden (hedef SDK 34) alındı; yeni sürümde kenar boşlukları farklı olabilir.
