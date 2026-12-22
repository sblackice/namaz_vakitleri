# Google Play'e yükleme rehberi — Namaz Vakitleri 3.8 (sürüm kodu 18)

Bu rehber, Play Console'da doldurulacak her alanı sırayla verir. Metinlerin çoğu kopyala-yapıştır içindir.
"**Sizin**" yazan adımlar yalnızca hesap sahibinin yapabileceği işlerdir.

## 0. Hazır dosyalar

| Ne | Dosya | Play'in şartı |
|---|---|---|
| Uygulama paketi (AAB) | `dist/NamazVakitleri-3.8.aab` | Yeni uygulamalar AAB ile yüklenir; Android 16 (API 36) hedefli — tamam |
| Uygulama simgesi | `docs/play/simge-512.png` | 512×512, 32-bit PNG, en fazla 1 MB — tamam (300 KB) |
| Tanıtım görseli | `docs/play/tanitim-1024x500.png` | 1024×500, 24-bit PNG (alfasız) — tamam |
| Telefon ekran görüntüleri (8 adet) | `docs/play/ekran-*.png` | 1080×2340, oran 2,17 (en fazla 2,3), alfasız, en az 2 adet — tamam |
| Kısa açıklama | `docs/play/kisa-aciklama.txt` | En fazla 80 karakter — 76 |
| Uzun açıklama | `docs/play/tam-aciklama.txt` | En fazla 4000 karakter — yaklaşık 2570 |
| Sürüm notu | `docs/play/surum-notlari.txt` | — |
| Test daveti mesajı | `docs/play/test-davet-mesaji.txt` | 12 test kullanıcısı için |
| Gizlilik politikası | https://github.com/sblackice/namaz_vakitleri/blob/claude/intelligent-shannon-b35yjm/docs/GIZLILIK.md | Uygulamada da var: Diğer Ayarlar → Gizlilik Politikası. Depo herkese açık olduğu için bağlantı girişsiz açılır. |
| Yükleme (imza) anahtarı | `yukleme.jks` + `sifre.txt` (depoda değil; pakette `GIZLI-anahtar` klasöründe) | Saklayın; kaybolursa güncelleme yüklemek zorlaşır |

Görsel kuralları: https://support.google.com/googleplay/android-developer/answer/9866151

## 1. Hesap ve uygulamayı oluşturma (**Sizin**)

1. https://play.google.com/console adresine girin, geliştirici hesabı açın (bir seferlik 25 ABD doları, kimlik doğrulaması).
   Hesap türü olarak **Kişisel** seçilebilir.
2. **Uygulama oluştur**:
   - Uygulama adı: `Namaz Vakitleri`
   - Varsayılan dil: **Türkçe – tr-TR**
   - Uygulama mı oyun mu: **Uygulama**
   - Ücretsiz mi ücretli mi: **Ücretsiz**
   - Beyan kutularını işaretleyin.

## 2. Mağaza sayfası (Büyüme → Mağaza varlığı → Ana mağaza girişi)

- **Uygulama adı:** Namaz Vakitleri
- **Kısa açıklama:** `docs/play/kisa-aciklama.txt` içeriği
- **Tam açıklama:** `docs/play/tam-aciklama.txt` içeriği
- **Uygulama simgesi:** `simge-512.png` · **Öne çıkan grafik:** `tanitim-1024x500.png`
- **Telefon ekran görüntüleri:** `docs/play/` içindeki tüm `ekran-*.png` dosyaları (dosya adı sırasıyla)
- **Kategori:** Yaşam Tarzı (Lifestyle)
- **İletişim e-postası:** (**Sizin** — mağazada herkese görünür; gizlilik politikası bu adrese yönlendiriyor)

## 3. Uygulama içeriği (Politika → Uygulama içeriği)

