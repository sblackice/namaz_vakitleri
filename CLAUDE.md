# Proje notları (Namaz Vakitleri)

## Sürüm kuralı (kullanıcının isteği)
- Kullanıcıya verilen HER güncellemede (deneme APK'si dahil) `app/src/main/AndroidManifest.xml`
  içindeki `versionName` 0.1 artar ve `versionCode` 1 artar. Örnek: 3.7 / 17 → 3.8 / 18.
- Deneme APK'lerine "-test" eki eklenmez; telefona kurulan sürüm adı menüde "Sürüm X.Y" olarak görünür.
- Sürüm hiçbir zaman geri alınmaz (Android düşük sürüm koduyla güncellemeyi reddeder).

## İmza kuralı
- Kullanıcının telefonuna verilen deneme APK'leri her zaman aynı deneme anahtarıyla imzalanır
  (oturumdaki GECICI-imza-test.jks, takma ad `kolay`, SHA-256 fb89106503...495e40).
  Farklı anahtarla imzalanmış APK, telefonda "paket çakışıyor" hatası verir.
- Play'e yüklenecek AAB yükleme anahtarıyla (`keystore/yukleme.jks`, git'e girmez) imzalanır.
- `keystore/` klasörü ve şifresi asla commit edilmez, yazdırılmaz.
