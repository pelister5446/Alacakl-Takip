# Alacaklarım

Arkadaşlarının sana olan borçlarını, yaptıkları ödemeleri ve düğünlerde taktığın takıları takip eden kişisel bir Android uygulaması. İnternet kullanmaz, bütün veriler telefonunda durur.

## Tasarım

Koyu gece mavisi bir zemin üzerinde canlı vurgu renkleri kullanılıyor:
- **Altın sarısı:** borçlar ve Alacaklar sekmesi
- **Nane yeşili:** ödemeler ve ödeme grafiği
- **Pembe → mor:** takılar

Her para birimi ve altın türünün kendi renkli rozeti var (₺ mor, $ yeşil, € mavi, altınlar sarı). Her kişiye adına göre sabit, gradyanlı bir avatar rengi veriliyor. Ekranların üstünde süslemeli, gradyanlı büyük bölümler var.

## Neler var

- **Alacaklar sekmesi:** En üstte toplam alacağın cins cins görünür (TL, dolar, euro, gram altın, çeyrek, yarım, tam, cumhuriyet, 22 ayar bilezik). Altında kişiler listelenir. Borcu olanlar en üstte durur ve her kişinin yanında son ödemesinin ne zaman olduğu yazar.
- **Kişi ekranı:** Kalan borç, **+ Borç / + Ödeme / + Takı** butonları ve tüm geçmiş bu ekranda. Ödeme düzeni kartında şunları görürsün:
  - kaç kez ödeme yaptığı, son ödemenin tarihi ve kaç gün önce olduğu
  - ortalama kaç günde bir ödediği
  - son 12 ayın hangilerinde ödeme yaptığı
  - son ödemenin üzerinden ortalama aralığın 1,5 katından fazla zaman geçtiyse kırmızı bir uyarı
- **Takılar sekmesi:** Taktığın takılar etkinliğe göre gruplanır ("Ahmet'in düğünü" gibi) ve en üstte toplamları görünür. Takılar borç toplamına **eklenmez**.
- **Kayıt ekleme:** Kişinin adını yazman yeterli. Kişi daha önce yoksa otomatik oluşturulur, varsa öneri olarak çıkar. Miktarı `1.500,50` ya da `2,5` gibi yazabilirsin.
- **Yedek:** Sağ üstteki ⋮ menüsünden **Yedeği dışa aktar** ile bir JSON dosyası alırsın (Drive'a ya da başka bir yere kaydedebilirsin). **Yedekten geri yükle** ile bu dosyayı geri alırsın. Uygulamayı silersen veriler de silinir, o yüzden ara ara yedek al.

## Telefona kurulum

1. Bilgisayara [Android Studio](https://developer.android.com/studio) kur.
2. Android Studio'da **Open** deyip bu `Alacaklarim` klasörünü seç. İlk açılışta Gradle gerekenleri indirir, bu birkaç dakika sürebilir.
3. Telefonda **Ayarlar → Telefon hakkında → Yazılım bilgileri → Yapım numarası**'na 7 kez dokunarak geliştirici seçeneklerini aç. Sonra **Geliştirici seçenekleri → USB hata ayıklama**'yı aç.
4. Telefonu USB ile bağla, Android Studio'nun üst kısmında telefonunu seç ve yeşil ▶ (Run) butonuna bas. Uygulama telefona kurulup açılır.

Kablo kullanmak istemezsen: **Build → Build App Bundle(s) / APK(s) → Build APK(s)** ile `app/build/outputs/apk/debug/app-debug.apk` dosyası oluşur. Bu dosyayı telefona atıp açarak kurabilirsin. Telefon "bilinmeyen kaynaklar" için izin isteyecektir.

## Android Studio kurmadan APK almak (GitHub ile)

1. [github.com](https://github.com)'da ücretsiz hesap aç ve **New repository** ile yeni bir depo oluştur (Private seçebilirsin).
2. Depo sayfasında **uploading an existing file** bağlantısına tıkla. Zip'ten çıkan `Alacaklarim` klasörünün **içindekileri** (gizli `.github` klasörü dahil) sürükleyip bırak ve **Commit changes** de.
   - `.github` klasörü sürüklemede görünmezse: **Add file → Create new file** de, ad kısmına `.github/workflows/apk.yml` yaz ve bu dosyanın içeriğini yapıştır.
3. Üstteki **Actions** sekmesine gir. "APK oluştur" işi kendiliğinden başlar ve 5-10 dakika sürer.
4. İş yeşil tik alınca işin içine gir. En alttaki **Artifacts** bölümünden **Alacaklarim-apk**'yı indir. İnen zip'in içinde `app-debug.apk` var.
5. APK'yı telefona at ve aç. "Bilinmeyen kaynaklardan yükleme" izni isterse ver.

## Notlar

- Bir kişi dolar borcunu TL ile öderse, uygulama kur çevirmediği için TL'de "fazla ödeme" (eksi bakiye) görünür. Böyle durumlarda ödemeyi borcun cinsinden (ör. dolar) girmek daha doğru sonuç verir.
- Kod `app/src/main/java/com/kisisel/alacaklar/` klasöründe: `Store.kt` veriyi tutar, `*Screen.kt` dosyaları ekranlardır.
