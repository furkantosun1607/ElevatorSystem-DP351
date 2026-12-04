# Ödev PDF’sinin analizi

Kaynak: [SRC-001, Design Patterns Term Project](Design_Patterns-Term_Project-CSE351.pdf), 3 sayfa. İnceleme: 4 Aralık 2026. Bu sayfa kaynak özetidir; uygulanmış özellik veya tasarım onayı değildir.

## Sayfa bazında içerik

| Sayfa | İçerik | Projeye etkisi |
| --- | --- | --- |
| 1 | Üç kişilik ekip, konu bildirimi, en az üç desen, ilk altı proje seçeneği | Konuyu temsilci bildirir; önerilen desen listeleri bağlayıcı değildir. |
| 2 | Son dört seçenek; 10. seçenek asansör simülasyonu; desen/fonksiyon/doküman/uygulama şartları ve teslimler | Çoklu asansör, kat talebi ve yönlendirme; UML ve rol-sınıf eşlemesi gerekir. |
| 3 | Video devamı, grup bilgisi, notlandırma, akademik dürüstlük, AI kullanımı ve geç teslim | Üç üye konuşur; AI açıklanır; her üye her kısmı açıklayabilir. |

PDF toplam on özelleştirilebilir seçenek sunuyor: çizim editörü, restoran, ödeme, ATM, bulut depolama, UI kütüphanesi, yorumlayıcı, oyun, onay iş akışı ve asansör kontrolü. Bu depo için asansör seçeneği depo adına dayalı çalışma varsayımıdır; diğer seçenekler ürün kapsamına dahil edilmemiştir.

## En önemli ayrımlar

1. **En az üç desen zorunlu; State/Mediator/Strategy/Observer dörtlüsü öneri.** Üç farklı kategoriden birer desen şartı yoktur.
2. **UML sadece bir çizim değildir.** Genel sınıf diyagramına ek olarak kullanılan her desen için ayrı sequence diyagramı gerekir.
3. **Desen adı saymak yeterli değildir.** Problem, tercih gerekçesi, alternatif ve ek maliyet; rollerin gerçek sınıflara eşlenmesi istenir.
4. **GUI şart değil.** Dil serbest, CLI kabul edilir. Belge belirli framework, veritabanı veya eşzamanlı çalışma modeli dayatmıyor.
5. **Testler opsiyonel ve bonus olabilir.** PDF’ye zorunlu test yüzdesi veya kapsama oranı eklenmemelidir.
6. **Video İngilizce, unlisted, en fazla 10 dakika.** Bütün üyeler kendi katkısını kendisi anlatarak konuşmalıdır.
7. **AI serbest ama açıklanmalıdır.** Yalnız kullanılan araçları yazmakla kalınmaz; her üye tüm teslimi açıklayabilmelidir.
8. **10 Aralık 2026 üç teslimin de tarihidir.** PDF’de saat yok; 12 Kasım konu seçimi tarihidir. Geç teslim kabul edilmez.

## Belgenin cevaplamadığı konular

Resmi grup üyeleri, konu bildirimi durumu, teslim saati/ayrıntılı kanalı, dil/sürüm, arayüz, bina boyutları, asansör sayısının kesin değeri, zaman adımı, kapı/kabin davranışı ve verim hedefi bu PDF’den çıkarılamaz. Bunlar [karar kaydında](../decisions.md) açıktır. Ekip kararları resmi ders şartı gibi gösterilmemelidir.

## Sonuçların işlendiği yerler

[Gereksinim matrisi](../requirements.md) resmi şartları ve kabul kanıtını; [desen sayfası](../patterns.md) aday değerlendirmelerini; [teslim sayfası](../delivery.md) video ve son kontrolü; [AI süreci](../ai-workflow.md) açıklama yükümlülüğünü içerir. [Wiki indeksine dön](../index.md).
