# ElevatorSystem-DP351

**CSE351 Design Patterns dönem projesi · 3 kişilik ekip · Asansör kontrol simülasyonu**

Bir binadaki birden fazla asansörün kat taleplerini karşılamasını ve yönlendirilmesini konu alan dönem projesi. Amaç, tasarım desenlerini somut problemlere uygulamak ve seçimlerin gerekçelerini çalışan bir simülasyonla göstermek.

> **Mevcut aşama (9 Aralık 2026)** — Java 17 CLI, İngilizce tasarım dokümanı ve beş UML diyagramı teslim öncesi denetimden geçti. Maven ile 77 test ve çalıştırılabilir JAR doğrulandı. İnsan ekip incelemesi, resmi konu teyidi, video ve ders sistemi teslimi açık. [Denetim raporu](wiki/project-review.md)

## Önce bunları oku

| Belge | İçerik |
| --- | --- |
| [Wiki başlangıcı](wiki/index.md) | Proje bilgisinin ve gereksinimlerin merkezi |
| [Gereksinimler](wiki/requirements.md) | PDF şartları, kabul ölçütleri, izlenebilirlik |
| [Katkı kuralları](CONTRIBUTING.md) | `dev` dalına push, inceleme ve merge yetkisi |
| [AI çalışma süreci](wiki/ai-workflow.md) | Zorunlu LLMWiki ve Superpowers kullanımı |
| [AI ajan talimatları](AGENTS.md) | Bu depoda çalışan asistanların uyması gereken kurallar |
| [Teslim kontrolü](wiki/delivery.md) | Doküman, UML ve video gereksinimleri |

## Dersin beklediği sonuç

- En az **3 tasarım deseni**; her biri için problem, gerekçe, alternatifler ve ek maliyetler.
- Çalışan prototip veya uygulama; anlaşılır kullanıcı etkileşimleri.
- Genel **UML sınıf diyagramı**, kullanılan **her desen için sequence diyagramı**, desen-rol-sınıf eşleme tablosu.
- Kurulum, derleme ve çalıştırmayı anlatan güncel README.
- İngilizce, liste dışı (**unlisted**), en fazla **10 dakikalık YouTube videosu**; üç üye de kendi katkısını anlatır ve konuşur.
- Kullanılan AI araçlarının ve amaçlarının açıklanması; her üyenin teslim edilen tasarım ve kodun her bölümünü açıklayabilmesi.

Kaynak: [ödev PDF’si](wiki/sources/Design_Patterns-Term_Project-CSE351.pdf), s. 1-3. Ayrıntılar [gereksinim matrisinde](wiki/requirements.md).

## Tarihler

| İş | PDF’deki tarih | Durum |
| --- | --- | --- |
| Konu seçimi ve temsilcinin bildirimi | 12 Kasım 2026 | Bildirim yapıldığı doğrulanmadı |
| Kod, tasarım dokümanı ve video bağlantısı | **10 Aralık 2026** | Teslim saati PDF’de belirtilmemiş |

Geç teslim kabul edilmiyor. Güncel duyuru ve teslim saati ders sistemi üzerinden temsilci tarafından doğrulanmalı. [Teslim planı](wiki/delivery.md) resmi tarihler ile ekip içi önerileri ayırır.

## Üç kişinin çalışma sözleşmesi

1. Geliştiriciler **yalnızca `dev` dalına push eder**. `main` dalına doğrudan push edilmez.
2. Geliştiriciler **merge yapmaz**; PR onaylanmış olsa bile merge düğmesini, otomatik merge veya merge komutlarını kullanmaz.
3. `dev → main` birleştirmesini yalnızca **depo sorumlusu**, bağımsız inceleme ve teslim kontrolünden sonra yapar.
4. Paylaşılan `dev` geçmişi yeniden yazılmaz; force push, dal silme ve başkasının değişikliğini ezme yasaktır.
5. İşe başlamadan görev ve dosya sahipliği belirlenir. Gereksinim/karar değişiklikleri aynı çalışma içinde wiki’ye işlenir.
6. **LLMWiki ve ilgili Superpowers becerilerini kullanmak zorunludur.** Kullanım kanıtı çalışma kaydında ve PR’da belirtilir.

GitHub dal korumalarının güncel durumu doğrulanmayı bekliyor. Geliştirici yetki sınırları ekip sözleşmesinde tanımlıdır. [Ekip ve dal yönetimi](wiki/team-workflow.md)

## Kurulum, derleme ve çalıştırma

**Ön koşullar** — Java 17 veya üstü (`java -version`), Apache Maven 3.8+ (`mvn -version`). İlk Maven çalıştırması bağımlılıkları indirebilmek için ağ erişimi ister.

```powershell
git clone https://github.com/furkantosun1607/ElevatorSystem-DP351.git
cd ElevatorSystem-DP351
git switch dev
mvn clean package          # derler, testleri çalıştırır, target/elevator-sim.jar üretir
mvn test                   # yalnız unit testler
java -jar target/elevator-sim.jar
java -jar target/elevator-sim.jar --floors 12 --elevators 4 --strategy leastbusy
```

