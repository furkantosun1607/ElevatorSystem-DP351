# Gereksinimler ve izlenebilirlik

Ana kaynak: [SRC-001 ödev PDF’si](sources/Design_Patterns-Term_Project-CSE351.pdf). Aşağıdaki sayfa numaraları 3 sayfalık PDF’nin fiziksel sayfalarıdır. Her satır **[PDF]** şartıdır; alt bölümdeki senaryolar ayrıca **[ÖNERİ]** olarak işaretlenmiştir.

**9 Aralık 2026** — Teknik durumlar güncel kod, Maven/JAR denemeleri ve UML incelemesine dayanır. İnsan ekip onayı, resmi kayıtlar ve nihai teslim kontrolleri ayrıca izlenir. [Denetim kanıtı](project-review.md)

## Resmi gereksinim matrisi

| Kimlik | Gereksinim | Kaynak | Kabul kanıtı / kayıt yeri | Mevcut durum |
| --- | --- | --- | --- | --- |
| REQ-01 | Ekip üç kişidir; Group Assignment dosyasındaki gruplama esas alınır. | s. 1, 3 | Üye listesi ve resmi grup doğrulaması; [ekip](team-workflow.md) | Açık; grup dosyası yok |
| REQ-02 | On seçenekten biri seçilir; seçimi yalnız temsilci bildirir. | s. 1 | Bildirim kaydı ve konu; [kararlar](decisions.md) | Asansör konusu varsayımı belgelendi; bildirim açık |
| REQ-03 | En az üç tasarım deseni kullanılmalıdır. | s. 1-2 | Gerçek uygulama ve [desen eşlemesi](patterns.md) | Kodda dört desen mevcut; ekip incelemesi bekliyor |
| REQ-04 | Her desenin neden seçildiği ve hangi somut problemi çözdüğü açıklanır. | s. 2 | Uygulamayla tutarlı desen açıklaması | DESIGN bölüm 3'te mevcut; son ekip onayı açık |
| REQ-05 | Alternatifler, tercih gerekçesi ve ek sınıf/dolaylılık/karmaşıklık gibi maliyetler tartışılır. | s. 2 | Desen başına trade-off değerlendirmesi | DESIGN bölümü 3’te gerekçeler ve ölçülen benchmark sonuçları var |
| REQ-06 | Gerçek ihtiyaca yönelik amaç, açık kullanıcı etkileşimleri ve işlevler tanımlanır. | s. 2 | [Özet](overview.md), onaylı senaryolar, çalışan demo | Varsayılan, 5/2 ve 2/1 bina demoları JAR ile doğrulandı |
| REQ-07 | Proje özeti, amaç ve kullanılan desenlerin ayrıntılı açıklaması sunulur. | s. 2 | Son tasarım dokümanı | DESIGN bölümleri 1–4 mevcut; nihai belge yer tutucuları açık |
| REQ-08 | Sistemin genel yapısını gösteren bir UML sınıf diyagramı sunulur. | s. 2 | Gerçek sınıflarla tutarlı genel diyagram | Kaynak güncellendi, PNG yeniden üretildi ve incelendi. İnsan ekip incelemesi açık |
| REQ-09 | Kullanılan her tasarım deseni için ayrı sequence diyagramı sunulur. | s. 2 | Desen sayısı kadar katılımcı etkileşim diyagramı | Dört kaynak güncellendi ve PNG’leri incelendi. İnsan ekip incelemesi açık |
| REQ-10 | Her desenin problemi, katılımcı rolleri ve bu rolleri oynayan sınıflar eşleme tablosunda gösterilir. | s. 2 | [Eşleme tablosunun](patterns.md) gerçek sınıflarla tamamlanması | Gerçek sınıflarla DESIGN bölüm 4'te mevcut |
| REQ-11 | Çalışan prototip veya tam uygulama geliştirilir; kod düzenli ve iyi uygulamalara uygun olur. | s. 2 | Çalıştırma kanıtı ve kod incelemesi | Java 17 temiz paketleme, 77 JUnit vakası ve JAR doğrulandı. Observer sırasında bakım geçişi test edildi. İnsan ekip incelemesi açık |
| REQ-12 | README kurulum, derleme ve çalıştırma adımlarını açıklar. | s. 2 | Temiz ortamda tekrar edilen gerçek komutlar | Windows’ta Maven 3.8.9 ile paket, 3.9.9 ile test ve iki README JAR başlatma komutu doğrulandı |
| REQ-13 | Düzenli ve uygun yorumlanmış kod README ile GitHub bağlantısı veya ZIP olarak verilir; bağlantı erişilebilir olmalıdır. | s. 2 | Erişim veya ZIP açma kontrolü | Açık |
| REQ-14 | Tasarım dokümanı özet, desen açıklamaları/trade-off, eşleme tablosu ve gerekli UML’leri içerir. | s. 2 | Son doküman paketi kontrolü | Teknik içerik, UML ve kayıtlı AI kullanımı güncel. Gerçek grup bilgileri, video ve son ekip kontrolü açık |
| REQ-15 | YouTube video bağlantısı teslim edilir; video İngilizce, unlisted ve en fazla 10 dakikadır. | s. 2 | Bağlantı, görünürlük, dil ve süre kontrolü | Açık |
| REQ-16 | Video problem, desenler ve gerekçeleri ile canlı sistem demosunu kapsar. | s. 2-3 | Video içerik kontrolü | Açık |
| REQ-17 | Üç üyenin tamamı konuşur; her üye kendi katkısını kendisi anlatır. | s. 3 | Üye bazında video bölümü | Açık |
| REQ-18 | Kullanılan AI araçları ve amaçları açıklanır; her üye tüm tasarımı ve kodu açıklayabilir. | s. 3 | [AI kayıtları](ai-workflow.md), ekip içi anlatım kontrolü | Bilinen kullanım DESIGN ve wiki’de. Her üyenin açıklama kontrolü açık |
| REQ-19 | İntihal yapılmaz; projenin ayırt edici özellik ve tasarımı bulunur. | s. 3 | Kaynak atıfları ve gerekçeli özgün kararlar | Açık |
| REQ-20 | Kod, tasarım dokümanı ve video 10 Aralık 2026’ya kadar teslim edilir; geç teslim kabul edilmez. | s. 2-3 | Üç teslimin ayrı doğrulaması ve ders sistemi kaydı | Açık |
| REQ-21 | Asansör seçeneği kullanılıyorsa birden fazla asansör, kat talepleri ve verimli yönlendirme ele alınır. | s. 2, seçenek 10 | Çoklu asansör senaryosu ve belirlenen verim ölçütü | Çoklu asansör/çağrılar ve üç strateji mevcut; benchmark sınırlaması kayıtlı, resmi konu teyidi açık |

