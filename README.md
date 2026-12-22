# Namaz Vakitleri

Yaşlıların da rahatça kullanabileceği, **büyük yazılı ve sade** bir namaz vakti uygulaması (Android).
Reklam ve takip yoktur. İnternet yalnızca **Menü → En Yakın Cami** sayfasında kullanılır; geri kalan her şey internetsiz çalışır.

<img src="docs/ekran-goruntuleri/1-ana-ekran.png" width="200"> <img src="docs/ekran-goruntuleri/1b-ana-ekran-gunun-hadisi.png" width="200"> <img src="docs/ekran-goruntuleri/5-ezan-ve-izinler.png" width="200">
<img src="docs/ekran-goruntuleri/7-dini-gunler.png" width="200"> <img src="docs/ekran-goruntuleri/8-dini-gun-detay.png" width="200"> <img src="docs/ekran-goruntuleri/6-kible.png" width="200"> <img src="docs/ekran-goruntuleri/6b-kible-hizali.png" width="200"> <img src="docs/ekran-goruntuleri/9-dualar.png" width="200">

<img src="docs/ekran-goruntuleri/11-menu.png" width="200"> <img src="docs/ekran-goruntuleri/12-zikirmatik.png" width="200"> <img src="docs/ekran-goruntuleri/13-esmaul-husna.png" width="200"> <img src="docs/ekran-goruntuleri/13b-esmaul-husna-detay.png" width="200"> <img src="docs/ekran-goruntuleri/16-en-yakin-cami.png" width="200">
<img src="docs/ekran-goruntuleri/14-renk-temasi.png" width="200"> <img src="docs/ekran-goruntuleri/15a-tema-beyaz-kirmizi.png" width="200"> <img src="docs/ekran-goruntuleri/15b-tema-pudra-yesil.png" width="200"> <img src="docs/ekran-goruntuleri/15d-tema-siyah-beyaz.png" width="200"> <img src="docs/ekran-goruntuleri/15e-tema-siyah-kirmizi.png" width="200">

## 3.3 sürümünde neler değişti?

- **"Bildirim 1" artık "Zil"** (3.1'de "Çan" adıyla vardı, 3.2'de kaldırılmıştı). Aynı ses dosyası, yeni adla geri geldi; böylece
  3 hazır bildirim sesi var: **Zil, Üç nota, Damla.** 3.1'de "Çan" seçiliyse güncellemeden sonra o seçim "Zil" olarak sürer.
- Mağaza açıklaması ve rehber "3 bildirim sesi" diyecek şekilde güncellendi.

## 3.2 sürümünde neler değişti?

- **"Çan" bildirim sesi kaldırıldı;** geriye iki hazır bildirim sesi kaldı (Üç nota, Damla). 3.1'de "Çan" seçiliyse güncellemeden sonra telefonun kendi
  bildirim sesine dönülür. Sesler kalıcı numara taşır (bildirim_2, bildirim_3), bu yüzden eski bildirim kanalları yanlış sesi çalmaz.
- Gizlilik politikasının tarihi güncellendi (içeriği değişmedi). Google Play paketi ve görseller yenilendi.

## 3.1 sürümünde neler değişti?

- **Uygulamanın adı "Namaz Vakitleri" oldu** (eskiden "Kolay Namaz Vakti"): telefonda görünen ad, sayfa başlıkları, mağaza metinleri,
  gizlilik politikası. Dosya adı da `NamazVakitleri-3.1.apk` / `.aab` oldu. (Uygulamanın teknik kimliği `tr.kolay.namazvakti`
  olarak kaldı; değiştirilirse mevcut kurulumlar güncelleme alamaz.)
- **Ezan kayıtları:** Depo sahibinin verdiği 3 ezan (30, 17 ve 17 saniye) geri getirildi; depo sahibi bunların **telifsiz** olduğunu
  bildirdi (dosyalarda kaynak/okuyan bilgisi yok, bu **doğrulanamadı**). Yapay zekâ ile üretilen 3 ezan uygulamadan çıkarıldı
  (arşiv: `docs/ses/yapay-zeka-ezanlar-kullanilmiyor/`).
- **Hazır bildirim sesleri** (ezan istemeyenler için; 3.1'de "Çan, Üç nota, Damla", 3.3'te "Zil, Üç nota, Damla"): Ezan sayfasında "Ezan istemiyorsanız: bildirim sesi"
  bölümünden seçilir; dokununca ses çalar. Üçü de `tools/bildirim_sesleri_uret.py` ile sıfırdan sentezlendi (kayıt/örnek yok), telif sorunu yoktur.
  "Telefonun Kendi Bildirim Sesini Kullan" seçeneği de durur.
- Google Play paketi `dist/NamazVakitleri-3.1.aab`; görseller ve metinler `docs/play/`; rehber `docs/PLAY_HAZIRLIK.md`.

## 3.0 sürümünde neler değişti? (Google Play'e hazır)