| Bölüm | Önerilen yanıt |
|---|---|
| Gizlilik politikası | Yukarıdaki GitHub adresi |
| Reklamlar | **Hayır**, uygulamada reklam yok |
| Uygulama içi satın alma / abonelik | **Yok** — uygulama tamamen ücretsiz; Play Console'da ürün veya abonelik oluşturmayın |
| Uygulama erişimi | **Tüm işlevler özel erişim olmadan kullanılabilir** (giriş/üyelik yok) |
| İçerik derecelendirmesi | Anket → kategori **"Diğer tüm uygulama türleri"**. Şiddet, cinsellik, küfür, uyuşturucu, kumar: **Hayır**. Kullanıcılar birbiriyle iletişim kuruyor mu: **Hayır**. Konumu diğer kullanıcılarla paylaşıyor mu: **Hayır**. Dijital satın alma: **Hayır**. |
| Hedef kitle | **13–15, 16–17, 18 ve üzeri**. (13 yaş altını seçmek "Aileler" politikasının ek şartlarını getirir.) |
| Haber uygulaması | **Hayır** |
| Reklam kimliği | **Hayır**, kullanılmıyor |
| Devlet uygulaması / Finans / Sağlık | **Hayır** |
| Veri güvenliği | Aşağıdaki 4. bölüm |
| Ön plan hizmeti beyanı | Aşağıdaki 5. bölüm (**video gerekiyor**) |

## 4. Veri güvenliği formu