Windows’ta Java 17.0.16 ve Maven 3.8.9 ile temiz paketleme, Maven 3.9.9 ile ayrıca test çalıştırması doğrulandı. Varsayılan bina 10 kat ve 3 asansördür. En küçük yapılandırma `--floors 2 --elevators 1`. Varsayılan strateji `nearest`; `--help` başlatma seçeneklerini gösterir.

### CLI komutları

| Komut | Ne yapar |
| --- | --- |
| `call <kat> <up\|down>` | Kattaki çağrı düğmesine basar |
| `go <asansör> <kat>` | Kabin içindeki kat düğmesine basar |
| `step [n]` | Simülasyonu sıfır veya daha fazla tick ilerletir ve binayı çizer. Varsayılan 1 |
| `run` | İş bitince durur. 1.000 tick sınırında bekleyen kat çağrılarını ve aktif asansörleri bildirir |
| `status` | Binayı çizer |
| `strategy <nearest\|leastbusy\|energy>` | Atama algoritmasını çalışırken değiştirir |
| `maintenance <asansör> <on\|off>` | Asansörü servis dışı alır / geri açar |
| `log <on\|off>` | Olay satırlarını gösterir / gizler |
| `stats` | Karşılanan kat çağrıları, ortalama/en uzun bekleme ve gidilen kat sayısı |
| `benchmark [basış] [seed]` | Aynı düğme basışlarını üç stratejiyle oynatır. Basış sayısı pozitif olmalı. Varsayılanlar 60 ve 42 |
| `demo` | Mevcut bina boyutuyla ayrı bir senaryoda çağrı, bakım, strateji değişimi ve istatistikleri gösterir |
| `help`, `quit` | |

Katlar `0`’dan (zemin), asansörler `1`’den numaralanır. Bir asansör tick başına en fazla bir kat ilerler. Kapı iki tick açık kalır ve aynı kattaki yeni bir durak isteği süreyi sıfırlar. Çizimde `↑ ↓ ■` yön veya boşta durumu, `O` açık kapı, `X` bakımdaki kabin, `·` kabinin duracağı kattır.

Bakımda karşılanmamış kat çağrıları ilk basış zamanı korunarak başka bir asansöre aktarılır veya bekler. Kabine özgü karşılanmamış duraklar silinir. Tek asansörlü demo, sıraya alınan çağrıların asansör yeniden hizmete girdiğinde karşılandığını gösterir. Demo mevcut oturumun çağrılarını veya ayarlarını değiştirmeden çalışır.

Benchmark satırında `merged + served + pending` toplamı girişteki basış sayısına eşittir. Aynı kat ve yön için açık çağrı varken tekrarlanan basış birleşir. Bekleme değerleri karşılanan çağrı başınadır ve 10.000 tick’lik son tamamlama sınırında bitmeyen satırlar `partial` olarak işaretlenir. Gidilen kat, hareket mesafesinin göstergesidir. [Ölçüm ve sınırlamalar](docs/DESIGN.md)

UML kaynakları `docs/diagrams/*.puml`; PNG’leri yeniden üretmek için [PlantUML](https://plantuml.com): `java -jar plantuml.jar -tpng docs/diagrams/*.puml`.

## Kapsam ve tasarım

PDF’nin 10. seçeneği birden çok asansör, kat talepleri ve verimli yönlendirme ister. **State, Mediator, Strategy ve Observer önerilir**; PDF bu dördünü zorunlu tutmaz. Kesin desen seçimi ve gerekçeleri [desen değerlendirmesinde](wiki/patterns.md), açık kararlar [karar kaydında](wiki/decisions.md) tutulur. GUI zorunlu değildir, CLI kabul edilir.

## Depoda ne var?

`README.md` giriş noktasıdır; `CONTRIBUTING.md` katkı sözleşmesini, `AGENTS.md` ajan talimatlarını içerir. `wiki/` proje bilgisini, kararları, görevleri ve çalışma kayıtlarını; `.github/pull_request_template.md` inceleme kontrol listesini barındırır. Ödevin değiştirilmemiş kopyası `wiki/sources/` altındadır.

Uygulama `src/main/java/com/elevatorsim/` altındadır: `model/`, `elevator/` (State), `controller/` (Mediator), `strategy/` (Strategy), `observer/` (Observer), `building/`, `sim/` (CLI ve benchmark). Testler `src/test/java/`, İngilizce tasarım dokümanı [docs/DESIGN.md](docs/DESIGN.md), UML diyagramları `docs/diagrams/` altındadır. Lisans seçimi yapılmamıştır; dış kaynak kullanımı ve atıflar [AI/akademik dürüstlük kurallarına](wiki/ai-workflow.md) göre kaydedilir.
