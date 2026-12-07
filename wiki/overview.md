# Proje özeti

## Problem ve amaç

**[PDF, s. 2, seçenek 10]** Bir binadaki birden çok asansörü simüle etmek; kat taleplerini almak ve asansörleri verimli biçimde yönlendirmek. Ödev, tasarım desenlerinin gerçek bir ihtiyaca uygun kullanılmasını ve gerekçeli tasarım kararlarını değerlendirmektedir.

**[EKİP KURALI]** Depo adı `ElevatorSystem-DP351` olduğu için bu dokümantasyonda 10. seçenek çalışma konusu olarak alınmıştır. Temsilcinin resmi bildirim yapıp yapmadığı bilinmiyor; bu belge bildirim yerine geçmez.

## Hedeflenen davranış

**[ÖNERİ]** Kullanıcı kat çağrısı oluşturur; simülasyon isteği uygun asansöre yönlendirir. Kullanıcı asansörlerin durumunu ve taleplerin sonucunu izleyebilir. Ayrı yönlendirme yaklaşımları aynı senaryoda karşılaştırılabilir. Bunlar [fonksiyonel kabul önerilerinde](requirements.md) detaylandırılmıştır; mevcut özellik değildir.

**[AÇIK]** Dil, CLI/GUI seçimi, kat ve asansör sayısı, zaman modeli, kabin içi hedef girişi, kapı davranışı, öncelik ve verim ölçütü henüz belirlenmedi. Kaynak belge bunlar için kesin değer vermiyor.

## Bu aşamanın kapsamı

**Güncelleme (7 Aralık 2026):** [D-007/D-008](decisions.md) ile Java CLI simülasyonu, testler, UML ve tasarım dokümanı taslağı eklendi. Aşağıdaki paragraf ilk dokümantasyon aşamasını anlatır.

README, kaynak analizi, gereksinim listesi, desen değerlendirmesi, ekip kuralları, AI süreci, karar ve teslim kayıtları hazırlanır. Kullanıcının talebi gereği uygulama, iskelet ve bağımlılık oluşturulmaz. Sınıf adları ve mimari bu aşamada sabitlenmez.

## İlk geliştirme kapsamına ilişkin öneri

**[ÖNERİ]** Önce birkaç asansörlü tek bina, geçerli/geçersiz çağrılar, görünür durum değişimleri ve tekrar oynatılabilir bir demo üzerinde anlaşılır bir prototip hedeflensin. Teknik seçimler küçük ve açıklanabilir tutulmalı; GUI zorunluluğu olmadığı dikkate alınmalı.

Gerçek asansör donanımı, endüstriyel güvenlik sertifikasyonu, kullanıcı hesabı, bulut dağıtımı veya ödeme gibi ek işler önerilen ilk kapsamda yoktur. Özellik eklenmesi gerekiyorsa önce etkisi ve gerekçesi [karar kaydına](decisions.md) yazılır.

## Başarı ölçütü

Çalışan simülasyon, anlamlı en az üç desen, doğru UML ve eşleme, doğrulanmış README komutları ve bütün üyelerin açıklayabildiği İngilizce demo birlikte gerekir. Ayrıntılı resmi kontrol [gereksinim matrisindedir](requirements.md).

İlgili sayfalar: [Desenler](patterns.md), [kararlar](decisions.md), [teslim](delivery.md).
