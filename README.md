# ChessVision AI — Android başlangıç projesi

Bu proje Android Studio ile açılabilen bir Kotlin uygulama iskeletidir.
FEN pozisyonunu alır, Stockfish UCI motorundan en iyi hamleyi ister ve
hamlenin başlangıç/hedef karelerini yeşil daire ve okla gösterir.

## Önemli durum
Bu kaynak paketi Stockfish motorunun çalıştırılabilir dosyasını içermez.
Stockfish'in Android için uygun, cihaz mimarisiyle (ör. arm64-v8a) uyumlu
resmî derlemesini edinip `app/src/main/assets/engines/` klasörüne koymak
tek başına yeterli değildir: bu ilk iskelette motorun `filesDir/stockfish`
konumuna kurulması için asset kopyalama adımı da tamamlanmalıdır.
Bu nedenle motor dosyası eklenmeden analiz düğmesi hata mesajı verir.

## Android Studio
1. Android Studio'da bu klasörü aç.
2. Gradle senkronizasyonunu tamamla.
3. Android cihazda çalıştır.

## Mevcut kapsam
- FEN metni girerek pozisyon analizi.
- Stockfish UCI süreç bağlantısı için temel kod.
- Önerilen UCI hamlesini tahtada yeşil daire ve okla gösterme.

## Henüz eklenmeyenler
- Chess.com ekranını otomatik okuma.
- Görüntüden taş/tahta tanıma.
- Ekran üstü kayan pencere ve diğer uygulamaların üstüne çizim.
- Stockfish motorunun otomatik indirilmesi ve ABI seçimi.

Bu özellikler eklenmeden uygulama canlı Chess.com tahtasını otomatik analiz edemez.
