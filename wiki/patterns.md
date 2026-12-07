# Desen değerlendirmesi ve eşleme

Kaynak: [ödev PDF’si](sources/Design_Patterns-Term_Project-CSE351.pdf), s. 2, seçenek 10 ve Project Requirements.

**[PDF]** State, Mediator, Strategy ve Observer bu seçenek için önerilir. Toplam en az üç desen zorunludur; dördünün tamamı zorunlu değildir. Kullanılan her desenin gerekçesi, alternatifleri, maliyetleri, rolleri, gerçek sınıfları ve sequence diyagramı bulunmalıdır.

**[ÖNERİ]** Dört adayın da aşağıdaki problemleri karşılayıp karşılamadığı değerlendirilsin. Henüz kesin seçim, sınıf tasarımı veya uygulanmış desen yoktur. Bu tablo kod iskeleti değildir; gerçek sınıf adları kodlama kararından sonra doldurulur.

| Aday desen | Problem ve olası katkı | Katılımcı rolleri | Gerçek sınıflar | Durum |
| --- | --- | --- | --- | --- |
| State | Asansör durumlarına göre izin verilen davranışları ayırmak | Context, State, ConcreteState | `Elevator`; `ElevatorState`; `IdleState`, `MovingUpState`, `MovingDownState`, `DoorsOpenState`, `MaintenanceState` | Uygulandı (D-008), inceleme bekliyor |
| Mediator | Asansörler ve çağrılar arasındaki koordinasyonu merkezileştirmek | Mediator, ConcreteMediator, Colleague | `ElevatorMediator`; `ElevatorController`; `FloorPanel`, `Elevator` | Uygulandı (D-008), inceleme bekliyor |
| Strategy | Yönlendirme algoritmasını değiştirip karşılaştırmak | Context, Strategy, ConcreteStrategy | `ElevatorController`; `DispatchStrategy`; `NearestCarStrategy`, `LeastBusyStrategy`, `EnergySavingStrategy` | Uygulandı (D-008), inceleme bekliyor |
| Observer | Durum değişikliklerini göstergelere bildirmek | Subject, Observer, ConcreteObserver | `Elevator`, `ElevatorController`; `ElevatorObserver`, `DispatchListener`; `FloorDisplay`, `ConsoleLogger`, `StatsCollector` | Uygulandı (D-008), inceleme bekliyor |

**Güncelleme (7 Aralık 2026):** Gerçek sınıflar, trade-off açıklamaları, sınıf diyagramı ve dört sequence diyagramı [docs/DESIGN.md](../docs/DESIGN.md) ve `docs/diagrams/` içindedir. Aşağıdaki ön değerlendirme tarihsel kayıt olarak korunmuştur.

## Gerekçe ve alternatif ön değerlendirmesi

Bu değerlendirmeler **[ÖNERİ]** niteliğindedir; ekibin nihai gerekçesinin yerine geçmez.

| Desen | Alternatif | Neden tercih edilebilir? | Maliyeti / dikkat noktası |
| --- | --- | --- | --- |
| State | Enum ve koşullu geçişler | Durum davranışları büyürse geçiş kuralları daha anlaşılır ayrılabilir. | Sınıf sayısı artar; küçük bir modelde koşullu geçişlerden daha karmaşık olabilir. |
| Mediator | Bileşenlerin birbirini doğrudan çağırması | Çoklu asansör koordinasyonu tek sorumlulukta toplanabilir. | Merkezde aşırı iş birikmesi ve büyük yönetici nesne riski vardır. |
| Strategy | Tek algoritma veya koşulla algoritma seçimi | Aynı senaryoya farklı atama kuralları uygulanabilir. | Ortak sözleşme ve tekrar üretilebilir ölçüm gerekir; tek algoritmada gereksiz soyutlama olabilir. |
| Observer | Ekranın periyodik sorgulaması veya doğrudan ekran çağrısı | Gösterge ile hareket mantığının bağlılığı azaltılabilir. | Bildirim sırası, abonelik ömrü ve yinelenen bildirimler yönetilmelidir. |

## Nihai desen kaydı için gerekenler

Seçilen her desen için çözülen somut problem, kategori, seçilen alternatif ve reddedilme nedeni, ek maliyet ve gerçek kod bağlantıları yazılmalıdır. Roller, gerçek sınıflarla eşlenmeli; davranışın gösterileceği senaryo ve doğrulama kanıtı eklenmelidir. Deseni sadece sınıf adında geçirmek kabul kanıtı sayılmaz.

Kullanılmayan aday “kullanılmadı” gerekçesiyle kaydedilir. Yeni desen eklenirse gereksinim eşlemesi, alternatif değerlendirmesi ve sequence diyagramı da eklenir.

## UML teslim koşulu

Genel sınıf diyagramı tüm sistem yapısını göstermelidir. Her **kullanılan** desen için katılımcılar arasındaki gerçek mesajlaşmayı gösteren ayrı sequence diyagramı hazırlanmalıdır. Örneğin dört adayın tamamı kullanılırsa bir genel sınıf diyagramı ve dört sequence diyagramı gerekir. Henüz hiçbir diyagram hazırlanmadı; kodla uyuşmayan hayali sınıflar çizilmez.

İlgili sayfalar: [Gereksinimler REQ-03/10](requirements.md), [karar kaydı](decisions.md), [teslim](delivery.md).
