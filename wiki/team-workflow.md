# Üç kişilik ekip ve dal yönetimi

Bu sayfadaki süreçler **[EKİP KURALI]** niteliğindedir. Dersin üç kişilik ekip şartı [REQ-01](requirements.md) kapsamındadır. Resmi grup dosyası verilmediği için üyeler uydurulmamıştır.

## Roller ve iş paylaşımı

| Rol | Kişi / durum | Sorumluluk |
| --- | --- | --- |
| Depo sorumlusu | Origin sahibi `@furkantosun1607`; başlangıç yetki noktası | Uzak depo ayarları, bağımsız inceleme sonrası merge, teslim sürümü |
| Ekip temsilcisi | Doğrulanacak; depo sorumlusuyla aynı kişi olduğu varsayılmaz | Resmi grup/konu bildirimi, ders duyurusu ve teslim takibi |
| Üye 1 | Resmi grup listesinden doldurulacak | Görev sahibi + başka üyenin işini inceleme |
| Üye 2 | Resmi grup listesinden doldurulacak | Görev sahibi + başka üyenin işini inceleme |
| Üye 3 | Resmi grup listesinden doldurulacak | Görev sahibi + başka üyenin işini inceleme |

Bu tablo ekibe dördüncü kişi eklemez; depo sorumlusu ve temsilci rolleri üç üyeden biri tarafından üstlenir. Herkesin katkısı ve video bölümü kaydedilir. İsimler ve gerçek GitHub kullanıcıları doğrulanınca tablo güncellenir.

**[ÖNERİ]** Daha sonra görevler (1) durum ve davranış, (2) talep/yönlendirme, (3) gösterim/entegrasyon başlıklarıyla paylaşılabilir. Bunlar modül veya sınıf tasarımı değildir. Her üye kendi parçasının dokümanını, doğrulamasını ve video anlatımını da üstlenir; tüm kodun açıklanabilirliği ortaktır.

## Dal ve yetki matrisi

| İşlem | Geliştirici | Depo sorumlusu |
| --- | --- | --- |
| `dev` üzerine kendi değişikliğini push | Evet, koordinasyon ve doğrulamayla | Evet |
| `main` üzerine doğrudan push | Hayır | Rutin işte hayır; yalnız ilk depo hazırlığı istisnası |
| `dev → main` PR açma / inceleme isteme | Evet | Evet |
| Herhangi bir merge / auto-merge | Hayır | İnceleme sonrası yalnız sorumlu; auto-merge kapalı |
| Force push / yayımlanmış geçmişi yeniden yazma | Hayır | Bu akışta hayır |
| Uzak dal silme veya koruma ayarını değiştirme | Hayır | Ayrı ve açık yönetim kararı gerekir |

`dev` ortak geliştirme dalıdır; `main` incelenmiş teslim adayıdır. Geliştiriciler başka uzak dal açmaz/push etmez; ihtiyaç varsa önce bu süreç güncellenir. Günlük komutlar [CONTRIBUTING.md](../CONTRIBUTING.md) içindedir.

## Paylaşılan dev dalında koordinasyon

1. Göreve başlamadan kimlik, sahibi, inceleyici, değişecek dosyalar ve kabul ölçütü kaydedilir.
2. Aynı dosyadaki eşzamanlı işi üyeler aralarında sıralar. Özellikle ortak wiki tabloları için kısa güncellemeler yapılır.
3. Commit’ten önce değişiklikler incelenir; push’tan hemen önce yalnız yerel/yayımlanmamış commit’ler `origin/dev` üzerine rebase edilir.
4. Çakışmada uzaktaki çalışmanın üzerine yazılmaz. İlgili sahiplerle çözülür ve tekrar doğrulanır.
5. Aynı anda tek `dev → main` entegrasyon PR’ı tutulur. Ortak `dev` üzerine yeni push gelirse PR kapsamı değişir; son içerik tekrar incelenir.
6. Sorumlu inceleme sırasında kısa süreli push duraklamasını ekibe bildirir. Merge sonrası ekip dalları yeniden fetch eder.

