# Rakip analizi: Ezan Vakti Pro ve bizim Namaz Vakitleri

Tarih: 20 Aralık 2026

## Bu analiz neye dayanıyor

Sadece herkese açık kaynaklara baktım. Uygulamanın kodunu açmadım, APK'sını da indirmedim. Bunun iki nedeni var: telif hakkı ve güvenlik. Korsan APK siteleri güvenilir değil.

Kaynaklar:

- Google Play sayfası: https://play.google.com/store/apps/details?id=com.mobilexsoft.ezanvakti&hl=tr
- Play'deki veri güvenliği bölümü: https://play.google.com/store/apps/datasafety?id=com.mobilexsoft.ezanvakti&hl=tr
- Geliştiricinin izin açıklama sayfası: https://www.ezanvaktipro.com/izinler-hakkinda/

**Bilinmeyenler.** Ezan Vakti Pro'nun cami verisini nereden aldığını bilmiyoruz; Google, OpenStreetMap ya da kendi listeleri olabilir. Arama yarıçapını ve iç hesaplarını da bilmiyoruz. Bu bilgiler hiçbir açık kaynakta yazmıyor.

## Kaynaklarda yazanlar

| Konu | Ezan Vakti Pro | Bizim uygulama |
|---|---|---|
| Reklam | Var ("Reklam içerir") | **Yok** |
| Uygulama içi satın alma | Var | **Yok** |
| Konum verisi | Veri güvenliği bölümüne göre "tam konum" başka şirketlerle **paylaşılabiliyor** | Geliştiriciye hiçbir şey gönderilmiyor; cami araması için sadece OpenStreetMap sunucularına gidiyor |
| İstenen izinler | İzin sayfasında kişiler, takvim, kamera, mikrofon, telefon kimliği, diğer uygulamaların üzerinde gösterme ve daha fazlası sayılıyor | Konum, bildirim, tam vaktinde alarm, titreşim ve internet |
| Puan | 4,56; yaklaşık 1,44 milyon oy | Henüz yayında değil |

Her iki uygulamada da olan özellikler: namaz vakitleri, ezan, Kıble pusulası, Kur'an, Esmâ-ül Hüsnâ, Zikirmatik, Ramazan imsakiyesi, dini günler, widget ve en yakın cami (harita ve yol tarifi).

Sadece onlarda olanlar (açıklamalarına göre):

- Kur'an sesi: hafızlar, oklu takip, tecvid renkleri
- Kütüphane: kitaplar, Cevşen, Aşr-ı Şerif
- Online hatim, Dua Kardeşliği
- Multimedya: duvar kağıdı, zil sesi, tebrik kartı
- "Namazdayım": aramayı reddeder, otomatik SMS atar
- Vakit girince telefonu sessize alma
- Hatırlatmalar: sahur, pazartesi-perşembe orucu, Cuma
- Hava durumu, online Kâbe yayını, akıllı saat
- **Kaza takibi** ve **zekât hesaplayıcı**

## Bu sürümde eklenenler (3.4)

1. **Kaza Namazı Takibi.** Altı ayrı sayaç var: beş vakit ve vitir. Toplu ekleme ve sıfırlama da yapılabiliyor. Sayılar yalnızca telefonda saklanıyor.
2. **Zekât Hesaplama.** Diyanet ölçüsü kullanılıyor: nisap 80,18 gram altın, oran kırkta bir (%2,5). Kaynak: Diyanet Zekât broşürü, https://webdosya.diyanet.gov.tr/ramazan/UserFiles/00000000-0000-0000-0000-000000000000/2017/5/26/0de9ef51-1b0a-4602-bfda-ef68727b299b.pdf
3. **En Yakın Cami geliştirmeleri:**
   - Yürüme süresi tahmini. Saatte 5 km yürüme hızı alınıyor; kuş uçuşu mesafeye yolların dolambaçlı olması için %25 ekleniyor. Bu bir tahmindir.
   - Arama alanı seçilebiliyor: 1, 3, 5, 10 veya 25 km. Seçilen alanda az cami çıkarsa arama 10 km'ye genişliyor.
   - Son bulunan liste telefonda saklanıyor. İnternet yokken bu liste, şu anki konuma göre yeniden sıralanıp gösteriliyor.
   - Sayfa açık kalırsa liste kendini yeniliyor. Konuma dakikada en fazla bir kez bakılıyor ve 500 m yer değiştirince arama tekrarlanıyor. Arka planda konum okunmuyor.
   - "Eksik Cami Bildir" düğmesi eklendi. Düğme, OpenStreetMap'te bu konum için not yazma sayfasını açıyor.
   - Listede gösterilen cami sayısı 10'dan 15'e çıktı.

## Bilerek eklemediklerimiz

- **Aramayı reddetme ve SMS:** telefon ve SMS izinleri gerekiyor. Google Play bu izinlere sıkı kurallar koyuyor. Gizlilik açısından da riskli.
- **Telefonu otomatik sessize alma:** "Rahatsız Etmeyin" erişimi gerekiyor. İleride isteğe bağlı bir özellik olarak düşünülebilir.
- **Kur'an sesi ve hafızlar:** ses dosyalarının telif ve lisans durumu ayrıca araştırılmalı. Dosyalar uygulamanın boyutunu da çok büyütür.
- **Online hatim, Dua Kardeşliği:** bir sunucu ve kullanıcı hesabı gerektiriyor. Bizim "veri toplamayan uygulama" ilkemize uymuyor.
- **Reklam ve satın alma:** sizin kararınızla yok.
