# Block Survivors · Kiraz Köyü

Minecraft Java 1.21.11 için Fabric üzerinde çalışan tek oyunculu bir hayatta kalma arenası. Köyde tahta kılıçla başla, dalgaları atlat ve her seviyede üç karttan birini seç.

## Kurulum

Java 21, Fabric Loader 0.18.0 veya üstü ve Minecraft 1.21.11 ile uyumlu Fabric API gerekir. Eski Survivors sürümünü kaldırıp yeni JAR dosyasını mods klasörüne koy. Ana menüden **Kiraz Köyü → Oyna** seç. Harita modun içindedir.

Her turda yeni bir geçici dünya açılır. Ölümde ana menüye dönülür. Anka kartı ilk ölümcül darbede bir defa kurtarır. Turdaki eşya, yapı, kart ve XP sonraki oyuna aktarılmaz.

## Kontroller

| Tuş | Eylem |
| --- | --- |
| Sol tık | Kılıçla vur. Basılı tutarak üçlü seri yap. |
| Sağ tık | Yayı ger, bırakarak ateş et. |
| B | Patlayıcı Ok açıldıktan sonra ok türünü değiştir. Patlama için yayı en az yarıya kadar ger. |
| Q | Gürz kartını aldıktan sonra sıçra ve yere vur. Minecraft eşya atma tuşuna bağlıdır. |
| C | Hareket yönüne takla at. |
| V ve tekerlek | Kamera açısını değiştir ve mesafeyi ayarla. |
| 1, 2, 3 | Bir geliştirme seç. |
| R, X, Y | Kartları yenile, seçimi atla veya bekleyen ödülü aç. |

[58 geliştirme ve 9 büyü](GELISTIRMELER.md)

## Grafikler

Menüdeki ayar simgesine veya O tuşuna bas. Düşük ayar gölgelendiricileri tur süresince kapatır. Yüksek ayar ayrıca [Iris](https://modrinth.com/mod/iris), [Sodium](https://modrinth.com/mod/sodium) ve shaderpacks klasöründe Karma Shader Cartoon Style ZIP dosyasını gerektirir. Iris 1.10.4 ve Sodium 0.8.2 ile test edilmiştir.

Menüdeki oyun görüntüsünde X-Haider tarafından hazırlanan Karma Shader kullanıldı. Shader paketi dağıtıma dahil değildir.

## Derleme

JDK 21 ile proje klasöründe `gradle build` çalıştır. Derlenmiş mod build/libs altında oluşur. Geliştirme listesini güncellemek için `node tools/catalog.cjs` çalıştır.

Bu proje Mojang veya Microsoft ile bağlantılı değildir.
