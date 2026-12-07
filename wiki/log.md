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
