# Çalışma günlüğü

Yeni kayıtlar alta eklenir. Eski olaylar sessizce değiştirilmez; düzeltme gerekiyorsa yeni bir kayıtla açıklanır. Her kayıtta amaç, kaynak, değişiklik, beceri/araç, doğrulama ve kalan işler bulunur. Tarihler Europe/Istanbul’a göredir.

## [2026-12-04] ingest | DOC-01: Ödev ve dokümantasyon başlangıcı

- **Amaç:** Kullanıcının isteğiyle PDF’yi analiz etmek; README, wiki, üç kişilik ekip kuralları ve zorunlu LLMWiki/Superpowers sürecini oluşturmak. Kod ve uygulama iskeleti kapsam dışı.
- **Kaynaklar:** SRC-001 PDF’nin üç sayfası, SRC-002 kullanıcı talebi, SRC-003 LLM Wiki yaklaşımı, SRC-004 Superpowers, SRC-005 GitHub korumaları, SRC-006 yerel depo bilgisi. Bağlantılar [kaynak kaydında](sources/README.md).
- **Araç ve beceriler:** OpenAI Codex; `using-superpowers` başlangıç talimatları, `brainstorming` ile kapsam/karar ayrımı, PDF becerisiyle metin ve üç sayfanın görsel incelemesi, `verification-before-completion` ile teslim öncesi kanıt kontrolü. LLMWiki kaynak işleme ve sayfalar arası kayıt yöntemi uygulandı. Uygulama geliştirme becerileri çalıştırılmadı.
- **Çıktılar:** README, CONTRIBUTING, AGENTS, PR şablonu; wiki özeti/indeksi, resmi gereksinimler, desen ön değerlendirmesi, ekip akışı, AI açıklaması, kararlar, teslim ve kaynak analizi. PDF’nin değiştirilmemiş yerel kopyası kaynak olarak eklendi.
- **Kararlar:** D-001/006 başlangıç kayıtları eklendi. Asansör seçimi depo adına dayalı varsayım, dört desen aday ve teknoloji seçimi açık olarak tutuldu. `dev` push ve geliştirici merge yasağı belgelendi.
- **Doğrulama kapsamı:** Kaynak metin üç sayfadan çıkarıldı ve görsellerle karşılaştırıldı. Son belge doğrulamasında göreli bağlantılar, PDF hash’i, gereksinim kapsamı ve yalnız doküman/kaynak dosyaları bulunması kontrol edilir; sonuç alttaki lint kaydına eklenir. Uygulama olmadığı için derleme/test çalıştırılmaz.
- **Uzak işlemler:** Commit, push, merge, dal oluşturma veya GitHub koruması yapılmadı; korumalar etkin olarak sunulmadı.
- **Devir:** Ekip DOC-01’i inceler; temsilci resmi grup/konu/tarih-saat bilgisini doğrular; depo sorumlusu ayrı hazırlıkta uzak dalları ve korumaları ele alır. Yeni kodlama talebine kadar yalnız dokümantasyon kapsamı geçerlidir.

## [2026-12-04] lint | DOC-01: Belge bütünlüğü kontrolü

- **Sonuç:** 15 Markdown dosyası ve 1 kaynak PDF; 96 göreli bağlantının tamamı mevcut hedefe gidiyor. REQ-01 ile REQ-21 eksiksiz ve sıralı. Kod bloğu kapanışları, UTF-8 karakterleri ve satır sonu boşluk kontrolleri geçti. Uygulama/bağımlılık/CI dosyası eklenmedi.
- **Kaynak doğrulaması:** Kaynak ve depo kopyasının SHA-256 değerleri eşit; PDF 3 sayfa. Üç sayfanın metni ve görseli incelendi.
- **Kontrol düzeltmesi:** İlk denetim ekip sayfasında beceri adlarının aynen tekrar edilmesini bekledi; sayfa zaten AI sürecine bağlantı veriyordu. `systematic-debugging` ile bunun kontrol koşulundan kaynaklandığı belirlendi; koşul merkezi AI sözleşmesi bağlantısını kabul edecek şekilde düzeltildi ve tam denetim yeniden çalıştırılarak geçti. Ürün kodu veya kalıcı test betiği yazılmadı.
- **Sınırlar:** İnsan ekip incelemesi, uzak dal/koruma denemesi, kod çalıştırma, UML ve video kontrolü yapılmadı. GitHub korumalarının etkin olduğu ileri sürülmüyor.

## [2026-12-07] feat | CODE-01: Java simülasyonu, testler, UML ve tasarım dokümanı

