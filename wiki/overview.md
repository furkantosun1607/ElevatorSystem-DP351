# Proje özeti

## Problem ve amaç

**[PDF, s. 2, seçenek 10]** Bir binadaki birden çok asansörü simüle etmek; kat taleplerini almak ve asansörleri verimli biçimde yönlendirmek. Ödev, tasarım desenlerinin gerçek bir ihtiyaca uygun kullanılmasını ve gerekçeli tasarım kararlarını değerlendirmektedir.

**[EKİP KURALI]** Depo adı `ElevatorSystem-DP351` olduğu için bu dokümantasyonda 10. seçenek çalışma konusu olarak alınmıştır. Temsilcinin resmi bildirim yapıp yapmadığı bilinmiyor; bu belge bildirim yerine geçmez.

## Simülasyon davranışı

Java 17 CLI’da kullanıcı kat veya kabin düğmesine basabilir, zamanı ilerletebilir, durumu ve taleplerin sonucunu izleyebilir. Üç strateji çalışırken değiştirilebilir. Benchmark aynı basış dizisinin üç stratejide nasıl sonuçlandığını gösterir. [Tasarım dokümanı](../docs/DESIGN.md)

Varsayılan bina 10 kat ve 3 kabindir. Bir kabin tick başına en fazla bir kat ilerler ve kapısı iki tick açık kalır. Bakım ve ölçüm davranışı D-010’da kayıtlıdır. **[AÇIK]** Q-04–07 için insan ekip onayı. [Kararlar](decisions.md)

## Bu aşamanın kapsamı

D-007/D-008 ile 7 Aralık’ta Java CLI, testler, UML ve tasarım dokümanı eklendi. 9 Aralık’ta kod denetlendi, regresyon testleri eklendi ve temiz Maven paketinden çalışan JAR doğrulandı. [Denetim raporu](project-review.md)

## İlk geliştirme kapsamına ilişkin öneri

**[ÖNERİ]** Önce birkaç asansörlü tek bina, geçerli/geçersiz çağrılar, görünür durum değişimleri ve tekrar oynatılabilir bir demo üzerinde anlaşılır bir prototip hedeflensin. Teknik seçimler küçük ve açıklanabilir tutulmalı; GUI zorunluluğu olmadığı dikkate alınmalı.

Gerçek asansör donanımı, endüstriyel güvenlik sertifikasyonu, kullanıcı hesabı, bulut dağıtımı veya ödeme gibi ek işler önerilen ilk kapsamda yoktur. Özellik eklenmesi gerekiyorsa önce etkisi ve gerekçesi [karar kaydına](decisions.md) yazılır.

## Başarı ölçütü

Çalışan simülasyon, anlamlı en az üç desen, doğru UML ve eşleme, doğrulanmış README komutları ve bütün üyelerin açıklayabildiği İngilizce demo birlikte gerekir. Ayrıntılı resmi kontrol [gereksinim matrisindedir](requirements.md).

İlgili sayfalar: [Desenler](patterns.md), [kararlar](decisions.md), [teslim](delivery.md).
