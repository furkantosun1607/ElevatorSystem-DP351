# Teslim öncesi denetim

## 9 Aralık 2026 — AUDIT-02 Observer sırasında bakım

Kullanıcının paylaştığı bağımsız inceleme, `ac74f5f` sürümünde 640 senaryo ve 160.000 işlemde 45.306 kat çağrısının karşılandığını bildirdi. Bu takip çalışması, incelemenin ayrı Observer bulgusunu ve ilgili kapı açılışını odaklı testlerle yeniden üretti.

| Senaryo | Eski sonuç | Düzeltme |
| --- | --- | --- |
| `onFloorChanged` sırasında bakım (yukarı/aşağı) | Eski hareket durumu, bakımda temizlenen duraklardan sonra `IdleState`’e geçiyordu. | Bildirimden sonra hareket eden durum hâlâ etkinse durak işleniyor. Kabin bakımda kalıyor ve çağrı kabin geri dönünce bir kez karşılanıyor. |
| `onStateChanged` ile kapı açılışında bakım | Kapı açılışından kalan kod, kabin bakıma geçmişken Mediator’a varış mesajı gönderiyordu. | Varış yalnız kapı açılışı durumu hâlâ etkinse bildirilir. Kesilen çağrı kuyrukta korunur ve bakımdan dönüşte karşılanır. |

Önceki kodda üç yeni vaka yukarıdaki nedenlerle başarısız oldu. Düzeltme sonrası `ObserverTest` 9/9 geçti. Windows Java 17.0.16 ve Maven 3.8.9 ile `mvn clean package` ve `mvn test` **77/77** geçti. JAR demoları 10/3, 5/2 ve 2/1 yapılandırmalarında iki çağrıyı da karşıladı. `benchmark 60 42` sonuçları önceki ölçümle eşleşti. 432 karma trafik senaryosunda kabul edilen 20.248 çağrı bakım sonrası tamamlandı.