**Entegrasyon tercihi:** Sorumlu `dev → main` için geçmişi koruyan merge commit kullanır; paylaşılan `dev` dalını reset/rebase etmez. Squash/rebase ile iki dalın ortak geçmişini gereksiz ayrıştırma bu akışta kullanılmaz. `main` üzerinde ayrı geliştirme yapılmaz.

## GitHub korumalarının durumu

**9 Aralık 2026** — `git fetch origin` ile uzak `main` ve `dev` referansları doğrulandı. Dal korumalarının, yetkilerin ve değerlendirici erişiminin güncel durumu açık.

Depo sorumlusu aşağıdaki korumaların durumunu doğrular ve gerekiyorsa ayarları uygular.

- `main` için PR zorunluluğu, en az bir bağımsız onay, yeni push sonrası eski onayların düşmesi ve yorumların çözülmesi şartı.
- `main` ve `dev` için force push ve dal silmenin kapalı olması; `dev` üzerinde ortak doğrudan push akışını bozacak PR şartı konulmaması.
- Auto-merge kapalı; seçilen entegrasyon yöntemi için merge commit açık. Merge commit kullanıldığı için `main` üzerinde linear history şartı açılmamalı.
- CI henüz olmadığı için var olmayan bir status check zorunlu yapılmamalı; kontroller ileride gerçek iş akışı adlarıyla eklenmeli.
- Plan/hesap türü destekliyorsa `main` güncelleme yetkisi yalnız depo sorumlusuna sınırlandırılmalı; sıradan geliştiricilere yönetici/bypass yetkisi verilmemeli.

**Teknik sınır:** PR onayı şartı tek başına “yalnız sorumlu merge edebilir” kuralını sağlamaz. [GitHub dokümanına](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches) göre belirli aktörlere push kısıtlaması organizasyon depolarına bağlıdır; kullanılabilir korumalar plan ve görünürlüğe de bağlıdır. Origin bir kullanıcı hesabı altındadır; etkin plan ve ayarlar incelenmemiştir. Bu nedenle geliştiricilere merge yasağı şu anda ekip politikasıdır. Teknik olarak yalnız sorumlunun merge etmesi şartsa desteklenen organizasyon/rol düzeni ayrıca değerlendirilmelidir.

Doğrulama kaydı, ayarı uygulayan kişiyi/tarihi, aktif kuralları ve geliştirici yetkisiyle beklenen engellerin kontrol sonucunu içermelidir. Bu kanıt olmadan korumalar “etkin” olarak işaretlenmez.

## İlk görev kayıtları

| Görev | Sahibi | İnceleyici | Kabul ölçütü | Durum |
| --- | --- | --- | --- | --- |
| DOC-01: Kaynak analizi, README, wiki ve kurallar | AI desteği; insan onayı bekliyor | Ekipten atanacak | Belgeler, doğru kaynaklar ve sağlam bağlantılar | Belgeler hazır; ekip incelemesi açık |
| SETUP-01: İlk yayın, dev ve korumalar | Depo sorumlusu | Başka bir üye | Uzak dallar + ayar doğrulama kaydı | Dallar doğrulandı. Ayar kanıtı açık |
| DEC-01: Üyeler, resmi konu ve teknoloji kararı | Ekip/temsilci | Üç üye | [Açık soruların](decisions.md) kaynağıyla kapanması | Açık |
| AUDIT-01: Teslim öncesi denetim ve düzeltme | Kullanıcının açık talebiyle Codex desteği | Ekipten bağımsız üye atanacak | `src/`, Maven yapılandırması, README, DESIGN, UML ve ilgili wiki kayıtları. Önce yeniden üretim, ardından regresyon testleri, Maven/JAR ve belge doğrulaması | İnsan incelemesi bekliyor |
| AUDIT-02: Observer bildirimi sırasında bakım | Kullanıcının açık talebiyle Codex desteği | Ekipten bağımsız üye atanacak | Hareket durumları, Observer sözleşmesi, odaklı test ve ilgili belgeler. Her iki yönde ve kapı açılışında yeniden üretim, Maven ve JAR doğrulaması | İnsan incelemesi bekliyor |

İlgili sayfalar: [AI süreci](ai-workflow.md), [teslim](delivery.md), [günlük](log.md).
