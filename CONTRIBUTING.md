# Katkı sözleşmesi

Bu kurallar üç ekip üyesi ve kullandıkları AI asistanları için zorunludur. Ayrıntılı yetki ve GitHub ayarlarının asıl kaydı [wiki/team-workflow.md](wiki/team-workflow.md) içindedir.

## Başlamadan önce

1. [Wiki indeksini](wiki/index.md), ilgili [gereksinimleri](wiki/requirements.md), [kararları](wiki/decisions.md) ve son [çalışma kayıtlarını](wiki/log.md) oku.
2. [Ekip tablosunda](wiki/team-workflow.md) görev sahibi ve inceleyiciyi belirle; çakışacak dosyalar için diğer üyeyle anlaş.
3. LLMWiki sürecini kullan; ilgili Superpowers becerisini yükle ve uygula. Yalnızca adını yazmak kullanım kanıtı değildir. [Süreç](wiki/ai-workflow.md).
4. **Mevcut yetki yalnızca dokümantasyondur.** Yeni ve açık bir kodlama talebi olmadan kod, uygulama iskeleti veya bağımlılık ekleme.

## Günlük Git akışı

Aşağıdaki örnek, depo sorumlusunun ilk commit’i oluşturup `main` ve `dev` dallarını uzak depoda yayımlamasından sonra geçerlidir. Bu hazırlık henüz yapılmış sayılmaz.

```powershell
git fetch origin
git switch dev
git status
git pull --rebase origin dev
```

Yerel `dev` henüz yoksa mevcut uzak dalı izle:

```powershell
git switch --track origin/dev
```

Temiz çalışma ağacıyla başla. Değişikliği incele, yalnızca kendi dosyalarını açıkça stage et ve anlamlı bir commit oluştur:

```powershell
git diff
git add README.md wiki/requirements.md
git commit -m "docs: gereksinim açıklamalarını güncelle"
git pull --rebase origin dev
git push origin dev
```

`git add` örneğindeki yolları gerçekten değiştirdiğin dosyalarla değiştir. `git add .` ile ilgisiz dosyaları topluca dahil etme. Rebase yalnızca henüz yayımlanmamış kendi commit’lerini güncel `origin/dev` üzerine taşımak içindir; yayımlanmış commit’leri amend/rebase etme. Push reddedilirse yeniden fetch/pull yap; **force push kullanma**. Çakışmayı ilgili dosyanın sahibiyle çöz; emin değilsen `git rebase --abort` ile geri dön ve koordinasyon iste.

## Push ve merge sınırı

- Push hedefi yalnızca `dev` olmalıdır. `main` ve teslim etiketlerine geliştirici push’u yasaktır.
- Geliştirici yerelde veya GitHub’da merge yapmaz; `git pull` yerine yukarıdaki `--rebase` akışını kullanır.
- `dev → main` PR’ı açılabilir veya mevcut açık PR güncellenir; birleştirmeyi yalnızca depo sorumlusu yapar. Aynı anda tek entegrasyon PR’ı tutulur.
- Auto-merge açılmaz, onay sonrası da geliştirici merge yapmaz. Başka dala veya başkasının çalışmasına müdahale edilmez.
- `git push --force`, `--force-with-lease`, uzak dal silme ve izinsiz yıkıcı sıfırlamalar yasaktır.

## Commit ve inceleme standardı

Commit başlıkları `docs:`, ileride `feat:`, `fix:`, `test:` veya `refactor:` ile başlar ve tek amacı açıklar. Örnek: `docs: Observer kararının alternatiflerini kaydet`.

PR açıklamasında gereksinim kimlikleri, değişikliğin amacı, ilgili wiki sayfaları, kullanılan Superpowers becerileri ve gerçek doğrulama çıktısı bulunur. [PR şablonu](.github/pull_request_template.md) kullanılır. En az bir başka ekip üyesi inceler. Kendi çalışmasına verilen kendi onayı yeterli değildir; sorumlunun kendi katkısını da başka üye inceler.

Doküman değişikliğinde bağlantılar, kaynak/sayfa referansları, durum etiketleri ve belgeler arası tutarlılık kontrol edilir. Kodlama başladıktan sonra değişikliğe uygun test/çalıştırma kanıtı da eklenir. Yapılmayan kontrol yapılmış gibi işaretlenmez.

## Tamamlanma ölçütü

- İlgili gereksinim karşılanmış, doğrulama kanıtı eklenmiş ve durum doğru işaretlenmiştir.
- Wiki, karar kaydı ve [çalışma günlüğü](wiki/log.md) günceldir.
- AI kullanımı [açıklama tablosuna](wiki/ai-workflow.md) yazılmıştır; katkı sahibi çıktıyı açıklayabilir.
- İlgisiz dosya, gizli bilgi ve doğrulanmamış başarı iddiası yoktur.
- Bağımsız inceleme yapılmıştır; açık yorumlar çözülmüştür. Merge kararı depo sorumlusunundur.

Kod, UML, video veya test henüz yokken bunların tamamlandığı yazılamaz. PDF’ye göre testler opsiyoneldir; ekip anlamlı testleri geliştirme standardı olarak benimser. Yalnızca doküman değişikliği için uygulama testi yazılmaz.
