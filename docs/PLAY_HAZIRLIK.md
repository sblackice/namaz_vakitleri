# Google Play hazırlığı — Kolay Namaz Vakti

Bu belge, Play Console'da doldurulacak alanlar için taslaktır. Yüklenecek dosya: `dist/KolayNamazVakti-<sürüm>.aab`.

## Teknik durum (2.8 sürümünde tamamlandı)

| Gereksinim | Durum |
|---|---|
| Hedef Android sürümü: Android 16 (API 36) | Tamam (`targetSdkVersion 36`) |
| Yükleme biçimi: Android App Bundle (AAB) | Tamam (`./build_aab.sh`, bundletool 1.18.3 ile doğrulandı) |
| İmza: yükleme anahtarı `keystore/imza.jks` | Tamam (depo sahibinde yedeği olmalı; Play App Signing'de "yükleme anahtarı" olur) |
| USE_EXACT_ALARM (yalnızca alarm/takvim uygulamalarına izinli) | Kaldırıldı; yerine SCHEDULE_EXACT_ALARM (kullanıcı Ezan sayfasından izin verir) |
| Kenardan kenara görünüm (Android 15+ zorunlu) | Tamam (sistem çubukları kadar iç boşluk) |
| Geri hareketi (Android 16'da onBackPressed çağrılmaz) | Tamam (OnBackInvokedCallback) |
| Konum izninden önce açık bilgilendirme | Tamam (Şehir seçimi ve En Yakın Cami) |
| Gizlilik politikası (uygulama içinde + internet adresi) | Tamam: Diğer Ayarlar → Gizlilik Politikası; `docs/GIZLILIK.md` |

Gizlilik politikası adresi (Play Console'a yazılacak):
https://github.com/sblackice/namaz_vakitleri/blob/claude/wizardly-cray-z8tcp1/docs/GIZLILIK.md
(Depo herkese açık olmalıdır. Dal adı değişirse bu adres de değişir.)

## Sizin yapacaklarınız (hesap açılınca birlikte)

1. Play Console geliştirici hesabı (25 ABD doları, kimlik doğrulama).
2. Kapalı test: en az 12 test kullanıcısı, 14 gün kesintisiz. Ardından üretim erişimi başvurusu.
3. Geliştirici iletişim e-postası (Play mağaza sayfasında görünür; gizlilik politikası buna yönlendirir).
4. Hakların kontrolü:
   - **Hazır ezan kayıtları** (`ezan_1/2/3.mp3`): kaynağı ve lisansı belirsiz. Hakkınız yoksa Play sürümünden çıkarılmalı.
   - **Uygulama logosu**: size ait mi?
   - **Esmâ-ül Hüsnâ sesleri** (ElevenLabs): aboneliğinizin bu kullanıma izin verdiğini ElevenLabs şartlarından kontrol edin.

## Mağaza sayfası taslağı

**Uygulama adı (en fazla 30 karakter):** Kolay Namaz Vakti

**Kısa açıklama (en fazla 80 karakter):**
Büyük yazılı namaz vakitleri, ezan, kıble, dualar, Esmâ-ül Hüsnâ ve zikirmatik.

**Tam açıklama:**
Kolay Namaz Vakti, büyük yazısı ve sade ekranıyla herkesin, özellikle yaşlıların rahatça kullanabileceği bir namaz vakti uygulamasıdır. Reklam ve takip yoktur.

• Namaz vakitleri: Türkiye'nin 81 ili ve 973 ilçesi için, internet olmadan telefonda hesaplanır. Sıradaki vakte kalan süre büyük yazıyla sayılır.
• Otomatik konum: İsterseniz gittiğiniz yere göre vakitler kendiliğinden güncellenir.
• Ezan ve bildirim: Vakit girince ezan veya bildirim; vakitten önce hatırlatma.
• Kıble pusulası: Seccade üzerinde Kâbe yönünü gösteren ok.
• Dini gün ve geceler: Tarihleri ve kısa bilgileriyle.
• Namazda okunan dualar: Arapça yazılış, Türkçe okunuş ve anlam.
• Esmâ-ül Hüsnâ: 99 isim, anlamları ve seslendirme.
• Zikirmatik: Hedef belirleyin; hedefe gelince durur ve titrer.
• En yakın cami: Haritada çevrenizdeki camiler.
• Günün Hadisi: Buhârî ve Müslim'den.
• 7 renk teması ve 3 yazı boyutu.

Vakitler astronomik hesapla bulunur; Diyanet takviminden küçük farklar olabilir, her vakit için dakika düzeltmesi yapılabilir.

**Kategori:** Yaşam Tarzı (Lifestyle). **İçerik derecelendirmesi:** anketi doldurulacak (şiddet, reklam vb. yok).

## "Veri güvenliği" formu için önerilen yanıtlar

Google'ın kuralına göre yalnızca telefonda işlenen ve hiçbir yere gönderilmeyen veri "toplanan" olarak bildirilmez.
(Kaynak: https://support.google.com/googleplay/android-developer/answer/10787469)

- Vakitler, kıble, otomatik konum: konum telefonda kalır → bildirilmez.
- **En Yakın Cami**: kullanıcı sayfayı açınca konum koordinatları OpenStreetMap Overpass sunucusuna gönderilir.
  Bu, kullanıcının başlattığı ve beklediği bir işlem; veri geliştiriciye gelmez ve saklanmaz.
  Formda "Konum → Yaklaşık/Kesin konum: toplanıyor, uygulama işlevi için, geçici işleniyor, isteğe bağlı" olarak
  bildirilmesi en güvenli seçenektir. (Bu yorum kesin değildir; hesap açılınca formdaki güncel açıklamalarla birlikte kontrol edeceğiz.)
- Veri şifreleme: Overpass ve harita bağlantıları HTTPS.
- Veri silme: uygulama hesap tutmaz; tüm veriler uygulama kaldırılınca silinir.
- Reklam kimliği: kullanılmıyor.
