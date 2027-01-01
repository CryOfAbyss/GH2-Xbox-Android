# GH2 v0.0.1 BETA

Based on Guitar Dream Engine, https://github.com/mbracali/prj-gd-engine

GH2 (Guitar Hero II, Xbox 360, title ID 415607E7) langsung main di
Android arm64, oleh CryOfAbyssTEAM. Basis: Guitar Dream Universal
Launcher 1.1.12 (`gd-engine-launcher/launcher-info.yaml`) dengan modul
gd02 1.1.12 (`gd-game-02/game-info.yaml`), dipotong menjadi GH2 saja.
Sistemnya sama persis sistem paten CryOfAbyssTEAM.

- Package `com.cryofabyssteam.gh2xbox`, label **GH2**, versionName
  **v0.0.1 BETA** (versionCode internal saja yang naik), landscape.
- Permission: panel Akses Penyimpanan **NANTI / IZINKAN**, folder
  `/storage/emulated/0/GH2-Xbox` (NANTI = folder aplikasi), panel
  File Game Diperlukan **PILIH FOLDER / IMPOR**. ISO Xbox 360 dibaca
  langsung di tempatnya (IMPOR via SAF / ISO di folder GH2-Xbox),
  tanpa disalin/diekstrak. ISO PS2 ditolak dengan pesan jelas. Siap
  (izin + ISO valid) = boot langsung tanpa panel/daftar game.
- Satu log: `GH2-Xbox/Logs/log.txt`. Save/settings di folder itu.
- Layout sentuh: gear transparan tanpa lingkaran tengah atas, D-pad
  Up/Down kiri, START pojok kanan atas posisi Pause Corner original,
  opacity bisa didrag (default 60%). Gear isinya **Graphics / UI /
  Cheats / Credits** (Graphics bisa di-scroll, pilihan tampil semua),
  memakai Enhanced Settings bawaan (Options > Enhanced Settings
  tetap ada).
- Cheats: 7 cheat original GH2 yang ada di modul — Unlock All, Air
  Guitar, Performance, Flaming Head, Eyeball Head Crowd, Monkey Head
  Crowd, dan Hyper Speed Off/1.25x/1.5x/1.75x/2x (1.5x = cheat
  native modul). Horse Head tidak ada di modul, tidak dipalsukan.
- Default Android: 720p, 60 FPS, FPS Counter On.
- APK tidak berisi data game. Guitar Hero © pemiliknya, tidak
  berafiliasi; pakai ISO Xbox 360 milik sendiri.

## Lisensi

PolyForm Noncommercial 1.0.0 + `LICENSE-ADDITIONAL-TERMS.md`
(keduanya ikut utuh di repo ini): nonkomersial, tanpa iklan/paywall,
source publik penuh, `CHANGES.md`, dan tanda
`Modified by CryOfAbyssTEAM on <date>` di tiap file yang berubah.

Based on Guitar Dream Engine, https://github.com/mbracali/prj-gd-engine

## Build (Android arm64 saja)

GitHub Actions workflow `Android` (manual dispatch), atau lokal:

```sh
bash scripts/decode-binaries.sh
GDUL_ABI=arm64-v8a bash gd-engine-launcher/scripts/build.sh android --force
```

Signing stabil lewat secret GitHub `GH2_KEYSTORE_BASE64`,
`GH2_KEYSTORE_PASSWORD`, `GH2_KEYSTORE_ALIAS` (nilai tidak lewat
chat/repo). Tanpa secret, workflow hanya mau fallback debug key
bila input `allow_debug_signing=true` dengan peringatan uninstall
trap: APK debug tidak bisa ditimpa APK signing stabil nanti, harus
uninstall dulu (save di folder GH2-Xbox aman).
