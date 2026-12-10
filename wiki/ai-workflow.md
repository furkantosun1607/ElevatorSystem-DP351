# Zorunlu LLMWiki ve Superpowers süreci

**[EKİP KURALI]** Üç üye ve bu depoda çalışan asistanlar LLMWiki yöntemini ve işe uygun Superpowers becerilerini kullanmalıdır. Bu şart kullanıcı talebidir; PDF’de bu iki aracın adı zorunlu tutulmaz. PDF’nin kendi AI açıklama şartı [REQ-18](requirements.md) içindedir.

## LLMWiki’nin bu depodaki anlamı

Burada LLMWiki, kaynaklardan beslenen ve LLM desteğiyle güncellenen kalıcı Markdown bilgi tabanıdır. Belirli bir `llmwiki` web servisi veya paketine bağlanılmamıştır. Kaynaklar `wiki/sources/`, işlenmiş bilgi `wiki/`, ajan sözleşmesi `AGENTS.md` altında bulunur. Yaklaşım kaynağı: [Andrej Karpathy, LLM Wiki](https://gist.github.com/karpathy/442a6bf555914893e9891c11519de94f).

### Kaynak işleme (ingest)

Kaynağı oku; ilgili bilgiye kaynak/sayfa ekle. Gereksinim, desen, karar ve teslim sayfalarından etkilenenleri güncelle. Çelişkiyi gizleme, [açık soruya](decisions.md) dönüştür. Yeni sayfa varsa [indekse](index.md), yapılan işi [günlüğe](log.md) ekle. Ham PDF’yi değiştirme.

### Sorgulama (query)

İndeks ve ilgili sayfalardan başla, gerektiğinde ham kaynağı kontrol et. Cevapta kaynak ver. Ekip kararına veya tekrar kullanılacak bilgiye dönüşen sonucu uygun wiki sayfasına kaydet; sohbet geçmişini tek kayıt sayma.

### Tutarlılık kontrolü (lint)

İş sonunda kırık bağlantı, çelişki, kaynaksız iddia, güncel olmayan karar ve indeks dışı sayfa kontrolü yap. Eksikleri kaydet; yapılmamış işi tamamlanmış gösterme.

### Projeye özgü kayıt standardı

Yeni bir PDF şartı `REQ` kimliği ve sayfasıyla, ürün kabul önerisi `FR` kimliğiyle, ekip kararı karar kaydında tutulur. [PDF]/[EKİP KURALI]/[ÖNERİ]/[AÇIK] etiketleri karıştırılmaz. Bir kaynak yeni sürüm alırsa eski kaynak korunur, yeni sürüm ve etkisi kaydedilir. Çalışma sonunda en az amaç, değişen bilgi, kullanılan beceri ve doğrulama sonucu günlüğe eklenir.

Wiki kullanımı somut kanıt bırakmalıdır: ilgili sayfalara başvurulması, etkilenen sayfaların güncellenmesi ve değişiklik yoksa bunun gerekçesi. Yalnız “wiki okundu” yazısı yeterli değildir.

## Superpowers kullanımı

Resmi kaynak: [obra/superpowers](https://github.com/obra/superpowers). Her üye kendi asistan ortamında paketin kurulu/etkin olduğunu ve becerilerin okunabildiğini doğrular. Kurulum yöntemi kullanılan araca göre resmi kaynaktan seçilir; bu depoya global kullanıcı yolları veya bağımlılıklar kopyalanmaz.

| Durum | Kullanılacak beceri |
| --- | --- |
| Oturum başlangıcı | `using-superpowers` |
| Yeni tasarım veya davranış kararı | `brainstorming` |
| Çok adımlı uygulama planı | `writing-plans` |
| İleride kod geliştirme | İşe göre `test-driven-development`, uygun plan yürütme becerisi |
| Hata veya beklenmeyen sonuç | `systematic-debugging` |
| Tamamlandı/çalışıyor iddiası | `verification-before-completion` |
| Büyük değişikliğin incelemesi | `requesting-code-review`; geri bildirimde `receiving-code-review` |

Becerinin kendi `SKILL.md` talimatı okunur ve işe uygulanır. Belge işinde ilgisiz kod akışları çalıştırılmaz. Proje kuralları, kullanıcının yalnız dokümantasyon sınırı ve geliştiricilerin merge yasağı korunur. Beceri kullanmak kodlama veya uzak işlem yetkisi oluşturmaz.

Beceri erişilemiyorsa adı, eksiklik ve etkisi günlüğe yazılır; kullanılmış gibi bildirilmez. İlgili uygulama işi sürdürülmeden kurulum/erişim sorunu bildirilir. Bu aşamada dokümantasyon için uygulama testi veya kod iskeleti üretilmez.

## AI açıklaması ve akademik sorumluluk

**[PDF, s. 3]** AI araçları destek amacıyla kullanılabilir; hangi aracın hangi amaçla kullanıldığı belgelenmelidir. Her üye tasarım ve kodun herhangi bir kısmını açıklayabilmelidir. Dış kaynaklardan intihal diskalifiye nedenidir.

| Tarih | Araç / yöntem | Kullanım amacı | Etkilenen çıktılar | İnsan kontrolü |
| --- | --- | --- | --- | --- |
| 2026-12-04 | OpenAI Codex; LLMWiki yöntemi; Superpowers | PDF analizi, README/wiki, ekip ve ajan kurallarını oluşturma | README, CONTRIBUTING, AGENTS, wiki, PR şablonu | Ekip incelemesi bekliyor; kaynak sayfaları ve bağlantılar teknik olarak kontrol edilir |
| 2026-12-07 | Claude (Anthropic), Claude Code | Java kodu, JUnit testleri, PlantUML diyagramları, İngilizce tasarım dokümanı taslağı, README/wiki güncellemesi | `pom.xml`, `src/`, `docs/`, README, wiki | Ömer tarafından talep edildi; ekip incelemesi ve her üyenin kendi bölümünü açıklaması bekliyor |
| 2026-12-08 | OpenAI Codex; LLMWiki; Superpowers | Tamamlanma analizi, kaynak/kod karşılaştırması, mevcut testleri ve hata senaryolarını çalıştırma | Wiki inceleme raporu, indeks, gereksinim/teslim durumu ve günlük; geçici doğrulamalar `target/audit/` altında | Bulgular ekip incelemesine açık; ürün kodunda düzeltme yapılmadı |
| 2026-12-09 | OpenAI Codex ve Codex inceleme ajanı; LLMWiki; Superpowers | İki incelemenin bulgularını yeniden üretme, kod denetimi ve düzeltme, regresyon testleri, Maven/JAR ve UML doğrulaması | Java kodu ve testleri, `pom.xml`, README, DESIGN, beş PlantUML/PNG ve wiki kayıtları | Teknik AI incelemesi yapıldı. Bağımsız ekip üyesinin incelemesi ve üç üyenin açıklama kontrolü açık |
| 2026-12-09 | OpenAI Codex; LLMWiki; Superpowers | Observer sırasında bakım hatasını yeniden üretme, iki hareket yönü ve kapı açılışı için düzeltme, regresyon ve Maven/JAR doğrulaması | State kodu, Observer arayüz belgesi/testleri, README, DESIGN ve wiki | İnsan ekip incelemesi açık |

Bu satır gelecekteki kod üretimini kapsamaz. Her yeni kullanımda gerçek araç, amaç, tarih ve çıktılar eklenir; model sürümü bilinmiyorsa uydurulmaz. Harici kod, görsel veya metin kullanılırsa kaynağı ve kullanım koşulları ayrıca kaydedilir.

## Çalışmayı devretme

Çalışma kaydı şu bilgileri içermelidir: görev ve kişi/araç; okunan kaynaklar; değişen dosyalar ve kararlar; kullanılan Superpowers becerileri ve etkileri; yapılan doğrulama ve eksikler; sıradaki iş ve sahibi. PR bu kayda bağlantı vermelidir. Son teslim öncesi üç üye birbirinin bölümünü açıklayarak bilgi paylaşımını kontrol eder.

İlgili sayfalar: [Kaynak kayıtları](sources/README.md), [çalışma günlüğü](log.md), [katkı sözleşmesi](../CONTRIBUTING.md).
