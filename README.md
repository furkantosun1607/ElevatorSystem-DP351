# ElevatorSystem-DP351

**CSE351 Design Patterns dönem projesi · 3 kişilik ekip · Asansör kontrol simülasyonu**

Bir binadaki birden fazla asansörün kat taleplerini karşılamasını ve yönlendirilmesini konu alan dönem projesi. Amaç, tasarım desenlerini somut problemlere uygulamak ve seçimlerin gerekçelerini çalışan bir simülasyonla göstermek.

> **Mevcut aşama: yalnızca dokümantasyon.** Uygulama kodu, proje iskeleti, bağımlılık veya çalıştırılabilir ürün henüz yoktur. Asansör konusu depo adından hareketle çalışma konusu kabul edilmiştir; resmi konu bildirimi ayrıca doğrulanacaktır.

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

GitHub korumaları henüz etkinleştirilmiş değildir. Bu belgeler tek başına push/merge yetkisini teknik olarak engellemez. [Ekip ve dal yönetimi](wiki/team-workflow.md), depo sahibinin uygulayacağı ayarları açıklar.

## Kurulum, derleme ve çalıştırma

Bu aşamada yalnızca belgeleri okumak için depoyu klonlamak yeterlidir:

```powershell
git clone https://github.com/furkantosun1607/ElevatorSystem-DP351.git
cd ElevatorSystem-DP351
```

Programlama dili, sürümü, arayüz ve bağımlılıklar henüz seçilmedi. Bu nedenle kurulum/derleme/çalıştırma/test komutları henüz mevcut değildir. Kodlama ayrıca yetkilendirildiğinde ve teknoloji kararı kaydedildiğinde bu bölüm gerçek, temiz ortamda doğrulanmış komutlarla güncellenecektir.

## Kapsam ve tasarım

PDF’nin 10. seçeneği birden çok asansör, kat talepleri ve verimli yönlendirme ister. **State, Mediator, Strategy ve Observer önerilir**; PDF bu dördünü zorunlu tutmaz. Kesin desen seçimi ve gerekçeleri [desen değerlendirmesinde](wiki/patterns.md), açık kararlar [karar kaydında](wiki/decisions.md) tutulur. GUI zorunlu değildir, CLI kabul edilir.

## Depoda ne var?

`README.md` giriş noktasıdır; `CONTRIBUTING.md` katkı sözleşmesini, `AGENTS.md` ajan talimatlarını içerir. `wiki/` proje bilgisini, kararları, görevleri ve çalışma kayıtlarını; `.github/pull_request_template.md` inceleme kontrol listesini barındırır. Ödevin değiştirilmemiş kopyası `wiki/sources/` altındadır.

Kaynak kod veya boş uygulama klasörleri oluşturulmamıştır. Lisans seçimi yapılmamıştır; dış kaynak kullanımı ve atıflar [AI/akademik dürüstlük kurallarına](wiki/ai-workflow.md) göre kaydedilir.
