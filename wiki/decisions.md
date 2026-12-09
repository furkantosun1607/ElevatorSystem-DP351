# Kararlar, varsayımlar ve açık sorular

Karar verildiğinde tarih, karar sahibi, gerekçe ve etkilenen gereksinimler eklenir. Bir karar değişirse eski kayıt silinmez; yeni kararın neyin yerine geçtiği belirtilir. Bu başlangıç kaydı **4 Aralık 2026** tarihli kullanıcı isteğine dayanır.

## Geçerli çalışma kararları

| Kimlik | Karar | Dayanak / sahibi | Etki |
| --- | --- | --- | --- |
| D-001 | Şimdilik yalnız dokümantasyon; kod ve iskelet yok. | Kullanıcının açık talebi | Yeni açık talebe kadar uygulama başlatılmaz. |
| D-002 | Proje bilgisi depodaki Markdown wiki’de tutulur. | Kullanıcı wiki istedi; depoda sürümleme uygulama tercihi | Bilgi aynı değişiklik içinde güncellenebilir; ayrı Wiki servisi kurulmaz. |
| D-003 | LLMWiki ve ilgili Superpowers kullanımı zorunludur. | Kullanıcının açık talebi | [AI süreci](ai-workflow.md) ve AGENTS sözleşmesi uygulanır. |
| D-004 | Geliştiriciler yalnız `dev` dalına push eder; merge yapmaz. | Kullanıcının açık talebi | Merge işi depo sorumlusundadır; teknik korumalar ayrıca uygulanır. |
| D-005 | Asansör simülasyonu çalışma konusu kabul edilir. | Asistanın depo adından çıkardığı varsayım; kullanıcı onayı/resmi bildirim kanıtı değil | REQ-21 bu varsayıma bağlıdır. |
| D-006 | Türkçe çalışma dokümanı, İngilizce video. | Doküman dili kullanıcı diline göre asistan tercihi; video dili PDF şartı | Teslim dokümanı için başka dil zorunluluğu görülmedi. |
| D-007 | **D-001’in yerine geçer:** kodlama başladı; kod, testler, UML ve tasarım dokümanı taslağı `dev` dalına eklenir. | 7 Aralık 2026, ekip üyesi Ömer’in açık talebi (kod + UML + doküman, bu depoya `dev`) | Kod ekibin incelemesine açıktır; her üye kendi bölümünü açıklayabilmelidir. |
| D-008 | Java 17 + Maven, CLI arayüz; State, Mediator, Strategy, Observer’ın dördü de kullanılır. Tick tabanlı zaman modeli, 10 kat/3 asansör varsayılan, LOOK hareket kuralı. | 7 Aralık 2026, Ömer’in seçimi (Java); desen ve model ayrıntıları AI önerisi, ekip onayı bekliyor | Q-04, Q-05, Q-06 ve Q-07 için önerilen kapanış; ekip itiraz ederse yeni kayıtla değiştirilir. |
| D-009 | Teslim edilecek tasarım dokümanı İngilizce: [docs/DESIGN.md](../docs/DESIGN.md). Wiki Türkçe kalır. | 7 Aralık 2026, AI önerisi | D-006’yı teslim dokümanı için netleştirir. |
| D-010 | Kat düğmesi ilk basıştan hizmete kadar tek açık çağrı üretir. Bakım kabine ait hedefleri iptal eder ve kat çağrılarını zaman damgasıyla korur. Benchmark aynı basışları oynatır, birleşen/karşılanan/bekleyen sayılarını ve tamamlanmayı gösterir. | 9 Aralık 2026, AUDIT-01’de uygulandı; ekip incelemesi açık | D-008’in çağrı modeli ve ölçüm tanımını somutlaştırır. [Denetim kanıtı](project-review.md) |
| D-011 | `ElevatorObserver` kendi aboneliğini yönetebilir veya gözlemlediği kabini bakım moduna alabilir. Bakım bildirimi iç içe iletilebilir. Tick, bakımdan çıkış ve yeni çağrılar bildirim dışında yapılır. | 9 Aralık 2026, AUDIT-02 düzeltmesi; ekip incelemesi açık | D-010’un bakım kuralını Observer çağrıları için netleştirir. Eski durum, bakım sonrası hareketi veya varışı sürdüremez. [Denetim kanıtı](project-review.md) |

## Açık sorular ve kapanış kanıtı

| Kimlik | Konu | Kim kapatacak? | Gerekli kanıt |
| --- | --- | --- | --- |
| Q-01 | Üç üyenin adı/GitHub hesabı, resmi grup ve temsilci kim? | Ekip/temsilci | Group Assignment doğrulaması ve güncel ekip tablosu |
| Q-02 | Asansör konusu resmen bildirildi mi? | Temsilci | 12 Kasım tarihli konu bildirimi veya ders sistemindeki kayıt |
| Q-03 | 10 Aralık tesliminin saati, kanalı ve güncel ek duyurusu var mı? | Temsilci | Ders sistemi kaydı; PDF saat belirtmiyor |
| Q-04 | Hangi dil/sürüm, CLI veya GUI kullanılacak? | Üç üye | Açıklanabilirlik, süre ve araç erişimi gerekçeli karar |
| Q-05 | En az üç olmak üzere hangi desenler gerçekten kullanılacak? | Üç üye | [Desen değerlendirmesi](patterns.md), problem ve trade-off gerekçesi |
| Q-06 | Kat/asansör sayısı, zaman modeli, kapı/çağrı kuralları nedir? | Üç üye | Onaylı davranış ve uç durum senaryoları |
| Q-07 | Verim hangi ölçütle değerlendirilecek; eşitlik nasıl bozulacak? | Yönlendirme görevinin sahibi | Ölçüm tanımı, karşılaştırma girdileri ve kabul ölçütü |
| Q-08 | Uzak `dev` ve `main` mevcut. Teknik korumalar ve değerlendirici erişimi nasıl doğrulanacak? | Depo sorumlusu | [Ayar kontrol kaydı](team-workflow.md) ve değerlendirici erişim denemesi |
| Q-09 | Projeyi benzer gruplardan ayıran özellik/tasarım ne? | Üç üye | Süreyi aşmayan özgünlük gerekçesi; REQ-19 |
| Q-10 | Lisans, doküman teslim biçimi ve son video bağlantısı? | Depo sorumlusu/temsilci | Son teslim kaydı; lisans ve paylaşım kararı |

Java 17 CLI, dört desen ve tick modeli D-008’in çalışan uygulamasında yer alıyor. Q-04–07 bu tercihlerin insan ekip onayını ve ölçüm yorumunu izler. Yazılım doğrulama kanıtı denetim raporunda yer alır.

İlgili sayfalar: [Özet](overview.md), [gereksinimler](requirements.md), [ekip](team-workflow.md), [günlük](log.md).
