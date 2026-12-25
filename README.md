<!-- Kapak görselini bu satırın yerine ekleyebilirsin. -->

<h1 align="center">Block Survivors · Kiraz Köyü</h1>

<p align="center">
  Tahta bir kılıçla başla. Her dalgada güçlen. Köyü ne kadar süre savunabilirsin?
</p>

<p align="center">
  <img alt="Minecraft Java 1.21.11" src="https://img.shields.io/badge/Minecraft-1.21.11-538D49?style=flat-square">
  <img alt="Fabric Loader 0.18.0 ve üzeri" src="https://img.shields.io/badge/Fabric-0.18.0%2B-BE986B?style=flat-square">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-E0783A?style=flat-square">
  <br>
  <img alt="Sürüm 0.8.0-beta.4" src="https://img.shields.io/badge/S%C3%BCr%C3%BCm-0.8.0--beta.4-7865BC?style=flat-square">
  <a href="https://github.com/opsbest/Block-Survivals/stargazers"><img alt="GitHub yıldızları" src="https://img.shields.io/github/stars/opsbest/Block-Survivals?style=flat-square&amp;label=Stars&amp;color=F4CA55"></a>
</p>

<p align="center">
  <a href="#kurulum">Kurulum</a> ·
  <a href="#kontroller">Kontroller</a> ·
  <a href="GELISTIRMELER.md">Kartlar ve büyüler</a> ·
  <a href="#grafikler">Grafikler</a>
</p>

---

> [!WARNING]
> **Her tur sıfırdan başlar**
>
> Kiraz Köyü tek oyunculudur. Her oyun için geçici bir dünya açılır. Öldüğünde ana menüye dönersin. Eşyaların, kartların, XP’n ve köyde yaptığın değişiklikler sonraki tura taşınmaz.

## Kurulum

> [!IMPORTANT]
> Minecraft **Java Edition 1.21.11**, **Java 21**, [Fabric Loader](https://fabricmc.net/use/installer/) **0.18.0 veya üzeri** ve [Fabric API](https://modrinth.com/mod/fabric-api) gerekir. Köy haritası JAR dosyasına dahildir.

1. Minecraft 1.21.11 için Fabric profilini oluştur.
2. Profilin `mods` klasörüne uyumlu Fabric API dosyasını ve `survivors-0.8.0-beta.4.jar` dosyasını koy. Eski bir Block Survivors sürümü varsa kaldır.
3. Oyunu Fabric profiliyle aç. Ana menüden **Kiraz Köyü → Oyna** seç.

## Köyü savun

Kiraz ağaçlarının arasındaki patikalarda düşmanları peşine tak, taklayla aralarından sıyrıl ve kılıcının üçüncü vuruşuyla çevrendekilere saldır. Her seviye atladığında üç karttan birini seçerek dövüş tarzını değiştir.

- **58 geliştirme** — Ruh Çemberi ile yakındakilere otomatik vur veya Ok Yelpazesi ile kılıç serisini bir yaylım ateşiyle bitir.
- **9 büyü** — Kılıcını ve zırh parçalarını Netherit seviyesine getir. Her parça için üç büyüden birini seç.
- **8 farklı boss** — Bosslar rastgele sırayla gelir. Her dövüşün üç evresi vardır. Hücumdan önce yerde beliren işaretlere dikkat et.

> [!TIP]
> **İlk turda dene**<br>
> 2. seviyede Gürz’ü seçip <kbd>Q</kbd> ile kalabalığın ortasına in. 3. seviyede Patlayıcı Ok’u seçersen yayı en az yarıya kadar gererek alan hasarı verebilirsin.

## Kontroller

| Tuş | Eylem |
| --- | --- |
| Sol tık | Kılıçla vur. Üçlü seri için basılı tut. |
| Sağ tık | Yayı ger, ateş etmek için bırak. |
| <kbd>B</kbd> | Patlayıcı Ok açıldıktan sonra ok türünü değiştir. |
| <kbd>Q</kbd> | Gürz ile sıçrayıp yere vur. Minecraft’ın eşya atma tuşunu kullanır. |
| <kbd>C</kbd> | Hareket yönüne takla at. |
| <kbd>V</kbd> · Fare tekerleği | Kamera açısını değiştir · Mesafeyi ayarla. |
| <kbd>1</kbd> <kbd>2</kbd> <kbd>3</kbd> | Geliştirme kartı seç. |
| <kbd>R</kbd> · <kbd>X</kbd> · <kbd>Y</kbd> | Kartları yenile · Seçimi atla · Bekleyen ödülü aç. |

## Dil ve grafikler

Kiraz Köyü menüsünde ayar simgesine tıkla veya <kbd>O</kbd> tuşuna bas. **Dil / Language** bölümünden Türkçe veya English seç. Bu seçim yalnızca modun dilini değiştirir ve sonraki oyunlar için kaydedilir.

| Ayar | Gereksinimler |
| --- | --- |
| **Düşük** | Ek mod gerekmez. Tur boyunca gölgelendiriciler kapatılır. |
| **Yüksek** | [Iris](https://modrinth.com/mod/iris), [Sodium](https://modrinth.com/mod/sodium) ve profilin `shaderpacks` klasöründe `Karma Shader Cartoon Style.zip` gerekir. |

Yüksek ayar Iris 1.10.4 ve Sodium 0.8.2 ile test edildi. Menüdeki oyun görüntüsünde **X-Haider** tarafından hazırlanan **Karma Shader** kullanıldı. Shader paketi ayrı edinilir.

<details>
<summary><strong>Kaynak koddan derleme</strong></summary>

JDK 21 ve Gradle kuruluysa proje klasöründe şu komutu çalıştır.

```sh
gradle build
```

JAR dosyası `build/libs/` klasöründe oluşur. Kart listesini yeniden oluşturmak için Node.js ile `node tools/catalog.cjs` çalıştır.

</details>

---

<p align="center"><sub>Bağımsız bir Minecraft modudur. Mojang veya Microsoft ile bağlantısı yoktur.</sub></p>