Kural: Yalnızca telefonda işlenip dışarı gönderilmeyen veri "toplanan" sayılmaz.
(https://support.google.com/googleplay/android-developer/answer/10787469)

- **Uygulama kullanıcı verisi topluyor veya paylaşıyor mu?** **Evet** — tek neden "En Yakın Cami" sayfası.
  - Vakitler, kıble ve otomatik konum için konum telefonda kalır (bildirilmez).
  - En Yakın Cami sayfası açılınca konum koordinatları OpenStreetMap verisi sunan sunuculara (Overpass, Nominatim) gönderilir.
- **Aktarılan veriler şifreleniyor mu?** **Evet** (HTTPS)
- **Kullanıcılar veri silinmesini isteyebilir mi?** Geliştirici veri saklamaz; uygulama kaldırılınca her şey silinir.
- **Veri türü:** Konum → **Yaklaşık konum** ve **Kesin konum**
  - Toplanıyor: **Evet** · Paylaşılıyor: **Hayır** (kullanıcının başlattığı ve beklediği aktarım istisnası)
  - Geçici olarak işleniyor: **Evet** · Zorunlu mu: **İsteğe bağlı**
  - Amaç: **Uygulama işlevi**

Bu yanıtlar en güvenli yorumdur; formda Google'ın güncel açıklamalarıyla birlikte son kez kontrol edeceğiz.

## 5. Ön plan hizmeti beyanı (ezan çalma) — video gerekiyor

Uygulama, ezanı çalarken "medya oynatma" türünde bir ön plan hizmeti kullanır. Android 14+ hedefleyen uygulamalar bunu beyan etmeli
ve kısa bir tanıtım videosu bağlantısı vermelidir. (https://support.google.com/googleplay/android-developer/answer/13392821)

- **Tür:** Medya oynatma (Media playback)
- **Açıklama (yapıştırın):**
  > Kullanıcı Ezan sayfasında hangi vakitlerde ezan okunacağını ve ezan sesini kendisi seçer. Seçtiği vakit girince uygulama seçilen ezan sesini çalar ve bildirimde "Durdur" düğmesi gösterir. Ses en fazla birkaç dakika sürer ve kullanıcı istediği an durdurabilir. Ezan sesi ayrıca "Ezanı Dene" düğmesiyle kullanıcı tarafından başlatılabilir.
- **Ertelenirse etkisi (yapıştırın):**
  > Hizmet ertelenir veya kesilirse ezan, namaz vaktinde değil geç okunur ya da yarıda kesilir; kullanıcı vakti kaçırabilir.
- **Video (Sizin, yaklaşık 30 saniye):**
  1. Telefonda ekran kaydını başlatın (bildirim panelinde **Ekran kaydı**).
  2. Namaz Vakitleri → **Ezan** → bir vakti **AÇIK** yapın → **Ezan 1**'i seçin → **▶ Ezanı Dene**.
  3. Ezan çalarken bildirim panelini indirip "Ezan okunuyor" bildirimini gösterin, sonra **Durdur**'a dokunun.
  4. Videoyu YouTube'a **Liste dışı** olarak yükleyin, bağlantıyı forma yapıştırın.

## 6. Kapalı test ve yayın (**Sizin**, 14 gün)

13 Kasım 2023'ten sonra açılan kişisel hesaplarda zorunludur: **en az 12 test kullanıcısı, 14 gün kesintisiz**.
(https://support.google.com/googleplay/android-developer/answer/14151465)

1. **Test → Kapalı test → Kanal oluştur.**
2. **Test kullanıcıları:** e-posta listesi oluşturup 12+ Gmail adresi ekleyin.
3. **Yeni sürüm oluştur:**
   - **Play Uygulama İmzalama**'yı kabul edin. Google uygulama imza anahtarını kendisi saklar; `yukleme.jks` sizin **yükleme anahtarınız** olur.
   - `dist/NamazVakitleri-3.8.aab` dosyasını yükleyin.
   - Sürüm notu: `docs/play/surum-notlari.txt`
4. **Ülkeler:** Türkiye (isteğe göre diğerleri).
5. Test bağlantısını kopyalayıp `docs/play/test-davet-mesaji.txt` içine koyun ve 12 kişiye gönderin.
6. 14 gün sonra **Üretime erişim başvurusu** yapın (inceleme genelde 7 gün sürer).

## 7. Teknik kontrol listesi (tamamlandı)

| Şart | Durum |
|---|---|
| Hedef: Android 16 (API 36) | Tamam |
| AAB biçimi, yükleme anahtarıyla imzalı, bundletool ile doğrulanmış | Tamam (`./build_aab.sh`) |
| 16 KB sayfa boyutu | Gerekmiyor — uygulamada yerel (C/C++) kod yok |
| USE_EXACT_ALARM (yalnızca alarm/takvim uygulamalarına izinli) | Kullanılmıyor; SCHEDULE_EXACT_ALARM var |
| Konum: yalnızca uygulama açıkken, arka plan izni yok, izinden önce bilgilendirme | Tamam |
| Kenardan kenara görünüm, Android 16 geri hareketi | Tamam |
| Gizlilik politikası (uygulama içi + internet) | Tamam |
| Reklam / izleme / hesap | Yok |
| Ses dosyaları | 3 ezan: depo sahibinin verdiği, telifsiz olduğu bildirilen kayıtlar. 3 bildirim sesi (Zil, Üç nota, Damla): uygulama için sıfırdan sentezlendi (`tools/bildirim_sesleri_uret.py`), telif sorunu yok. Esmâ-ül Hüsnâ: yapay zekâ ile üretildi. |
| Dini içerik | Kur'an meali, namaz, abdest, gusül ve 32 farz bilgileri Diyanet İşleri Başkanlığı yayınlarından alındı; kaynak her sayfada yazılı |
| Görseller | Namaz ve abdest resimleri yapay zekâ ile çizildi; sayfalarda ve mağaza açıklamasında belirtildi |
| Reklam SDK'sı / Play Faturalandırma | Yok (izinler arasında BILLING ve AD_ID yok — AAB içinden kontrol edildi) |

## 8. Yayımlamadan önce son kontroller (**Sizin**)

- **Ezan kayıtlarının telifi:** 3 ezan kaydının telifsiz olduğunu siz bildirdiniz; kaynağı ve okuyanı dosyalarda yazmıyor ve ben doğrulayamadım. Kaynağını (indirdiğiniz site/lisans sayfası) saklayın; Google veya hak sahibi sorarsa gösterebilmeniz gerekir.
- **ElevenLabs kullanım hakkı:** Esmâ-ül Hüsnâ seslerini bir uygulamada yayımlamanın aboneliğinize dahil olduğunu ElevenLabs şartlarından kontrol edin.
- **Logo:** Size ait (veya kullanma hakkınız olan) bir görsel mi?
- **E-posta adresi:** Mağaza sayfasında görünecek iletişim adresi.