- **Amaç:** Ömer’in açık talebiyle çalışan simülasyonu, UML diyagramlarını ve teslim dokümanı taslağını eklemek ([D-007](decisions.md)).
- **Kaynaklar:** Ödev PDF’si (s. 1-3), mevcut wiki sayfaları, kullanıcı talebi.
- **Araç ve beceriler:** Claude (Anthropic), Claude Code. Bu ortamda Superpowers becerileri yüklü değildi; çalıştırılmış gibi gösterilmez. LLMWiki kaydı bu günlük ve ilgili sayfalarla elle uygulandı.
- **Çıktılar:** `pom.xml`, `src/main/java/com/elevatorsim/**` (State, Mediator, Strategy, Observer), 20 JUnit testi, `docs/DESIGN.md`, `docs/diagrams/` (1 sınıf + 4 sequence diyagramı, .puml + .png). README kurulum/çalıştırma bölümü, desen eşleme tablosu, kararlar (D-007..D-009), AI tablosu güncellendi.
- **Doğrulama:** `mvn clean package` başarılı; 20/20 test geçti (Linux, OpenJDK 21, Maven 3.9). `demo` ve `benchmark` komutları elle çalıştırıldı; DESIGN.md’deki benchmark tablosu bu çıktıdan alındı. Windows’ta denenmedi.
- **Uzak işlemler:** Merge yapılmadı; yalnız `dev` hedeflendi.
- **Devir:** Ekip kodu inceler, üye isimleri/linkler ve AI kullanım bölümünü DESIGN.md’de doldurur, iş bölümünü (State / Mediator+Strategy / Observer+CLI) onaylar.

## [2026-12-08] query/lint | REVIEW-01: Proje tamamlanma analizi

- **Amaç:** Kullanıcının “proje tamamlanmış mı, eksiği var mı” isteğini kod, kaynak şartları ve gerçek çalıştırma kanıtıyla değerlendirmek.
- **Kaynaklar:** PDF'nin üç sayfasının metni; README, CONTRIBUTING, AGENTS ve ilgili wiki sayfaları; 28 Java ana kaynağı, mevcut 20 test, `pom.xml`, DESIGN ve beş PlantUML kaynağı. Sınıf ve Observer PNG'leri görsel olarak incelendi.
- **Araç/beceriler:** OpenAI Codex, PowerShell, `rg`, Git salt okunur sorguları, Java 24/JDK 21, yerel Maven 3.9.9, JUnit; `using-superpowers`, `systematic-debugging`, `verification-before-completion`. PDF becerisinin okuma talimatları incelendi; PDF çıktısı üretilmedi. LLMWiki sorgu/lint sonuçları kalıcı sayfaya işlendi.
- **Çıktılar:** [İnceleme raporu](project-review.md), indeksin güncel teknik durumu, gereksinim matrisi, teslim durum notu ve AI kullanım kaydı. Ürün kodu/test kaynakları değiştirilmedi; geçici tanılama dosyaları `target/audit/` altında.
- **Doğrulama:** Ana kaynaklar Java 17 hedefiyle derlendi. Mevcut 20 test JDK 21 üzerinde yerel JUnit başlatıcısıyla çalıştı: 20 başarılı, 0 başarısız/atlanan. Maven Surefire testi olarak sunulmaz. Varsayılan demo ve benchmark tekrarlandı; benchmark tablosu DESIGN ile eşleşti. Tam Maven package/test, çevrimdışı önbellekte eksik bağımlılıklar nedeniyle doğrulanamadı. Sandbox JAR erişim sorunu aynı yerel test komutlarının izinli sandbox dışı çalıştırılmasıyla aşıldı; dosya erişim sorunu ürün hatası sayılmadı.
- **Bulgular:** Çoklu açık kapıda gösterge kaybı, küçük yapılandırmada demo hataları, bakım parametresi doğrulama eksikliği, benchmark'ta stratejiye göre farklı benzersiz çağrı sayımı ve eski wiki durumları. Tekrar üretim ve etkileri raporda. Hiçbiri düzeltilmiş olarak işaretlenmedi.
- **Belge kontrolü:** Değişen/yeni altı Markdown sayfasında 51 göreli bağlantı kontrol edildi; kırık hedef veya UTF-8 replacement karakteri yok. `git diff --check` hata vermedi. Ham ve depodaki PDF'nin SHA-256 değerleri eşit. Git durumunda yalnız bu altı wiki dosyası değişik/yeni; ürün kaynakları aynı.
- **Sınırlar:** Video, ders sistemi, resmi grup/konu, uzak erişim, insan kod incelemesi ve temiz Maven/JAR akışı doğrulanmadı. MiKTeX `pdftotext` tam metni verdi fakat kullanıcı log dizini erişimi nedeniyle hata koduyla çıktı; kaynak PDF değiştirilmedi.
- **Devir:** Ekip hataları/ölçüm yorumunu inceler; belge sahibi gerçek isim/link/AI açıklamasını tamamlar; üç üye videoyu hazırlar; temsilci 10 Aralık tesliminin saatini ve teslim kanıtlarını doğrular. Commit, push veya merge yapılmadı.