- **(3.1'de geri alındı; ezanlar yine depo sahibinin kayıtlarıdır.)** Yeni ezan sesleri: Lisansı belirsiz eski 3 kaydın yerine, depo sahibinin ElevenLabs hesabıyla yapay zekâ ses modeliyle
  üretilen 3 ezan kondu (Ezan 1 "Nabil" 45 sn, Ezan 2 "Ali" 61 sn, Ezan 3 "Sufyan" 49 sn). Standart ezan metni; sabah ezanındaki
  ek cümle yoktur. Bir müezzin kaydı değildir. Dinlemek için: `docs/ses/ezanlar-yapay-zeka-3-ses.mp3`.
  Telaffuz ve makam **dinlenerek doğrulanmadı** (bu ortamda ses dinlenemiyor).
- Esmâ-ül Hüsnâ kartlarında uzun isimler (ör. el-Kuddûs, El-Müheymin) artık ikiye bölünmüyor.
- **Google Play mağaza dosyaları hazır** (`docs/play/`): 512 px simge, 1024×500 tanıtım görseli, 7 ekran görüntüsü (1080×2340),
  kısa/uzun açıklama, sürüm notu ve test daveti mesajı. Adım adım rehber: [`docs/PLAY_HAZIRLIK.md`](docs/PLAY_HAZIRLIK.md).
  Görseller `tools/play_gorselleri_uret.py` ve `PlayScreenshotsTest` ile üretilir.

## 2.9 sürümünde neler değişti?

- **Kıble pusulası kendi kendini düzeltiyor.** Bazı telefonlarda gösterge zamanla kayıyor, uygulamayı kapatıp açınca düzeliyordu.
  - Dönüş sensörünün yönü, manyetik alan sensöründen ayrıca hesaplanan yönle sürekli karşılaştırılır. Telefon sabitken
    3 saniyeden uzun süre 25°'den fazla ayrışırlarsa sensörler kendiliğinden yeniden açılır (uygulamayı kapatıp açmakla aynı etki).
    Bu da düzeltmezse manyetik alan sensörünün yönü gösterilir.
  - Sensör verisi kesilirse (2,5 saniye) sensörler yeniden açılır.
  - Yakında mıknatıs veya metal varsa (manyetik alan olağan dışıysa) uyarı çıkar.
  - Yeni **"↻ Pusulayı Yenile"** düğmesi aynı sıfırlamayı elle yapar.
  - İlk ölçüm gelene kadar seccade soluk görünür ve ok çizilmez (eskiden ok, telefon kuzeye bakıyormuş gibi çiziliyordu).
- Sorunun asıl nedeni gerçek telefonda **doğrulanamadı**; düzeltme, sensör verisini taklit eden testlerle denendi.

## 2.8 sürümünde neler değişti? (Google Play hazırlığı)

- **Android 16 hedefi** (Google Play'in 2026 şartı) ve buna bağlı değişiklikler:
  - Ekran kenardan kenara: içerik, durum çubuğu ve alttaki gezinme çubuğu kadar içeri itilir.
  - Geri hareketi Android 13+ yöntemiyle (menü açıksa kapanır, başka sayfadaysa Ana Sayfa'ya döner).
- **Alarm izni değişti:** Google Play'in yalnızca alarm/takvim uygulamalarına verdiği `USE_EXACT_ALARM` kaldırıldı.
  Ezanın tam vaktinde okunması için **Ezan** sayfasındaki "Tam vaktinde alarm" satırından izin verilmelidir
  (Android 14 ve sonrasında bu izin varsayılan olarak kapalıdır; verilmezse ezan birkaç dakika gecikebilir).
- **Konum bilgilendirmesi:** Konum izni istenmeden önce neden ve nasıl kullanılacağı anlatılır.
  Şehir seçiminde yalnızca **yaklaşık konum** istenir.
- **Gizlilik politikası:** Diğer Ayarlar → **Gizlilik Politikası** ve [`docs/GIZLILIK.md`](docs/GIZLILIK.md).
- Ayarların Google yedeğine alınması kapatıldı (konum bilgisi telefondan çıkmasın diye).
- **Google Play dosyası (AAB):** `./build_aab.sh` → `dist/NamazVakitleri-2.8.aab`. Hazırlık listesi: [`docs/PLAY_HAZIRLIK.md`](docs/PLAY_HAZIRLIK.md).
- Bu değişiklikler **gerçek telefonda denenmedi**; özellikle Android 15/16 telefonlarda ekran kenarları kontrol edilmeli.

## 2.7 sürümünde neler değişti?

- **Kurulum dosyasının adında sürüm yazar:** `NamazVakitleri-2.7.apk`. Her güncellemede ad kendiliğinden değişir
  (ör. bir sonraki `NamazVakitleri-2.8.apk`). `dist/` klasöründe yalnızca en son sürüm durur.
- **Uygulamanın içinde de sürüm yazar:** alttaki **Menü** panelinin en altında ve **Diğer Ayarlar** sayfasının en altında ("Sürüm 2.7").
- 2.6 ile aynı imza anahtarı: 2.6'nın üzerine doğrudan kurulur.

## 2.6 sürümünde neler değişti?

- **Zikirmatik:**
  - Kadran artık **sağdan sola** dolar: "0" sağ altta, hedef sayısı sol altta.
  - Hedefe gelince sayaç **durur**, telefon iki kez uzun **titrer** ve "Saymaya devam edilsin mi?" diye sorar.
    **"Evet, devam et"** denirse sayma kaldığı yerden sürer; kadran yeni tur için boşalır ve ortada "2. tur" yazar.
    Hedefin her katında (33, 66, 99 …) yine durup sorar. **"Hayır, dur"** denirse sayaç durmaya devam eder;
    düğmeye dokununca soru yeniden çıkar. Sıfırla veya − düğmesi kilidi kaldırır.

> **Önemli — imza anahtarı değişti:** Geliştirme ortamı sıfırlandığı için 2.0–2.5'i imzalayan anahtar kayboldu
> (anahtar güvenlik nedeniyle depoya konmamıştı). 2.6 yeni bir anahtarla imzalandı. Bu yüzden telefonda eski bir sürüm
> varsa **önce kaldırın** (simgeye basılı tutun → **Kaldır**), sonra 2.6'yı kurun. Şehir, hedef ve ayarlar yeniden seçilir.
> Yeni anahtar dosyası (`imza.jks`) depo sahibine ayrıca verildi; sonraki güncellemelerde aynı anahtarın kullanılması için saklanmalıdır.

## 2.5 sürümünde neler değişti?

- **Esmâ-ül Hüsnâ artık erkek sesiyle, hazır kayıttan okunuyor.** 99 ismin her biri için ayrı ses kaydı uygulamaya gömüldü
  (`res/raw/esma_01.mp3` … `esma_99.mp3`, toplam yaklaşık 1,2 MB). Telefonda Arapça ses paketi gerekmez; her telefonda aynı ses çıkar.
  - Kayıtlar **yapay zekâ sesidir**: ElevenLabs (`eleven_v3` modeli, "Ashraf - Calm Documentary Narrator" sesi) ile, Arapça
    harekeli metinden üretildi; `tools/esma_ses_bol.py` ile 99 parçaya bölündü. Bir insan okuyucunun kaydı değildir.
  - Telaffuz **dinlenerek doğrulanmadı** (bu ortamda ses dinlenemiyor). Yalnızca şunlar otomatik kontrol edildi: her 11 isimlik
    grup tam 11 parçaya bölündü, 99 dosyanın hepsi geçerli MP3. Tamamını dinlemek için: `docs/ses/esmaul-husna-erkek-sesi-99-isim.mp3`.
  - Bir kayıt açılamazsa telefonun metin okuma sesi (kalın tonda) yedek olarak kullanılır.

## 2.4 sürümünde neler değişti?

Bu sürüm, 2.3 (ilçeler, hazır ezan sesleri, Menü) ile ayrı bir dalda geliştirilen otomatik konum / koyu yeşil / 3B simge
çalışmasını **birleştirir**.

- **Otomatik konum.** Şehir seçme sayfasında **"Konumumu Otomatik Bul ve Takip Et"** düğmesine bir kez basın.
  Bundan sonra uygulamayı her açtığınızda telefon konumuna bakar; başka bir yere gittiyseniz vakitler,
  alarmlar ve Kıble açısı kendiliğinden oraya göre güncellenir (5 km'den az yer değiştirmede bir şey yapılmaz).
  - Başlıkta en yakın **ilçenin** adı yazar ("Çankaya, Ankara"); 30 km içinde ilçe yoksa en yakın il, yurt dışında "Konumum".
    Vakitler tam bulunduğunuz noktaya göre hesaplanır.
  - Konum **yalnızca uygulama ekrandayken** okunur; arka planda konum izni istenmez. Başka şehre gidince uygulamayı
    **bir kez açmanız** gerekir. Konum telefondan dışarı gönderilmez.
  - Listeden elle yer seçerseniz otomatik konum kapanır.
- **Yeni tema: "Koyu Yeşil üzerine Altın"** (ilk kurulumda seçili). Diğer 6 tema **Menü → Renk Teması**'nda durur.
  Karşıtlık ([WCAG 2.1](https://www.w3.org/TR/WCAG21/#contrast-minimum)): yazı/zemin 14,39:1, altın düğme üzerindeki yazı 8,65:1.
- **3 boyutlu görünümlü alt menü simgeleri** (ev, cami, hilal-yıldız, Kâbe, kitap, menü). Hazır resim değil;
  `tools/menu_simgeleri_uret.py` ile kodla çizilir.
- **Esmâ-ül Hüsnâ sesi — erkek sesi:**
  - Uygulama artık gömülü ses kayıtlarını çalabilir (`res/raw/esma_01.mp3` … `esma_99.mp3`). **Kayıtlar henüz eklenmedi:**
    ElevenLabs ile üretim denendi, hesap "ücretsiz kullanım kapatıldı" hatası verdi.
  - Kayıt yokken telefonun Arapça metin okuma sesi kullanılır; telefonda adı "male" olan bir ses varsa o seçilir ve
    ses tonu kalınlaştırılır (0,72). Sonucun telefona göre değiştiği ve **gerçek telefonda dinlenmediği** unutulmamalı.
- **Düzeltilen hatalar:** ezan dosyası açılamazsa vakit sessiz geçiyordu (artık bildirim sesi çalar); açık temalarda
  telefonun alt gezinme çubuğunda beyaz zeminde beyaz düğmeler; konumla bulunan yerde yurt dışında da "TÜRKİYE" yazması;
  otomatik konumda saat dilimi değişince vakitlerin eski dilimde kalması.

<img src="docs/ekran-goruntuleri/1-ana-ekran.png" width="200"> <img src="docs/ekran-goruntuleri/1d-ana-ekran-otomatik-konum.png" width="200"> <img src="docs/ekran-goruntuleri/14-renk-temasi.png" width="200">

## 2.3 sürümünde neler değişti?

- **973 ilçe eklendi.** Şehir seçerken önce ile, sonra ilçeye dokunun (ör. Mersin → Anamur). Arama kutusu ilçe de bulur
  ("kadıköy" yazınca "Kadıköy – İstanbul"). Vakitler ilçenin kendi konumuna göre hesaplanır; örneğin Anamur'da öğle,
  Mersin merkezinden 7 dakika sonradır. "Konumumu Otomatik Bul" da artık en yakın ilçenin adını yazar.
  - İlçe listesi: npm `turkey-neighbourhoods` 4.0.3 (MIT). Koordinatlar: GeoNames (CC BY 4.0, npm `cities.json` 1.1.65).
    858 ilçe GeoNames'teki ilçe merkezinden; 12 ilçe Vikipedi'deki koordinattan (GeoNames'te eksik ya da aynı adlı
    başka bir köye düşenler: ör. Kadıköy, Sincan, Kartal, Derecik); büyükşehirlerin şehir içindeki 39 ilçesi ve
    "Merkez" ilçeleri il merkezinden (il merkezine 10-15 km; vakit farkı 1 dakikanın altında) alındı. 790 ilçe ikinci
    bir GeoNames kopyasıyla karşılaştırıldı (`tools/ilce_koordinat_uret.py`).
- **3 hazır ezan sesi eklendi** (depo sahibinin verdiği kayıtlar: 30, 17 ve 17 saniye). İlk kurulumda **Ezan 1** seçilidir;
  yani ses seçmeseniz de vakit girince ezan okunur. Ezan sayfasından diğerleri, telefondan bir dosya veya telefonun
  bildirim sesi seçilebilir. Bu kayıtların kaynağı, okuyanı, makamı ve lisansı dosyalarda yazmıyor; **doğrulanmadı**.

## 2.2 sürümünde neler değişti?

- **Alt menünün en sağına "Menü" düğmesi** eklendi. Dokununca yukarı doğru bir panel açılır:
  - **En Yakın Cami:** Haritada yakınınızdaki camiler görünür. Bir camiye dokunup **Yol Tarifi**'ne basınca Google Haritalar açılır ve yolu tarif eder.
    Haritanın altında en yakın 10 caminin mesafeli listesi de vardır. Cami bilgileri OpenStreetMap'ten gelir.
  - **Esmâ-ül Hüsnâ:** Allah'ın 99 ismi, koyu zemin üzerinde 3 sütunlu kartlarda: altın renkli Arapça isim (açık lisanslı
    Aref Ruqaa hat yazı tipi) ve altında okunuşu. Bir isme dokununca büyük pencerede anlamı açılır ve Arapçası seslendirilir
    (‹ › ile önceki/sonraki isim). Sağ alttaki ▶ 99 ismi sırayla okur, sol alttaki **Tesbih** Zikirmatik'i açar.
  - **Zikirmatik:** Ortada büyük bir düğme; etrafında soldan başlayıp üstten dönerek hedefe doğru dolan bir kadran, kadranın sonunda hedef sayı.
    Sağ üstte hedef (dokunup rakam girilir), sol altta **−** ve **+**, sağ altta **Sıfırla** (önce sorar). Hedefe ulaşınca telefon titrer.
    Sayı uygulama kapansa da kaybolmaz; zikir çekerken ekran kararmaz.
  - **Renk Teması:** Beyaz üzerine Kırmızı, Pudra üzerine Yeşil, Pudra üzerine Turkuaz, Siyah üzerine Beyaz, Siyah üzerine Kırmızı
    (ve eski Krem üzerine Turkuaz). Yazı/zemin karşıtlığı her temada WCAG 2.1 ölçüsüyle kontrol edildi.
- **Hicri tarih artık Diyanet takvimine göre.** Diyanet'in ay başı ölçütü (gün batımında Ay'ın yüksekliği en az 5°, Güneş-Ay açısı en az 8°,
  yeryüzünün herhangi bir yerinde; 2016'dan beri Amerika anakarası istisnası) ile 2025-2032 tablosu hesaplandı. Diyanet'in yayımladığı
  38 ay başının 37'si hesapla aynı çıktı; farklı olan tek ay (1 Ramazan 1447) sınırda bir durumdur. Tabloda Diyanet'in yayımladığı tarihler
  her zaman aynen kullanılır (`tools/hicri_takvim_uret.py`).
- **Dini günler 2030 sonuna kadar uzatıldı** (son kayıt: 26 Aralık 2030, Ramazan başlangıcı). 2029 ve 2030 tarihleri Diyanet'in
  listelerinden alındı; her tarihin haftanın günü Diyanet'in yazdığıyla, Hicri günü de takvim tablosuyla otomatik test edildi.
- **Ezan sesi iyileştirmeleri:** ekran kapalıyken sesin kesilmemesi için işlemci uyanık tutulur, ezan süresince çalan müzik susar,
  "tam vaktinde alarm" izni verildiği anda alarm yeniden kurulur. Uygulamaya hazır ezan sesi eklenebilmesi için altyapı kuruldu (aşağıya bakın).
- Seslendirmede isimlerin sonundaki şedde korunur ("El-Aliyy", "El-Hakk" doğru okunur).

## 2.1 sürümünde neler değişti?

- **Renkler turkuaz oldu.** Ana renk `#11979A`, yazılar ve ince ayrıntılar için koyu turkuaz `#0A7275`.
  Örnek görseldeki açık turkuaz (`#1FB5B7`) üzerinde beyaz yazının karşıtlığı 2,51:1'dir. Bu oran, [WCAG 2.1](https://www.w3.org/TR/WCAG21/#contrast-minimum)
  okunabilirlik kuralının büyük yazılar için istediği 3:1'in altında kalır. Bu yüzden biraz daha koyu bir turkuaz seçildi
  (beyaz yazıyla 3,55:1; koyu turkuaz yazı, beyaz zeminde 5,71:1).
- **Başlıklar yenilendi.** Her sayfanın üstünde solda bir **cami simgesi**, küçük harfle üst başlık (ör. TÜRKİYE),
  altında büyük başlık (ör. ANKARA) var. Ana sayfada sağda **Değiştir** (şehir), dini gün sayfasında **Geri** düğmesi bulunuyor.
- **Ana sayfa ekrana sığıyor.** Vakit satırları ekranın boyuna göre kendini ayarlıyor, 6 vaktin hepsi kaydırmadan görünüyor
  (küçük ekranlı telefon için de test edildi). Sayacın altındaki "saat : dakika : saniye" yazısı kaldırıldı.
- **Kıble pusulası düzeltildi ve yeniden çizildi:**
  - Telefon eğik veya dik tutulduğunda yönün şaşması düzeltildi.
  - Jiroskopu olmayan telefonlarda da çalışıyor.
  - Ekran yan dönünce oluşan kayma giderildi.
  - Pusula ayarı bozuksa uyarı ayrı bir satırda gösteriliyor, yön bilgisini kapatmıyor.
  - Yeni görünüm: çentikli halka, K-D-G-B harfleri, desenli seccade, üstünde Kâbe ve beyaz ok.
    Doğru yöne dönünce "✓ Kıble yönündesiniz." yazıyor.
- **Uygulama simgesi** depo sahibinin verdiği hilal ve cami logosuyla değiştirildi.

## Telefona kurulum (adım adım)

1. Telefonunuzdan bu sayfadaki **`dist`** klasörüne, oradaki **`NamazVakitleri-<sürüm>.apk`** dosyasına (ör. `NamazVakitleri-2.7.apk`) dokunun, sonra **İndir** (Download) düğmesine basın.
2. İndirme bitince bildirime veya **Dosyalarım → İndirilenler** içindeki `NamazVakitleri-<sürüm>.apk` dosyasına dokunun.
3. Telefon "Bilinmeyen uygulamalar" uyarısı verirse **Ayarlar**'a dokunun, **"Bu kaynağa izin ver"** seçeneğini açın, geri dönün.
4. **Yükle**'ye basın. Google Play Protect uyarı verirse **"Yine de yükle"** deyin (uygulama Google Play'den gelmediği için bu uyarı normaldir).
5. Uygulamayı açın, şehrinizi seçin. Bildirim izni sorulursa **İzin ver** deyin.

> **2.4 / 2.5 hangi sürümün üzerine kurulur?** 2.4 ve 2.5; 2.0 ve 2.1 ile **aynı** anahtarla imzalandı; onların üzerine doğrudan kurulur.
> 2.2 ve 2.3 ise başka bir oturumda **farklı bir anahtarla** imzalanmıştı (o anahtar depoda yok). Telefonda 2.2 veya 2.3
> kuruluysa önce kaldırmanız gerekir (uygulama simgesine basılı tutun → **Kaldır**); şehir ve ayarlar yeniden seçilir.
>
> **(Eski not) 2.1 veya daha eski bir sürüm kuruluysa:** 2.2 farklı bir imza anahtarıyla imzalandı (önceki anahtar geliştirme ortamında kalmıştı,
> depoya bilerek konmamıştı). Telefon "uygulama yüklenmedi" derse önce eski Namaz Vakitleri'yi kaldırın
> (uygulama simgesine basılı tutun → **Kaldır**), sonra yeniden yükleyin. Şehir ve ayarlarınızı yeniden seçmeniz gerekir.
>
> **1.0 sürümü kuruluysa:** Bu sürüm farklı bir imza anahtarıyla imzalandı. Telefon "uygulama yüklenmedi"
> derse önce eski Namaz Vakitleri'yi kaldırın (uygulama simgesine basılı tutun → **Kaldır**), sonra yeniden yükleyin.
> Şehir ve ayarlarınızı yeniden seçmeniz gerekir.

**Gereken:** Android 7.0 veya daha yeni bir telefon.

APK dosyasının SHA-256 özeti (dosyanın bozulmadığını kontrol etmek isteyenler için):
`d9f9854f6354ebce63a2113807c7ec96708633ab422c8bcfdb4cfd087bab176e`

## Neler var?

Ekranın en altında 6 büyük menü düğmesi vardır:

| Düğme | Ne yapar? |
|---|---|
| **Ana Sayfa** | Sıradaki vakte kalan süre büyük yazıyla sayılır (ör. `00:39:00` = saat:dakika:saniye). Altında bugünün 6 vakti (İmsak, Güneş, Öğle, İkindi, Akşam, Yatsı). Sayfayı **aşağı kaydırınca** her gün değişen **"Günün Hadisi"** çıkar. |
| **Ezan** | Her vakit için ezanı **açıp kapatma**, ezan ses dosyası seçme ve deneme, vakitten önce hatırlatma ve ezanın zamanında okunması için gereken **izinlerin durumu** (turkuaz ✔ / kırmızı ✖ ve düzeltme düğmesi). Yazı boyutu ve dakika düzeltmesi de buradan açılır. |
| **Dini Günler** | Yaklaşan dini gün ve geceler tarih sırasıyla, "kaç gün kaldı" bilgisiyle. Birine dokununca **bilgi sayfası** açılır (ne olduğu, ilgili ayet ve hadisler, kaynakları). |
| **Kıble** | Pusula halkasının ortasında Kâbe yönüne dönen desenli bir **seccade**, üstünde Kâbe ve beyaz ok. Ok, en üstteki turkuaz üçgenle aynı hizaya gelince "✓ Kıble yönündesiniz." yazar; değilse "Sağa/Sola doğru dönün (… °)" diye yol gösterir. Pusula ayarı bozuksa telefonu havada 8 çizer gibi sallamanızı söyler. |
| **Menü** (en sağda) | Yukarı doğru açılan panel: **En Yakın Cami** (harita + Google Haritalar yol tarifi), **Esmâ-ül Hüsnâ** (99 isim, Arapça seslendirme), **Zikirmatik**, **Renk Teması**. |
| **Dualar** | Namazda okunan dualar sırayla, **en başta Fâtiha Sûresi**. Her biri için: **adı, Arapça yazılışı, Türkçe okunuşu, Türkçe anlamı**, nerede okunduğu ve kaynağı. Vitir (Kunut) duaları, kısa sûreler (Fîl'den Nâs'a) ve namazdan sonra okunanlar da vardır. |

Ayrıca: ana ekran bileşeni (widget), telefon yeniden açılınca alarmların kendiliğinden kurulması, 3 yazı boyutu, her vakit için −30…+30 dakika düzeltme.

## Ezan sesi nasıl seçilir?

Uygulamada **3 hazır ezan sesi** vardır (2.3 sürümü); ilk kurulumda Ezan 1 seçilidir. Aşağıdaki not, 2.2 sürümündeki araştırmadır.

Telifsiz (özgür lisanslı) ezan kaydı arandı. Bulunanlar (Wikimedia Commons):
[Beautiful adhan.ogg](https://commons.wikimedia.org/wiki/File:Beautiful_adhan.ogg) (arama sonucuna göre CC0, 2 dk 34 sn) ve
[Azan.ogg](https://commons.wikimedia.org/wiki/File:Azan.ogg) (CC BY-SA 4.0, 3 dk 3 sn). Bu iki kaydın **makamı belirtilmemiş**;
Türk makamlarıyla (Saba, Uşşak, Hicaz, Segâh, Rast) okunmuş ve lisansı açıkça telifsiz olan bir kayıt **bulunamadı**.
Geliştirme ortamından Wikimedia'ya erişim engelli olduğu için dosyalar indirilemedi ve dinlenemedi; lisanslar yalnızca arama sonuçlarından görüldü.
Uygun lisanslı bir kayıt `app/src/main/res/raw/` klasörüne konup `Ezanlar.java`'ya bir satır eklenirse Ezan sayfasında "hazır ezan" düğmesi olarak çıkar.

Telefonunuzda bir ezan ses dosyası (ör. MP3) varsa:

1. Alttaki **Ezan** düğmesine dokunun.
2. **Ezan Ses Dosyası Seç**'e dokunun ve dosyanızı seçin.
3. **▶ Ezanı Dene** ile dinleyin; **■ Durdur** ile susturun.
4. Vakit girince ezan, telefonun **ALARM ses seviyesinde** çalar. Bildirimdeki **Durdur** ile susturabilirsiniz; en fazla 10 dakika çalar.
5. Telefon sessiz/titreşimdeyken ezan **okunmaz** (isterseniz "Telefon sessizdeyken ezan: OKUNUR" yapabilirsiniz). Telefonla konuşurken ezan okunmaz, yalnızca bildirim gelir.

## İçerik nereden geldi, ne kadar doğrulandı?

| İçerik | Kaynak | Doğrulama |
|---|---|---|
| **Günün Hadisi** (54 hadis) | Yalnızca **Buhârî** ve **Müslim**'in Sahîh'leri. Numaralar Fuad Abdülbâkî numaralandırmasıdır. | Her hadisin numarası ve konusu, sunnah.com verisini içeren açık kaynak `hadith` paketindeki (npm, MIT) Arapça asıl ve İngilizce çeviriyle karşılaştırıldı: **54/54 bulundu, hepsi "sahih"** (`tools/hadis_dogrula.py`). Türkçe metinler Arapça asıldan çevrildi; resmî bir Türkçe çeviriden alınmadı. |
| **Fâtiha, kısa sûreler, Rabbenâ duaları, Âyete'l-Kürsî** | Arapça: QuranEnc.com Medine Mushafı metni. Meal: QuranEnc Türkçe çevirisi (npm `quran-cloud` paketi, CC BY 4.0). | Metinler veriden otomatik alındı (`tools/kuran_metni_uret.py`), elle yazılmadı. Mealde yalnızca noktalama eklendi. Diyanet meali **değildir**. |
| **Sübhâneke, Ettehiyyâtü, Salli-Bârik, rükû/secde tesbihleri, selam, Ente's-selâm** | Arapçası, yanında yazan hadisin (Buhârî 831, 3370, 3228; Müslim 591, 772; Tirmizî 243, 261; Ebû Dâvûd 996) Arapça metninden **birebir** alındı. | Okunuş ve anlamlar Türkiye'de yaygın biçimle yazıldı; Diyanet'in resmî metniyle harf harf karşılaştırma **yapılamadı** (Diyanet sitesine bu ortamdan erişilemedi). |
| **Kunut duaları** | Hanefî mezhebinde okunan metin. | Benzer bir metin Hısnü'l-Müslim'de (118) var; Buhârî ve Müslim'de **yoktur**. Uygulamada da böyle yazıyor. |
| **Dini gün tarihleri** (Aralık 2026 – Aralık 2030) | Diyanet İşleri Başkanlığı'nın dini günler listeleri: vakithesaplama.diyanet.gov.tr `icerik.php?icerik=` 153 (2026), 154 (2027), 185 (2028), 186 (2029), 187 (2030). | Resmî sayfalar bu ortamdan doğrudan açılamadı; tarihler **arama motorunun bu sayfalardan gösterdiği satırlardan** alındı. Diyanet'in yazdığı haftanın günleri takvimle birebir tuttu; her Hicri tarih, Hicri takvim tablosuyla otomatik testte karşılaştırıldı. **Kısmen doğrulandı** (resmî sayfa elle açılıp satır satır okunmadı). |
| **Hicri tarih** (ana ekran) | Diyanet'in ay başı ölçütüyle hesaplanan tablo (2025-2032) + Diyanet'in yayımladığı 38 ay başı. Ölçüt: vakithesaplama.diyanet.gov.tr (icerik=101) ve Din İşleri Yüksek Kurulu'nun 18 Şubat 2026 tarihli Ramazan açıklaması. | Hesap, Diyanet'in yayımladığı 38 ay başının 37'sini doğru buldu. Listelerde geçmeyen aylar (Safer, Rebiülahir, Cemaziyelevvel, Cemaziyelahir, Zilkade) **hesaptır**, Diyanet'ten 1 gün farklı olabilir. 2032 sonrası Ümmü'l-Kurâ'ya göre "yaklaşık" yazılır. |
| **Esmâ-ül Hüsnâ** | Arapça isimler ve sırası: Tirmizî, Daavât, 3507 hadisinin Arapça metninden programla alındı (`tools/esma_uret.py`, npm `hadith` verisi). | Arapça: 99/99 isim hadis metninden aynen. Türkçe okunuş ve anlamlar yaygın kullanıma göre kısa yazıldı; resmî bir Diyanet metniyle **karşılaştırılmadı**. Seslendirme telefonun Arapça metin okuma motoruyla yapılır; telaffuz telefona göre değişir ve **gerçek telefonda dinlenmedi**. |
| **Camiler** (En Yakın Cami) | OpenStreetMap (© katkıda bulunanlar, ODbL) — Overpass API ile canlı sorgu; harita: Leaflet 1.9.4 (BSD-2). | OSM'ye girilmemiş camiler görünmez. Bu ortamdan OSM sunucularına erişim engelli olduğu için **canlı sorgu denenemedi**; cevabın işlenmesi örnek veriyle, harita sayfası tarayıcıda test edildi. |
| **Namaz vakitleri** | Telefonda astronomik hesap (`PrayerCalc.java`), açık kaynak [adhan](https://github.com/batoulapps/adhan-js) (MIT) kütüphanesinin "Turkey" yöntemiyle aynı ayarlar. | 81 il × 26 tarih adhan ile karşılaştırıldı, en büyük fark 1 dakika. Diyanet'in resmî takvimiyle karşılaştırma **yapılamadı**. |

## Bilinen sınırlamalar

- Hazır ezan kayıtları kısadır (17-30 saniye) ve lisansları doğrulanmamıştır.
- **Google Play'e yüklenecekse:** uygulama "tam vaktinde alarm" için `USE_EXACT_ALARM` iznini kullanır. Google Play bu izni yalnızca ana işi
  alarm/takvim olan uygulamalara verir; namaz vakti uygulaması için kabul edilip edilmeyeceği **belli değildir**. Play'e yüklemeden önce
  `AndroidManifest.xml`'den `USE_EXACT_ALARM` satırını silip `SCHEDULE_EXACT_ALARM` satırındaki `maxSdkVersion` kısmını kaldırın; uygulama
  bu durumda kullanıcıdan izni Ezan sayfasındaki "İzin Ver" düğmesiyle ister (Android 14'te bu izin varsayılan olarak kapalıdır).
  APK'yı kendiniz kuruyorsanız bir şey yapmanız gerekmez.
- En Yakın Cami sayfası internet ve (isterseniz) konum ister. Konum izni verilmezse seçili şehrin merkezine göre arar.
- İl merkezi seçilirse vakitler il merkezine göredir; ilçede yaşıyorsanız ilçenizi seçin. Büyükşehirlerin şehir içindeki
  ilçeleri il merkezinin koordinatını kullanır (fark 1 dakikanın altında).
- Android 12 ve üzerinde, telefon pil tasarrufundayken sistem, seçtiğiniz ezan sesinin arka planda başlatılmasına izin vermeyebilir.
  Bu durumda uygulama otomatik olarak bildirim sesine geçer. Bunun hangi telefonlarda ve ne sıklıkla olduğunu **doğrulayamadım**;
  Ezan sayfasındaki **Pil tasarrufu** satırından kısıtlamayı kaldırmanız önerilir.
- Bazı telefonlarda (özellikle Xiaomi, Huawei, Samsung) pil tasarrufu bildirimleri geciktirebilir.
- Uygulama "Zorla durdur" yapılırsa ezan ve bildirimler, uygulama tekrar açılana kadar gelmez (Android kuralı).
- Hicri tarihte Diyanet'in yayımlamadığı aylar hesaptır; nadiren 1 gün farklı olabilir.
- Dini gün listesi 2030 sonuna kadardır.
- Bu sürüm **gerçek bir telefonda denenmedi**: ezanın çalması, ana ekran bileşeni, pusula, harita ve seslendirme yalnızca otomatik testlerle
  (Robolectric) ve tarayıcıda denendi.
- Kıble pusulası telefonun manyetik sensörüyle çalışır. Hesap otomatik testlerde (düz, eğik, dik, yan tutuş ve jiroskopsuz telefon)
  doğrulandı, ancak **gerçek bir telefonda denenmedi**. Metal eşyalar, mıknatıslı kılıflar ve hoparlörler pusulayı şaşırtabilir.
- APK, bu depodaki kodla geliştirme ortamında üretilen bir anahtarla imzalanmıştır. Sonraki sürümler farklı anahtarla imzalanırsa
  güncellemeden önce eski uygulamayı kaldırmanız gerekir.

## Geliştiriciler için

```bash
# Araçlar (Ubuntu 24.04): sudo apt install aapt dalvik-exchange zipalign apksigner default-jdk
# android.jar yerine Robolectric'in Android 14 çerçeve jar'ı da kullanılabilir (Maven Central):
#   https://repo1.maven.org/maven2/org/robolectric/android-all/14-robolectric-10818077/
ANDROID_JAR=/yol/android-all-14-robolectric-10818077.jar ./build.sh     # → build/NamazVakitleri-<sürüm>.apk ve dist/ klasörüne kopyası

# Otomatik testler (telefon gerekmez, Robolectric ile; 107 test, ekran görüntülerini de üretir):
ANDROID_JAR=... AXT_SHIM_JAR=... ./test.sh
# Esmâ-ül Hüsnâ yazı tipi: npm @expo-google-fonts/aref-ruqaa 0.4.1 → assets/fonts (SIL OFL 1.1)
```

- `app/src/main` — uygulama kaynak kodu (saf Java, dış kütüphane yok).
  - `MainActivity` alt menü ve sayfaları yönetir: `HomePage`, `AdhanPage`, `DaysPage`, `QiblaPage`, `DuasPage`;
    Menü paneli: `CamiPage` (harita: `assets/harita`, Leaflet 1.9.4), `EsmaPage`, `ZikirPage` + `ZikirView`, `TemaPage`.
  - Renk temaları: `res/values/styles.xml` + `attrs.xml`, seçim `Tema.java`.
  - Hicri takvim: `HicriTablo.java` (otomatik üretilir), `Times.hijriDiyanet`.
  - İçerik: `Hadisler.java`, `Dualar.java`, `KuranMetni.java` (otomatik üretilir), `DiniGunler.java`.
  - Ezan: `AlarmScheduler` (kesin alarm) → `AlarmReceiver` → `AdhanService` (ön plan medya servisi) veya `Notifier`.
- `build_aab.sh` — Google Play için AAB üretir (aapt2 + bundletool; bundletool `tools/aab` ile Google Maven'den indirilir).
- `tools/bildirim_sesleri_uret.py` — 9 bildirim sesini ve tesbih boncuğu sesini sıfırdan sentezler (numpy + ffmpeg).
- `tools/play_gorselleri_uret.py` — Google Play mağaza görsellerini (`docs/play/`) hazırlar.
- `tools/esma_ses_bol.py` — Esmâ-ül Hüsnâ grup kayıtlarını 99 ayrı ses dosyasına böler (ffmpeg gerekir).
- `tools/menu_simgeleri_uret.py` — alt menünün 3 boyutlu görünümlü simgelerini kodla çizer (Python + Pillow + numpy).
- `tools/robotest` — otomatik testler; ekran görüntülerini `docs/ekran-goruntuleri` içine yazar.
- `tools/hadis_dogrula.py` — Günün Hadisi listesini hadis veritabanıyla karşılaştırır (Ekim 2026'da yeniden çalıştırıldı: 54/54, 0 hata).
- `tools/hicri_takvim_uret.py` — `HicriTablo.java`'yı Diyanet ölçütüyle üretir, Diyanet'in yayımladığı ay başlarıyla karşılaştırır.
- `tools/ilce_koordinat_uret.py` — `Ilceler.java`'yı (973 ilçe ve koordinatları) üretir.
- `tools/esma_uret.py` — `Esma.java`'yı Tirmizî 3507'nin Arapça metninden üretir.
- `tools/kuran_metni_uret.py` — `KuranMetni.java` dosyasını Kur'an verisinden üretir.
- `tools/seccade_uret.py` — Kıble sayfasındaki seccade ve Kâbe resimlerini (`res/drawable-nodpi`) kodla çizer (Python + Pillow).
- `tools/simge_uret.py` — uygulama simgelerini (`res/mipmap-*`) `docs/logo/uygulama-logosu-kaynak.jpg` dosyasındaki logodan üretir.
- `tools/referans_uret.js` — adhan kütüphanesinden vakit karşılaştırma verisi üretir.
- `tools/ekran_vakit_karsilastir.js` — Ezan Vakti Pro tanıtım görselindeki vakitleri adhan yöntemleriyle karşılaştırır.
- `tools/axt-shim` — Google Maven'e erişilemeyen ortamda Robolectric için `androidx.test` monitor kütüphanesini kaynak koddan derler
  (kaynak: github.com/android/android-test, etiket `axt_08_14_2024`; derlenen jar'a `ExposedInstrumentationApi.class` elle eklenir).
- `RAPOR.md` — rakip uygulamaların (Ezan Vakti Pro, Namaz Vakitleri) analiz raporu (2. sürüm).
