# TikTok Mob Spawner — Fabric 26.3 (Sunucusuz / Tek Oyunculu)

Bu mod, **MJ Launcher (Xiaomi 15T)** üzerinde sunucu kurmadan doğrudan **Tek Oyunculu** dünyada TikTok hediyeleri, takipler ve beğenilerle mob doğurmanı ve oyun ekranının sol üst köşesinde ödül listesini göstermeni sağlar.

## 1. Mod `.jar` Dosyasını Bilgisayarsız Derleme (Ücretsiz — GitHub Actions)
1. [github.com](https://github.com) üzerinde ücretsiz yeni bir depo (repository) oluştur.
2. Bu ZIP içindeki **tüm dosya ve klasörleri** (`.github` klasörü dahil) depoya yükle.
3. Depoda **Actions** sekmesine gir → **Build Fabric 26.3 Mod** iş akışının bitmesini bekle (~2 dk).
4. En alttaki **Artifacts** kısmından `tiktok-mob-spawner-26.3-jar` dosyasını indir ve içindeki `tiktok-mob-spawner-26.3-1.0.0.jar` dosyasını çıkar.

## 2. MJ Launcher'a Kurulum
1. MJ Launcher'da **Fabric 26.3** (Loader `0.19.5` veya üzeri) profili oluştur.
2. `mods` klasörüne şu iki dosyayı at:
   - `fabric-api-0.169.0+26.3.jar` (Modrinth veya CurseForge'dan)
   - `tiktok-mob-spawner-26.3-1.0.0.jar` (yukarıda indirdiğin mod)
3. Oyunu aç ve **Tek Oyunculu** dünyana gir. (Mod otomatik olarak `127.0.0.1:8765` portunu açar.)

## 3. Termux Python Scriptini Çalıştırma
```bash
pkg update && pkg install python -y
pip install TikTokLive
```
`tiktok_mc_fabric.py` içindeki `TIKTOK_USERNAME` satırını değiştir.
- **Test (yayın açmadan):** `python tiktok_mc_fabric.py --test`
- **Canlı yayın:** `python tiktok_mc_fabric.py`

## Notlar
- **Minecraft 26.x** sürümleri **Java 25** kullanır.
- Ödül tablosundaki yazıları değiştirmek için `TikTokHudClient.java` içindeki `REWARD_LINES` dizisini düzenleyebilirsin.
- `src/main/resources/assets/tiktokspawner/textures/gui/` klasörüne kendi hediye PNG ikonlarını ekleyip `graphics.blit(...)` ile çizdirebilirsin.