## PDF’nin izin verdiği esneklikler

- **[PDF, s. 1]** Seçeneklerdeki desenler öneridir; değiştirilebilir veya yenileri eklenebilir. Toplam en az üç desen gerekir. Her kategoriden birer desen kullanma şartı yazmıyor.
- **[PDF, s. 1]** “Factory”, Factory Method veya Abstract Factory anlamına gelebilir; bu bilgi asansör projesine Factory ekleme zorunluluğu yaratmaz.
- **[PDF, s. 2]** Herhangi bir programlama dili kullanılabilir. GUI zorunlu değildir; CLI kabul edilir.
- **[PDF, s. 2-3]** Unit testler opsiyoneldir; anlamlı testler bonus sağlayabilir. Bonusun miktarı belirtilmemiştir.
- **[PDF, s. 3]** Aynı seçeneği birden fazla grup seçebilir; ayırt edici özellik/tasarım beklenir.

## Fonksiyonel kabul önerileri

Tamamı **[ÖNERİ]**: Ekip onayına kadar zorunlu ürün davranışı veya uygulanmış özellik değildir. Her biri için görev sahibi, gerçek doğrulama ve sonuç daha sonra kaydedilir.

| Kimlik | Senaryo ve gözlenebilir sonuç | Bağlı şart |
| --- | --- | --- |
| FR-01 | En az iki asansör içeren bir bina senaryosu başlatılabilir; sayılar tasarım kararında belirlenir. | REQ-21 |
| FR-02 | Geçerli bir kat çağrısı kaydedilir, bir asansöre atanır ve senaryo sonunda karşılandığı gözlenir. | REQ-06, REQ-21 |
| FR-03 | Asansörün konum, yön ve çalışma durumu kullanıcıya gösterilir; imkânsız hareketlere izin verilmez. | REQ-06 |
| FR-04 | En az iki yönlendirme yaklaşımı aynı girdilerle karşılaştırılır; seçilen ölçüt ve sonuçlar açıklanır. | REQ-05, REQ-21 |
| FR-05 | Durum değişikliği kat/durum göstergelerine yansır; bildirimler kararlaştırılan zaman modeline uyar. | REQ-06 |
| FR-06 | Aralık dışı veya geçersiz talepler anlaşılır biçimde reddedilir; simülasyon devam eder. | REQ-06, REQ-11 |
| FR-07 | Sabit girdi ve açıkça belirtilen eşitlik bozma kuralıyla demo tekrarlanabilir. | REQ-16 |

D-008 ve D-010 mevcut zaman, çağrı ve ölçüm tercihlerini kaydeder. Bekleme, gidilen katlar, eşitlik bozma ve kapı davranışı DESIGN’da açıklanır. Sürekli trafikte gecikme için kesin üst sınır modellenmez. Model tercihleri insan ekip incelemesine açıktır. [Kararlar](decisions.md)

## Notlandırma

**[PDF, s. 3]** Tasarım desenleri %30, işlevler %20, dokümantasyon %15, kod kalitesi %15, sunum/demo %20. Toplam %100; anlamlı testler ayrıca bonus olarak anılır.

Son kabul ve kanıt listesi: [teslim kontrolü](delivery.md). Gereksinim değişikliği yalnızca yeni kaynak veya kayıtlı ekip kararıyla yapılır; ders zorunluluğu ekip kararıyla kaldırılamaz.