## [2026-12-09] query/ingest/lint | AUDIT-01 teslim öncesi denetim

- **Amaç ve kaynaklar.** Kullanıcının denetim talebi, iki incelemenin bulguları, Java kaynakları, mevcut testler, UML ve ödev PDF’si s. 1–3 karşılaştırıldı. PDF PyMuPDF ile metin ve görsel olarak incelendi. Depodaki PDF aynı Git blob’una ve kayıtlı SHA-256 değerine sahip.
- **Araçlar ve yöntem.** OpenAI Codex ve ayrı Codex inceleme ajanı. Superpowers `using-superpowers`, `receiving-code-review`, `systematic-debugging`, `writing-plans`, `test-driven-development`, `requesting-code-review` ve `verification-before-completion` ile kaynak incelemesi, kök neden, başarısız regresyon, düzeltme, bağımsız fark incelemesi ve son doğrulama sırası uygulandı. PowerShell ve Git durum/diff için, Maven ve JUnit temiz derleme ve testler için, Java JAR ve karma trafik için, PlantUML beş PNG’yi üretmek için kullanıldı.
- **Çıktılar.** Durak sırası, ekran, bakım/çağrı, Observer olayları, demo, CLI ve benchmark düzeltildi. [D-010](decisions.md) düğme modeli ve bakım davranışını kayıt altına aldı. README, DESIGN, beş UML çifti, [izlenebilirlik](requirements.md), [inceleme bulguları](project-review.md), [teslim](delivery.md), [AI açıklaması](ai-workflow.md) ve [indeks](index.md) güncellendi.
- **Doğrulama.** Windows Java 17.0.16, Maven 3.8.9 `clean package`, Maven 3.9.9 `test`. Her çalıştırmada 74 başarılı, 0 başarısız/atlanan vaka. Çalışan JAR üç demo boyutunda, 12/4 README alternatifi, Türkçe locale, sınır ve hata örnekleriyle doğrulandı. 432 karma trafik senaryosunda bakım sonrası 20.248 çağrı karşılandı. Beş PlantUML kaynağı doğrulandı, PNG’ler üretildi ve görsel olarak kontrol edildi.
- **Belge bütünlüğü.** 14 Markdown dosyasında 132 göreli bağlantı ve iki başlık bağlantısı, 21 sıralı gereksinim kimliği ve wiki indeks kapsamı kontrol edildi. `git diff --check` temiz.
- **Git kapsamı ve açık işler.** Başlangıç `dev` ve `origin/dev` aynı `8404279` sürümündeydi. Kullanıcı yalnızca `dev` güncellemesine yetki verdi. Bağımsız AI incelemesi kaydedildi. İnsan ekip incelemesi, gerçek üye/katkı bilgileri, resmi konu ve teslim saati, değerlendirici erişimi ve video/teslim teyidi açık. [Teslim kaydı](delivery.md)

## [2026-12-09] query/ingest/lint | AUDIT-02 Observer sırasında bakım

- **Amaç ve kaynak.** Kullanıcının paylaştığı `ac74f5f` incelemesindeki bakım hatasını güncel `dev` üzerinde yeniden üretmek ve sonraki Observer bildirimlerini incelemek. Ders izleri REQ-04/09/11. [Denetim raporu](project-review.md)
- **Beceriler ve araçlar.** OpenAI Codex ile LLMWiki ve Superpowers `using-superpowers`, `receiving-code-review`, `systematic-debugging`, `writing-plans`, `test-driven-development` ve `verification-before-completion`. Kök neden State/Observer çağrıları izlenerek bulundu. JUnit ile düzeltme öncesi üç beklenen hata ve sonrasında geçen testler görüldü. PowerShell ve Git ile fark/bağlantı kontrolü, Maven ve Java ile paket ve çalıştırma doğrulandı.
- **Değişiklik.** Hareket durumları ve kapı açılışı, Observer dönüşünde etkin durumun değişip değişmediğini kontrol eder. `ElevatorObserver` ve DESIGN sözleşmeyi açıklar. [D-011](decisions.md) ve teknik denetim kaydı güncellendi. Mevcut UML normal akışı gösterir.
- **Kanıt.** Java 17.0.16 ile `mvn clean package` ve `mvn test` 77 başarılı, 0 başarısız, 0 hata, 0 atlanan vaka verdi. JAR demoları 10/3, 5/2, 2/1, sabit benchmark 60/42 ve 432 karma trafik senaryosu tekrarlandı. İnsan ekip incelemesi açık.
