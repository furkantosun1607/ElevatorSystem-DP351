# Teslim ve video kontrolü

**8 Aralık 2026 incelemesi:** Kod/UML ve tasarım belgesi taslağı mevcut, 20 test geçti; bu durum nihai teslim onayı değildir. Video bağlantısı, gerçek üye/AI açıklamaları, temiz Maven paketleme ve teslim/erişim kanıtları açık. [Kanıtlar ve öncelikli bulgular](project-review.md).

## Resmi tarihler

**[PDF, s. 1]** Konu seçimi: **12 Kasım 2026**; yalnız ekip temsilcisi bildirir. **[PDF, s. 2-3]** Kod, tasarım dokümanı ve YouTube bağlantısı: **10 Aralık 2026**. Geç teslim kabul edilmez. Kaynak [ödev PDF’sidir](sources/Design_Patterns-Term_Project-CSE351.pdf).

PDF kesin saat, saat dilimi veya ayrıntılı yükleme arayüzü belirtmiyor. Temsilci ders sisteminden teyit eder. Bu sayfanın ekip içi tarihleri Europe/Istanbul’a göredir; resmi teslim saatini varsaymaz.

## Son teslim kontrol listesi

Kutular nihai kabulü gösterir; teknik parçaların mevcut olması insan incelemesi, erişim ve teslim kontrollerinin yapıldığı anlamına gelmez.

- [ ] Üç kişilik resmi grup, temsilci ve konu bildirimi doğrulandı. REQ-01/02.
- [ ] Çalışan, düzenli, uygun açıklamalı kod GitHub bağlantısı veya ZIP ile hazır. Bağlantının değerlendirici erişimi kontrol edildi. REQ-11/13.
- [ ] README’de gerçek ön koşullar, kurulum, derleme, çalıştırma ve varsa test komutları var; temiz ortamda denendi. REQ-12.
- [ ] En az üç desen için somut problem, gerekçe, alternatif ve ek maliyet anlatıldı. REQ-03/05.
- [ ] Eşleme tablosu kullanılan desenleri, rollerini ve gerçek sınıfları gösteriyor. REQ-10.
- [ ] Genel UML sınıf diyagramı ve kullanılan her desen için ayrı sequence diyagramı var; kodla uyuşuyor. REQ-08/09.
- [ ] Tasarım dokümanında özet, tüm desen açıklamaları, trade-off, tablo ve UML eksiksiz. REQ-07/14.
- [ ] Video İngilizce, YouTube’da unlisted ve en fazla 10 dakika. REQ-15.
- [ ] Problem, neden bu desenler ve çalışan sistemin canlı demosu videoda var. REQ-16.
- [ ] Üç üye de konuşuyor ve kendi yaptığı kısmı kendisi anlatıyor. REQ-17.
- [ ] AI araçları/amaçları ve diğer kaynaklar açıklanmış; herkes tüm tasarım/kodu açıklayabiliyor. REQ-18/19.
- [ ] Özgün özellik/tasarım açıklanmış; intihal kontrolü yapılmış. REQ-19.
- [ ] Kod, doküman ve video bağlantısı ayrı ayrı ders sistemine teslim edildi; kayıt alındı. REQ-20.

**[PDF]** Anlamlı unit testler bonus sağlayabilir; yokluğu tek başına resmi şart ihlali değildir. **[EKİP KURALI]** Geliştirme başladıktan sonra uygun doğrulama kanıtı tutulur; test yokken var denmez.

## Ekip içi takvim önerisi

Aşağıdaki tarihler **[ÖNERİ]** niteliğindedir; resmi ara teslim veya onaylanmış iş planı değildir. Şu anki dokümantasyon isteği kodlamayı başlatmaz. Yeni geliştirme yetkisi ve ekip kararı gelirse kalan süreye göre tekrar değerlendirilir.

| Tarih | Önerilen kontrol noktası |
| --- | --- |
| 4 Aralık | Gereksinimleri inceleme; üyeler/konu ve açık soruları netleştirme |
| 5-7 Aralık | Yetkilendirilirse küçük çalışan senaryo, desenler ve görev sahipliği |
| 8 Aralık | Entegrasyon, doğrulama, UML ve eşlemenin kodla karşılaştırılması |
| 9 Aralık | Üç üyeli prova, İngilizce video, erişim ve README denemesi |
| 10 Aralık | Ders sistemindeki gerçek saatten önce üç teslimin tamamlanması |

## Video akışı önerisi

**[ÖNERİ]** 0:00-1:00 problem ve amaç; 1:00-5:00 desenler, gerekçeler ve üyelerin katkıları; 5:00-8:30 canlı demo; 8:30-9:30 trade-off, sınırlamalar ve kapanış. Kalan süre teknik gecikmeler için tampon olur. Üç üye kendi katkısını kendisi anlatır; birinin konuşması diğerinin yerine sayılmaz.

Demo girdileri ve beklenen sonuçlar önceden kaydedilir. Video bağlantısı farklı bir oturumdan açılır; erişim testi için hesabın parolası veya gizli bilgileri paylaşılmaz.

## Son teslim kaydı

| Alan | Durum |
| --- | --- |
| Teslim edilen commit / sürüm | Henüz yok |
| Erişilebilir depo bağlantısı veya ZIP | Henüz teslim doğrulanmadı |
| Son tasarım dokümanı / UML bağlantıları | Henüz yok |
| YouTube unlisted bağlantısı, süre ve dil | Henüz yok |
| Üç konuşmacı ve anlattıkları bölümler | Henüz kaydedilmedi |
| Teslim eden, tarih/saat, ders sistemi teyidi | Henüz yok |

İlgili sayfalar: [Gereksinimler](requirements.md), [desenler](patterns.md), [AI açıklamaları](ai-workflow.md), [ekip](team-workflow.md).