Observer sözleşmesi D-011’de ve DESIGN bölüm 3.4’te açıklandı. UML’deki normal hareket ve bildirim akışları geçerliliğini koruyor. [Karar kaydı](decisions.md) · [Tasarım dokümanı](../docs/DESIGN.md#34-observer)

## 9 Aralık 2026 — AUDIT-01

Windows’ta Java 17 ile çalıştırılabilir JAR ve dört tasarım deseni doğrulandı. Kaynak kod ve teknik dokümanlar ekip incelemesine hazır. Resmi grup ve konu teyidi, insan incelemesi, video ve teslim işlemleri açık. [Teslim kontrolü](delivery.md)

### Önceki iki incelemenin bulguları

| Bulgu | Bağımsız sonuç ve düzeltme |
| --- | --- |
| Çoklu açık kapı | Tek etiket ikinci açık kabini yazıp ilkini kaybediyordu. `FloorDisplay` artık açık kapıları kabin bazında saklıyor. Bir kapı kapandığında diğer kabin görünür kalıyor. |
| Küçük binada demo | 5 kat / 2 kabinde sabit 5 ve 8. katlar ile E3 geçersizdi. Demo bina boyutundan geçerli bir kat seçiyor. Tek kabinde bakım sırasında çağrı kuyrukta kalıyor ve dönüşte karşılanıyor. |
| `maintenance` ve `log` | `on` dışındaki girdiler `off` oluyordu. Ortak doğrulama yalnız bu iki değeri kabul ediyor. |
| Benchmark çağrı sayıları | Eski `benchmark 60 42` istatistikleri yeniden üretildi. Stratejiye göre birleştirme farklılığı beklenen düğme davranışı, eski tablonun bu farkı saklaması ölçüm kusuruydu. Yeni tablo birleştirilen, karşılanan ve bekleyen çağrıları gösteriyor. |
| Hareket eden kabinin bulunduğu kattaki durak | İki hareket durumu da önce ilerliyordu. Hareketten önce mevcut kat kontrolü eklendi. Diğer LOOK durakları korunuyor. |
| Tekrarlanan kuyruk bildirimi | Yeniden deneme öncesi bekleyen harita boşaltılıyordu. Başarısız yeniden deneme aynı çağrıyı yeni sayıyordu. Kayıt atanabilene kadar kuyrukta kalıyor. Bakım aktarımı başarısızsa çağrı bir kez kuyruğa alınmış olarak bildirilir. |
| Sayı ve argüman doğrulaması | Eksik/fazla CLI değerleri, geçersiz başlatma seçenekleri, negatif `step` ve sıfır/negatif benchmark basış sayıları reddediliyor. `step 0` geçerli ve zamanı ilerletmiyor. |
| `run` ve benchmark tamamlanma durumu | `run` 1.000 tick’te kalan çağrıları ve aktif kabinleri yazıyor. Benchmark 10.000 tick son boşaltma sınırını kullanıyor ve bekleyen çağrı veya kapı süresi kalırsa `partial` gösteriyor. Kısa sınırla yapılan test, bekleyen çağrıyı ve yalnız kapı süresinin kaldığı durumu kapsıyor. |
| Türkçe yerel ayar | Varsayılan yerel ayarla küçük harfe çevrilen `MAINTENANCE` ve `QUIT` tanınmıyordu. Komut ve ad çözümleme `Locale.ROOT` kullanıyor. Türkçe JVM ile JAR üzerinden de denendi. |
| Bakımda kabin hedeflerinin silinmesi | Kabine özgü hedefler bilinçli olarak iptal edilir. Aynı kata ait açık kat çağrıları ilk zaman damgasıyla korunur ve başka bir kabine atanabilir. Yolcu/kabin transferi model dışı. Kullanılmayan `droppedStops` mesaj argümanı kaldırıldı ve davranış belgelendi. |

### Bağımsız denetimde bulunan ek sorunlar

| Alan | Kök neden ve düzeltme |
| --- | --- |
| Nearest ataması | Zıt yön cezası, çağrının katında duran hareket durumundaki kabini de cezalandırıyordu. Aynı katta maliyet sıfırdır ve kabin sonraki tick’te hareket etmeden durağı karşılayabilir. Yön tercihi diğer katlar için korunur. |
| Doğrudan Mediator girdisi | Aralık dışı çağrı durak doğrulanmadan atama haritasına yazılabiliyordu. Salon çağrısının yönü ve hizmet verilebilir katı atamadan önce doğrulanıyor. Düğmenin kat sınırlarında mevcut olup olmadığını panel denetliyor. |
| Observer listesi ve olay sırası | Bildirim sırasında abonelikten çıkma sonraki gözlemciyi atlayabiliyordu. Observer listeleri sabit bildirim anlık görüntüsü kullanıyor. Bir kapı açılışının tamamladığı çağrılar, dinleyiciler çağrılmadan önce atama tablosundan çıkarılıyor. Böylece dinleyici bakım başlattığında kalan tamamlanmış çağrı kaybolmuyor. |
| İç içe yeniden atama | Analiz sırasında bir atama dinleyicisinin bakım başlatması, sonraki kuyruk girdisini iç dağıtımda tamamlayıp dış döngüde tekrar sayabiliyordu. Dış döngü her çağrının hâlâ beklediğini kontrol ediyor. Başka araca aktarılmış bir durağın eski kabine sonradan eklenmesi de önleniyor. |
| Demo oturumu ve çıktı | Eski demo mevcut çağrıları ve kullanıcı ayarlarını yeni bina yaratarak siliyordu. Yeni demo ayrı bir bina kullanıyor. İstatistik satırı bittikten sonra komut istemi yeni satırda başlıyor. |
| Maven 3.8 uyumluluğu | Maven 3.8.9 varsayılan derleyici eklentisi 3.1 ile Java 5 hedefi seçiliyordu. `pom.xml` Java 17 `release` ayarını destekleyen derleyici 3.13.0’ı sabitliyor. |
| Teslim belgeleri | Önceki wiki durumları ve benchmark tablosu güncellendi. Tasarım belgesi örnek AI beyanı yerine gerçek kullanım kaydını içeriyor. Beş UML kaynağı davranış ve mesaj sırasıyla eşlendi, PNG’ler yeniden üretildi. |

### Tekrar üretim ve son doğrulama

- Başlangıçta 20 mevcut test Maven 3.9.9 ile çalıştı. İlk regresyon seti eski kodda 60 vakanın 29’unda beklenen hatayı gösterdi. Sonraki odaklı testler dinleyici kaynaklı kesilmeyi, çift sayımı ve eksik demo satır sonunu yeniden üretti. Tüm mevcut testler korundu.
- Son durumda `mvn clean package` (3.8.9) ve ayrıca `mvn test` (3.9.9) başarılı. Her ikisinde **74 test, 0 başarısız, 0 hata, 0 atlanan**. Toplam 54 vaka eklendi. Testler iki hareket yönünü, kapı süresini, Observer olaylarını, çağrı birleştirme ve tamamlanma hesaplarını, bakım akışını, strateji değişimini, başlatma/komut doğrulamasını ve benchmark sınırını kapsıyor.
- Geçici bir Java doğrulayıcısı, dört bina yüksekliği ve üç kabin sayısında 432 tohumlu senaryo çalıştırdı. Her olaydan sonra kabul edilen çağrı sayısı ile bekleyen ve karşılanan çağrıların toplamı eşleşti. Bakım sonrası 20.248 kabul edilen çağrının tamamı karşılandı.
- `java -jar target/elevator-sim.jar` varsayılan 10/3, 5/2 ve 2/1 bina boyutlarında demo ile denendi. Üçü de iki çağrıyı tamamladı. 12/4 ve `leastbusy` ile README’deki alternatif komut da açıldı. `--floors` değeri verilmediğinde süreç kullanım bilgisiyle kod 2 döndürdü.
- 2/1 senaryosunda çağrı bir kez kuyruğa alınmış göründü. `run` çıktısı `Tick limit (1000) reached: 1 pending hall call(s), 0 active elevator(s).` oldu. Bakım kapatılıp yeniden çalıştırılınca `Simulation complete after 3 ticks.` görüldü.
- Varsayılan bina için `benchmark 60 42` çıktısı aşağıda. Bekleme karşılanan **benzersiz çağrı** başına ölçülür. Bu izde `energy` daha az kat gezdi ve daha çok basışı birleştirdi. Kat sayısı hareket mesafesini temsil eder. [Ölçüm yöntemi](../docs/DESIGN.md#measured-result)

| Strateji | Birleşen | Karşılanan | Bekleyen | Ort. tick | En uzun | Gidilen kat | Durum |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| nearest | 15 | 45 | 0 | 5.47 | 21 | 90 | complete |
| leastbusy | 19 | 41 | 0 | 6.59 | 19 | 126 | complete |
| energy | 29 | 31 | 0 | 16.68 | 37 | 36 | complete |

### Değişen dosyalar

| Yol | İçerik |
| --- | --- |
| `src/main/java/com/elevatorsim/{building,controller,elevator,model,observer,strategy}/` | Durak sırası, bakım ve yeniden atama, olay bildirimi, göstergeler, çağrı doğrulaması ve yönlendirme maliyeti |
| `src/main/java/com/elevatorsim/sim/Main.java`, `Benchmark.java` | CLI doğrulaması, ayrı demo, çalışma sınırları ve benchmark muhasebesi |
| `src/test/java/com/elevatorsim/` | Dört mevcut test sınıfında ek vakalar ve yeni `MainTest` / `BenchmarkTest` |
| `pom.xml` | Maven 3.8 ve Java 17 uyumlu varsayılan derleme |
| [README](../README.md), [DESIGN](../docs/DESIGN.md), `docs/diagrams/` | Komutlar, ölçümler, varsayımlar ve beş güncel PlantUML kaynak/PNG çifti |
| [Wiki](index.md) | Gereksinim izleri, kararlar, teknik kanıt, teslim durumu ve AI kullanımı |

### Ekipten beklenen teslim adımları

1. Üç kişinin gerçek bilgilerini, temsilciyi, konu bildirimini ve katkılarını doğrulayın. Bağımsız ekip üyesi kodu ve UML’yi incelesin. Her üye kodun ve tasarımın tamamını açıklayabilsin.
2. İngilizce, en fazla 10 dakika, üç üyenin de kendi katkısını anlattığı canlı demo videosunu YouTube’da unlisted yayımlayın. Bağlantıyı ayrı bir oturumda kontrol edip DESIGN’a ekleyin.
3. Temsilci 10 Aralık 2026 teslim saatini ve kanalını ders sisteminden teyit etsin. Kaynak bağlantısı veya ZIP erişimini doğrulasın ve kodu, tasarım dokümanını ve video bağlantısını teslim etsin. [Ödev PDF’si, s. 1–3](sources/Design_Patterns-Term_Project-CSE351.pdf)

## 8 Aralık 2026 — Önceki tamamlanma incelemesi

Aşağıdaki bölüm ilk incelemenin tarihsel kaydıdır. Güncel teknik sonuçlar üst bölümde yer alır.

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
