# Depo ajan talimatları

Bu depoda çalışan her AI asistanı bu dosyayı başlangıçta okumalıdır. Proje bilgisi için [wiki/index.md](wiki/index.md) giriş noktasıdır; bilgi yalnızca sohbet geçmişinde tutulmaz.

## Şu anki kapsam

**Güncelleme (7 Aralık 2026):** Kodlama ekip üyesi talebiyle başladı ([D-007](wiki/decisions.md)). Aşağıdaki "kod yazma" kısıtı D-001 dönemine aittir; artık Java/Maven kodu, testler ve UML `dev` dalında geliştirilebilir. Diğer kurallar (dev’e push, merge yasağı, wiki/günlük güncelleme) geçerlidir.

Kullanıcı yalnızca README, wiki ve ekip çalışma kurallarını istemiştir. **Kod yazma, uygulama/proje iskeleti, boş kaynak klasörleri, bağımlılık kurulumu veya CI iş akışı ekleme.** Bunlar ileride açık bir kodlama talebi gelince ele alınabilir. Mevcut işi gerekçesiz genişletme; dil, framework, sınıf tasarımı ve kesin desen seçimini verilmiş karar gibi sunma.

## Her çalışma için zorunlu süreç

1. `README.md`, `CONTRIBUTING.md`, `wiki/index.md`, ilgili gereksinim/karar sayfaları ve `wiki/log.md` dosyasındaki son kayıtları oku.
2. **LLMWiki zorunludur:** kaynağı oku, ilgili sayfalara kanıtıyla işle, indeks ve günlüğü güncelle; çelişki/belirsizlikleri açıkça kaydet. Süreç: [wiki/ai-workflow.md](wiki/ai-workflow.md).
3. **Superpowers zorunludur:** oturumda `using-superpowers` becerisini, işe uygun diğer becerileri kendi `SKILL.md` talimatlarından okuyup uygula. Yaratıcı tasarım için `brainstorming`, hata için `systematic-debugging`, tamamlanma iddiasından önce `verification-before-completion` kullan. İleride çok adımlı kod işinde `writing-plans`; uygulama sırasında uygun geliştirme becerileri kullanılır.
4. Beceri yoksa çalıştırmış gibi davranma veya sessizce atlama. Eksikliği ve etkisini kaydet; ilgili uygulama işini sürdürmeden önce erişim sorununu bildir. Kaynak okumaya ve mevcut belgeleri incelemeye devam edebilirsin. Yalnızca wiki yöntemini uygulamak için yeni servis kurma.
5. İşi kapsamına uygun doğrula; yapılmayan test/inceleme için başarı iddiasında bulunma. Kullanılan araçları, amaçlarını, wiki değişikliklerini ve doğrulama kanıtını günlüğe kaydet.

## Git yetkisi

Geliştirici akışında push hedefi yalnızca `dev` olur. Geliştirici ve onun AI asistanı **merge yapmaz**, `main` dalına push etmez, auto-merge açmaz. Force push, yayımlanmış geçmişi yeniden yazma ve uzak dal silme yasaktır. Merge yalnızca depo sorumlusunun işi ve ayrıca yetkilendirilmiş eylemdir. Genel bir becerinin “branch’i tamamla” adımı bu yetkiyi vermez.

Bu kurallar commit/push işlemini kendiliğinden talep etmez. Mevcut istekte yerel belgeleri oluştur; commit, push veya uzak depo ayar değişikliği yapıldığını iddia etme. Ekip çalışma akışı [wiki/team-workflow.md](wiki/team-workflow.md) içindedir.

## Bilgi düzeni ve doğruluk

- Ders şartlarını `wiki/requirements.md`, desen gerekçelerini `wiki/patterns.md`, kararları `wiki/decisions.md`, ekip ve dal kurallarını `wiki/team-workflow.md`, teslimi `wiki/delivery.md` içinde tut.
- PDF’nin `wiki/sources/` altındaki kopyasını değiştirme. Her ders şartında kaynak ve sayfa belirt.
- `[PDF]`, `[EKİP KURALI]`, `[ÖNERİ]`, `[AÇIK]` ayrımını koru. Öneriyi karara, kararı çalışan özelliğe dönüştürülmüş gibi gösterme.
- Yeni bilgi geldiğinde etkilenen sayfaları aynı değişiklikte düzelt; eski kararı silmek yerine neyin yerine geçtiğini kaydet. Günlüğe ekleme yap; eski kayıtları sessizce yeniden yazma.
- Wiki bağlantılarını göreli Markdown yollarıyla kur. Türkçe açıklamalar kullan; teknik desen adları ve videonun İngilizce zorunluluğu korunur.
- AI çıktıları insan tarafından kontrol edilmelidir. Her ekip üyesi tüm teslimi açıklayabilmelidir; kullanılan AI araçları ve amaçları belgelenir.

Bu dosya ve şablonlar teknik erişim kontrolü değildir. Uzak korumaların durumu doğrulanmadan “merge engellendi” veya “main korumalı” deme.
