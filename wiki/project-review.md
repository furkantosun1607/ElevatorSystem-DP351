# Proje tamamlanma incelemesi — 8 Aralık 2026

**Sonuç:** Çalışan bir prototip var; proje son teslim açısından tamamlanmış değil. Kodun temel akışı çalışıyor ve mevcut 20 test geçti. Video, ekip bilgileri, nihai AI açıklaması, temiz Maven paketleme kanıtı ve teslim kaydı açık. Aşağıdaki hatalar giderilmedi; bu çalışma analiz ve kayıt kapsamındadır.

## Kaynak ve inceleme sınırı

- [Ödev PDF'si](sources/Design_Patterns-Term_Project-CSE351.pdf), fiziksel s. 1–3: en az üç desen, çalışan uygulama, tasarım dokümanı/UML, README, İngilizce unlisted ve en fazla 10 dakikalık üç konuşmacılı video, AI açıklaması; teslim 10 Aralık 2026. GUI zorunlu değil.
- Yerel `4cebaef` sürümündeki 28 ana Java kaynak dosyası, 20 test, `pom.xml`, README, [tasarım belgesi](../docs/DESIGN.md), beş PlantUML kaynağı ve wiki incelendi. Sınıf ve Observer PNG'leri görsel olarak da kontrol edildi; diğer üç PNG için görsel kalite onayı verilmedi.
- Uzak depo erişimi, ders sistemi, resmi grup/konu bildirimi, video ve insan ekip incelemesi doğrulanmadı. Bunların yerel depoda kaydı bulunmaması, dışarıda kesinlikle yapılmadıkları anlamına gelmez.

## Doğrulama kanıtı

| Kontrol | Bu oturumdaki sonuç |
| --- | --- |
| Ana kaynakları `javac --release 17 -encoding UTF-8` ile derleme | Başarılı; Java 24 üzerinde Java 17 hedefi |
| Mevcut JUnit testleri | 20 bulundu, 20 çalıştı, 20 başarılı, 0 başarısız, 0 atlanan |
| JUnit çalıştırma yöntemi | JDK 21.0.3; yerel Jupiter 5.10.2 / Platform Engine 1.10.2 ve mevcut Launcher 1.8.1 ile geçici başlatıcı; Maven Surefire üzerinden değil |
| Varsayılan CLI `demo` | Başarılı; 4 hall call karşılandı; bakım ve yeniden atama akışı gözlendi |
| `benchmark 60 42` | DESIGN tablosuyla aynı sayısal sonuçlar: nearest 4.27/21/77, leastbusy 6.09/17/128, energy 16.68/37/36 |
| Tam Maven `package` / `test` | Doğrulanamadı; çevrimdışı önbellekte jar plugin/Surefire sağlayıcı bağımlılıkları eksik. İlk denemede ayrıca sandbox kaynaklı Java dosya erişim hatası oluştu |

Maven PATH'te yok; `.m2/wrapper/dists` altında yerel Maven 3.9.9 bulundu ve kullanıldı. Java'nın sandbox kaynaklı JAR erişim sorunu, aynı yerel derleme/test komutlarının izinli sandbox dışı çalıştırılmasıyla aşıldı. Testlerin geçmesi, temiz Maven paketleme ve README'deki `java -jar target/elevator-sim.jar` yolunun doğrulandığı anlamına gelmez. Geçici doğrulama dosyaları git tarafından yok sayılan `target/audit/` altındadır.

## Tamamlanan teknik parçalar

| Parça | Kanıt / durum |
| --- | --- |
| State | `ElevatorState`, beş somut durum, `Elevator` delegasyonu; geçiş testleri |
| Mediator | `ElevatorMediator`, `ElevatorController`, `FloorPanel`/`Elevator` mesajları; bakımda hall call yeniden atama testi |
| Strategy | Üç algoritma, çalışma anında değiştirme ve benchmark |
| Observer | Kabin ve controller bildirimleri; gösterge, log ve istatistik alıcıları |
| Kullanıcı etkileşimleri | CLI; kat/kabin çağrıları, adım, bakım, durum, istatistik |
| Dokümantasyon iskeleti | README komutları; DESIGN'da problem, alternatif/maliyet açıklamaları ve rol/sınıf tablosu |
| UML dosyaları | Bir genel sınıf diyagramı ve dört desen için ayrı sequence kaynağı/PNG |

## Öncelikli bulgular

### P1 — Son teslim içeriği ve kanıtı eksik

[DESIGN](../docs/DESIGN.md) başında üye isimleri, depo/ZIP ve video bağlantıları yer tutucu; bölüm 7 hâlâ örnek AI kullanım metni. [Teslim kaydında](delivery.md) video, teslim sürümü, erişim ve ders sistemi teyidi yok. PDF s. 2–3 kapsamındaki zorunlu teslimler bu kayıtlarla tamamlanmış sayılamaz. Wiki'de AI araçlarının önceki kullanımı kayıtlı; bu, teslim belgesindeki boş açıklamayı kendiliğinden doldurmaz. İnsan incelemesi yapılmadan örnekteki “tüm üyeler inceledi ve açıklayabilir” ifadesi gerçeğe dönüştürülmemeli.

### P2 — Kat göstergesi başka bir açık kabini kaybediyor

Kaynak: [FloorDisplay.java](../src/main/java/com/elevatorsim/observer/FloorDisplay.java), `openCar` ve `onStateChanged`.

5 kat / 2 asansör ile tekrar üretim:

```text
log off
go 1 0
go 2 0
step 2
go 1 0
step
```

Son durumda E1 `DOORS_OPEN`, E2 `IDLE`; kat 0 göstergesi `nearest E1 at 0■` diyor ve açık kapıyı göstermiyor. Gösterge tek `openCar` saklıyor; E2 önceki değeri üzerine yazıyor, kapanınca alanı boşaltıyor. E1'in açık durumu yeniden değerlendirilmiyor. Mevcut tek kabinli Observer testi bu durumu kapsamıyor. Açık kabinlerin durumunu kabin başına izlemek ve çoklu kabin senaryosunu doğrulamak gerekir.

### P2 — Demo desteklenen küçük bina ayarlarında hata veriyor

Kaynak: [Main.java](../src/main/java/com/elevatorsim/sim/Main.java), `demo()`.

`--floors 5 --elevators 2` geçerli bir kurulum; ardından `demo` girildiğinde `Floor must be 0..4`, `No elevator E3`, `Top floor has no UP button` görülüyor. Senaryo 5/8. katları ve E3'ü sabit kullanıyor. Bina ayarlarına uyarlanmalı veya gereken yapılandırma baştan açıkça kontrol edilmeli. Varsayılan 10 kat / 3 asansörde bu hata görülmedi.

### P2 — Benchmark aynı sayıda hizmet verilen talebi karşılaştırmıyor

Kaynak: [Benchmark.java](../src/main/java/com/elevatorsim/sim/Benchmark.java), [ElevatorController.java](../src/main/java/com/elevatorsim/controller/ElevatorController.java), `hallCall()` yinelenen çağrı kontrolü.

Aynı seed ve 60 düğme basışı aynı girdiyi oluşturuyor; ancak beklemekte olan aynı kat/yön çağrısı tek çağrıya indirgeniyor. Ayrı tanılama ile ölçülen sonuç:

| Strateji | Karşılanan benzersiz çağrı | Son bekleyen çağrı |
| --- | --- | --- |
| nearest | 44 | 0 |
| leastbusy | 44 | 0 |
| energy | 31 | 0 |

Tüm senaryolar sonunda sistem sessiz durumda. Bu bir kayıp bekleyen çağrı hatası değildir; düğme modeli nedeniyle iş yükü sayımı algoritmaya göre değişir. Ortalama bekleme yolcu başına değil benzersiz çağrı başınadır. “Aynı 60 yolcuya hizmet vererek daha az enerji” sonucu bu ölçümden çıkmaz; gidilen kat sayısı da gerçek enerji ölçümü değildir. Rapor en azından üretilen/birleştirilen/karşılanan çağrı sayılarını ve ölçümün anlamını göstermeli. Yolcu bazında karşılaştırma istenirse talep modeli ayrıca kararlaştırılmalı.

### P2 — Hatalı bakım parametresi sessizce bakım modunu kapatıyor

Kaynak: [Main.java](../src/main/java/com/elevatorsim/sim/Main.java), `maintenance` dalı.

`maintenance 1 on` ardından `maintenance 1 typo`, E1'i `MAINTENANCE` durumundan `IDLE` durumuna döndürüyor. `on` dışındaki her değer `off` kabul ediliyor. Ayrıca `step -2` reddedilmiyor ve `benchmark -1` sıfırlardan oluşan sonuç üretiyor. `on/off` ve sayısal aralıklar doğrulanmalı. Mevcut 20 testte CLI test sınıfı yok.

### P2 — Wiki durumları mevcut kodla çelişiyor

İnceleme öncesinde gereksinim matrisi “kod yazılmadı/diyagram çizilmedi”, indeks “çalışan ürün yok”, desen sayfası “hiçbir diyagram hazırlanmadı”, karar sayfası “teknoloji kararı alınmadı” diyordu. 7 Aralık tarihli D-007/009 ve mevcut dosyalar bununla çelişiyor. Bu incelemede indeks ve teknik gereksinim durumları güncellendi; tarihsel günlükler korundu. Desen/özet/karar/ekip belgelerindeki eski anlatımların nihai teslim öncesi topluca uzlaştırılması gerekiyor.

### P3 — `run` sınırı ve model varsayımları daha açık anlatılmalı

- Tüm kabinler bakımdayken bir hall call oluşturup `run` çağırınca 1000 tick sonunda bekleyen çağrı kalıyor; CLI yalnız `Ran 1000 ticks` yazıyor. Bu bir tamamlanma bildirimi değil; sınır ve kalan iş kullanıcıya ayrıca gösterilmeli.
- Bakımda hall call'lar aktarılıyor; kabin içi duraklar temizleniyor ve `droppedStops` aktarımda kullanılmıyor. Yolcu/kapasite modeli yok. Bu davranış için ekip kararı ve belgede açık sınır gerekir; PDF böyle bir yolcu kurtarma mekanizmasını ayrıca zorunlu tutmuyor.
- Zıt yöndeki çağrının karşılanması DESIGN bölüm 5'te zaten açıklanmış bir model sadeleştirmesi; tek başına yeni hata olarak işaretlenmedi.
- Observer sequence diyagramındaki “her observer için” döngüsü içinde üç somut alıcının birlikte gösterilmesi callback sayısını belirsizleştiriyor. Nihai diyagramda bildirimlerin gerçek akışla karşılaştırılması önerilir.

## Teslime kadar önerilen sıra

1. **Ekip/temsilci:** Üye ve resmi konu bilgilerini doğrula; ders sistemindeki kesin teslim saati/kanalını teyit et. PDF tarihi 10 Aralık 2026; saat belirtilmiyor.
2. **Kod sahipleri:** Gösterge, demo ve parametre doğrulama sorunlarını düzelt; bunları kapsayan senaryoları çalıştır. Benchmark yorumunu ve çağrı sayımlarını açıkla.
3. **Entegrasyon sahibi:** Gerekli bağımlılıklar mevcutken temiz ortamda `mvn clean package` ve üretilen JAR ile README akışını doğrula.
4. **Doküman sahibi + ekip:** DESIGN yer tutucularını ve gerçek AI kullanımını tamamla; wiki çelişkilerini ve UML'yi incele. Her üye bütün kodu açıklayabilmeli.
5. **Üç üye:** İngilizce, en fazla 10 dakikalık, herkesin konuştuğu canlı demo videosunu unlisted yükle; farklı oturumda erişimi kontrol et.
6. **Temsilci/depo sorumlusu:** Erişilebilir sürüm/ZIP, tasarım dokümanı/UML ve video bağlantısını teslim et; [teslim kaydını](delivery.md) gerçek kanıtla doldur.

Kaynak sınıflandırması: Ders şartları **[PDF]**, gözlenen sonuçlar bu oturumun teknik kanıtı, düzeltme sırası **[ÖNERİ]** niteliğindedir. Bu analiz commit, push veya merge yetkisi oluşturmaz.
