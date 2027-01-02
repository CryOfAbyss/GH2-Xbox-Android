# CHANGES.md — GH2 v0.0.1 BETA (CryOfAbyssTEAM)

Based on Guitar Dream Engine, https://github.com/mbracali/prj-gd-engine

## 2027-01-02 — GH2 v0.0.1 BETA13: Autoplay tidak miss lagi, log pecah draw

Verdict NOTE 40 sesudah BETA12: belum seoptimal GH1 dan Autoplay
sering miss. Bedah log BETA12 (Sweet Child O' Mine Expert,
Autoplay + Hyper 2x: 801/998, miss 197): bot-nya sendiri tepat
jadwal, tapi bot itu input guitar-mode sedangkan player 1 dibuat
mengikuti mode sentuh terakhir (Joypad). Strum bot diabaikan
watcher Joypad dan pull-off HOPO tidak pernah bisa hit. Player 2
sudah dipaksa Guitar saat Autoplay, player 1 ketinggalan. Manual
sentuh, not, lane, dan chord BETA12 tidak diubah.

- **Autoplay mode benar**: saat Autoplay, player 1 dipaksa
  ControllerMode::Guitar persis player 2. Star Power deploy saat
  Autoplay tetap lewat pengecualian BETA10 (SELECT / tap bar
  skill). Lagu yang sama harusnya mendekati 998/998.
- **Log pecah draw**: baris sesi sekarang memecah draw CPU jadi
  `draw_world / draw_track / draw_hud / draw_ui / draw_other`
  (ms per frame) plus `uniform_kb / vertex_kb / texture_kb /
  created` per frame. BETA12 draw 12,6-13,5 ms dan persistent
  map hampir tidak menggeser, jadi optimize berikutnya diambil
  dari bagian terbesar di log ini, bukan micro-opt GL buta lagi.
  Isi gambar, urutan draw, dan kualitas tidak berubah; timer
  hanya membaca jam di batas bagian yang sudah ada.

## 2027-01-02 — GH2 v0.0.1 BETA12: baris panel bocor, chord tanpa telat, optimize

Verdict NOTE 40 sesudah BETA11: panel gear baru tampil persis
preview, tapi ada baris yang keluar dari panel (Particles nongol
di bawah panel saat scroll). Log BETA11 juga masih berat: draw
13-14 ms / ~700 draws, fps turun ke 38-an. Sekalian chord dempet
yang sulit kena barengan (laporan pemain GH1, akar yang sama ada
di GH2). Isi panel, not, lane, dan kualitas gambar tidak diubah.

- **Baris panel tidak bocor lagi**: baris Graphics sekarang
  di-clip beneran (scissor) di area lihatnya, bukan cuma ditutup
  rect sampai tepi panel. Scroll posisi mana pun, tidak ada
  kartu/label/chip di bawah tepi panel. Tap strip di bawah area
  lihat tidak lagi memilih chip baris yang tertutup.
- **Chord tanpa telat**: strum sentuh tidak ditunda 30 ms lagi
  menunggu jari kedua — jari pertama langsung strum, jari chord
  berikutnya dalam 90 ms melengkapi chord tanpa strum dobel, dan
  jendela chord dilebarkan 50 -> 80 ms (dua jempol manusia beda
  30-80 ms). Not tunggal tidak telat, chord dempet gampang kena.
- **Optimize draw**: uniform buffer persistent-mapped kalau
  driver mendukung (EXT_buffer_storage), jadi tidak ada
  map/unmap per draw lagi (~700x per frame). Kalau tidak
  mendukung, jalur lama persis seperti sebelumnya. Log menulis
  `render: uniform persistent map on/off` supaya jalurnya
  terbukti dari log. Urutan draw dan isi gambar tidak berubah.

## 2027-01-02 — GH2 v0.0.1 BETA11: panel gear baru RESUME + Autoplay optimize

Verdict NOTE 40 sesudah BETA10: semuanya aman, tapi Autoplay belum
sebagus GH1. User minta desain panel gear diperbarui (preview
disetujui): sidebar icon, tanpa X, RESUME seperti referensi, jangan
merah, buka panel otomatis pause seperti pencet START, icon asli
Google biar tidak burik. Tampilan FPS di-skip atas order user.
Not/lane/judgment tidak diganggu.

- **Panel gear baru persis preview**: sidebar kiri GH2 + versi +
  Graphics/UI/Cheats/Credits dengan icon asli Google Material
  Symbols (monitor/sports_esports/bolt/favorite, Apache 2.0,
  dirender dari SVG resmi 256px, bukan gambar ulang), header icon +
  judul + subjudul, baris kartu, chip aktif biru, scrollbar
  Graphics, Opacity slider, Credits atribusi persis. Isi panel sama
  persis seperti sebelumnya, tidak ada baris ditambah/dihapus.
  Panel tetap di rect 16:9 asli, tidak ikut melebar di Full Screen.
- **RESUME, bukan X**: tombol RESUME biru besar (icon play_arrow
  asli) di bawah sidebar. Buka panel di tengah lagu otomatis
  pause seperti pencet START; RESUME / tap gear lagi / tap di luar
  panel menutup panel dan resume lagu. Kalau lagu sudah pause
  manual sebelum panel dibuka, RESUME hanya menutup panel dan
  balik ke menu pause. Di menu tidak ada yang di-pause.
- **Autoplay optimize sebanding GH1**: bind uniform yang sama
  tidak diulang per draw (blok frame staged sama untuk semua draw
  satu frame + buffer uniform generik), mengurangi panggilan
  driver Mali per frame. Bot, not, urutan draw, dan kualitas
  gambar tidak berubah.

## 2027-01-02 — GH2 v0.0.1 BETA10: Star Power lolos Autoplay + optimize 800p

Verdict NOTE 40 sesudah BETA9: pause/SELECT/ACCEPT sudah fix
(pakai tombol atau engga), tapi SELECT tidak berfungsi dan skill
sulit diaktifkan tanpa UI Select; di 800p (sama kayak GH1) dapat
44 fps. Bedah log BETA9: sentuhan SELECT/bar skill terbaca semua
(27x touch select + 34x touch star meter saat autoplay=1) tapi nol
deploy — gerbang Autoplay membuang semua input pemain termasuk Star
Power. GH1 paten sudah punya pengecualiannya, GH2 belum. Log juga
membuktikan bottleneck-nya: draw CPU 19 ms dengan 905 draws,
present/fence kecil. Not/lane/judgment tidak diganggu, kualitas
gambar tidak dipotong.

- **Star Power lolos Autoplay kayak GH1**: fret/strum/whammy tetap
  milik bot, Star Power down+up diteruskan supaya SELECT, tap bar
  skill, dan tap luar lane deploy lagi saat Autoplay On (meter
  harus ready seperti semula).
- **Optimize draw sebanding GH1**: dua blok uniform per draw
  (material + object) sekarang ditulis dalam satu map, bukan dua
  map/unmap per draw (~1800 jadi ~900 per frame); cache state GL
  per draw (buffer, attrib pointer, sampler, slot tekstur kosong)
  supaya draw yang sama tidak mengulang bind yang sama di driver
  Mali. Isi gambar, not, dan urutan draw tidak berubah.

## 2027-01-02 — GH2 v0.0.1 BETA9: fix pause screen, Autoplay + optimize sebanding GH1

Verdict NOTE 40 sesudah BETA8: pause tetap tidak bisa di-touch,
ACCEPT tidak ada, SELECT seharusnya hilang saat pause lalu muncul
lagi sesudahnya. Bedah menemukan akar sebenarnya, kesalahan BETA8
sendiri: status pause dinyalakan hanya kalau screen = game_screen,
padahal saat menu pause terbuka screen sudah pindah ke
pause_screen (practice: pract_pause_screen, tutorial:
tut_pause_screen, konfirmasi: pause_confirm_*_screen). Jadi selama
pause statusnya selalu false dan fix BETA8 tidak pernah aktif.
Autoplay juga masih berantakan, tidak sebagus GH1. Not/lane saat
lagu jalan tidak diganggu.

- **Keluarga screen pause yang benar**: pause_screen,
  pause_confirm_quit/restart, pause_controller, pract_pause,
  tut_pause, practice_change_speed, dan audio/video settings dari
  pause. Sekali ini benar: ACCEPT muncul saat pause, SELECT hilang
  saat pause dan muncul lagi sesudahnya, tap item pause jadi klik
  menu. Log mencatat transisi `touch pause buka/tutup screen=...`.
- **SELECT pengaman kedua**: digerbang eksplisit tidak-pause.
- **Autoplay sebanding GH1**: jam lagu dikurangi buffer audio
  device seperti GH1 paten (sebelumnya GH2 tidak menguranginya,
  clock mendahului audio yang terdengar). Pacing swap/vsync/fence
  dan easing clock GH1 sudah masuk sejak BETA5; bot Autoplay
  sendiri tepat waktu seperti GH1.
- **Optimize + bukti log**: tombol touch tidak lagi alokasi tiap
  frame; log sesi sekarang berisi autoplay/no_fail dan rincian
  waktu frame (draw CPU, present/swap, fence GPU, jumlah draws)
  supaya sisa berantakan bisa dibuktikan dari log berikutnya.

## 2027-01-02 — GH2 v0.0.1 BETA8: fix pause + bar skill, SELECT + ACCEPT

Verdict NOTE 40 sesudah BETA7: menu pause dan bar skill masih sama
sulitnya. Bedah log BETA7 menemukan akar sebenarnya: lane tetap aktif
selama pause (track digambar di belakang panel pause), jadi input
tetap menganggap "di lagu" dan tap RESUME/QUIT berubah jadi fret,
tidak pernah sampai ke menu. Pelonggaran hitbox BETA5-BETA7 tidak
akan terasa di pause karena jalurnya tidak dilewati. Ini warisan
modul, fix-nya di sini. Not/lane saat lagu jalan tidak diganggu.

- **Pause jadi menu lagi**: input menghormati pause, tap item pause
  (RESUME/RESTART/AUDIO SETTINGS/VIDEO SETTINGS/QUIT) jadi klik menu
  seperti menu biasa.
- **SELECT di atas bar skill**: tombol SELECT tepat di atas Star
  Power meter kanan bawah, pencet = deploy Star Power saat jari
  nempel. Hanya tampil saat lagu jalan.
- **ACCEPT saat pause**: tombol ACCEPT kanan bawah hanya muncul
  saat menu pause terbuka, pencet = pilih item yang lagi highlight
  (navigasi tetap D-pad Up/Down).
- **Panel UI**: baris Select dan Accept On/Off di bawah Start, di
  atas Opacity (default On, ikut Opacity), persis preview.
- **Bar skill tidak dicuri lane**: rect meter persis gambarnya
  dicek sebelum lane; di luar rect itu lane/not seperti semula.
- **Log**: tap SELECT/ACCEPT dan status meter Star Power
  (ready/active) tercatat di log yang sama.

## 2027-01-02 — GH2 v0.0.1 BETA7: pause menu + bar skill gampang dipencet, log touch

Verdict NOTE 40 sesudah BETA6: semua item menu pause tetap sulit
ditekan, bar skill/Star Power juga sama susah. Log sesi 23:58 WIB
tidak punya baris touch, jadi tidak bisa membuktikan tap sampai di
mana. Ini warisan desain mouse-hit modul (hit = batas tinta teks
3D, klik saat jari diangkat), bukan ISO/display. Not/lane tidak
diganggu sama sekali.

- **Klik menu memilih item terdekat**: klik yang meleset dari pad
  hit tetap memilih item navigable terdekat dalam jangkauan jari
  (pusat item maks 300x80 unit), yang bertumpuk dimenangkan pusat
  terdekat. Hover tidak berubah.
- **Bar skill deploy saat nempel**: tap tepat di zona meter kanan
  bawah (di luar lane, lane tetap dicek duluan) deploy Star Power
  saat jari nempel seperti not, bukan menunggu diangkat. Tap di
  luar lane lain tetap aturan BETA6.
- **Log touch kumplit**: tiap tap menu (titik mendarat/angkat,
  kena/meleset, screen, item terpilih) dan tiap tap Star Power
  (meter/tap luar lane) satu baris di log yang sama.

## 2027-01-01 — GH2 v0.0.1 BETA6: Display Original / 18:9 / Full Screen, panel tidak ikut melebar, touch menu + Star Power fix kedua

Verdict NOTE 40 sesudah BETA5: touch menu (Enter/Exit dan lainnya)
dan jurus/Star Power masih belum fix. Audit lebih dalam: BETA5 hanya
melonggarkan batas geser (56 unit) dan pad hit, tapi tiga akar lain
tetap ada — (1) transisi layar menu Out+In masing-masing 500 ms dan
klik yang datang di situ hilang diam-diam, (2) klik menu hanya di
titik mendarat dan batal di atas batas geser, (3) zona tap Star Power
BETA5 sebagian besar tertutup tangkapan lane 0,6 jarak lane, jadi tap
jurus sering jadi fret atau tidak terjadi apa-apa. Not/lane tidak
diganggu sama sekali.

- **Klik saat transisi diantre**: klik menu yang datang saat layar
  berpindah dijalankan sesudah transisi selesai (yang terakhir saja,
  kedaluwarsa 2,5 detik), bukan hilang.
- **Tap menu tanpa batas geser**: drag satu jari di menu tidak punya
  fungsi lain; tap mencoba titik mendarat dulu, titik jari diangkat
  kalau meleset. Swipe dua jari tetap bukan klik, panel gear tetap
  aturan lama (drag scroll bukan tap).
- **Pad hit diperlebar**: item menu 44x30 unit (dulu 24x16), help bar
  Enter/Exit pad kanan 28 / vertikal 30 dan item bertumpuk
  dimenangkan pusat terdekat, bukan yang pertama di daftar.
- **Star Power tap di mana pun di luar lane**: jari yang mendarat di
  luar lane saat lagu adalah tap jurus saat diangkat (geser sampai
  90 unit), termasuk sambil jari lain menahan fret. Bertindak saat
  diangkat supaya swipe dua jari (pause/Star) tidak deploy duluan.
  Lane/not, judgment, dan hit window tidak diubah.

Verdict NOTE 40 sesudah BETA5: Original sama 16:9 ternyata sama
persis (gambar native GH2 Xbox 360 memang 16:9), dan di Full Screen
panel gear ikut melebar/melar. Order user: jadi Original, 18:9,
Full Screen; panel jangan ikut melebar. Preview panel Graphics
2436x1080: `preview/gh2-beta6-panel-preview.png` (game Full Screen
penuh tepi, panel di tengah ukuran asli, chip Display Original /
18:9 / Full Screen).

- **Original**: tampilan modul asli, gambar native 16:9 fit di
  tengah dengan bar hitam (NOTE 40: 1920x1080, bar 258 px/sisi).
- **18:9** (baru, menggantikan 16:9): rasio dikunci 18:9 fit di
  tengah, sedang di antara Original dan Full Screen, lebih lebar
  dari Original (NOTE 40: 2160x1080, bar 138 px/sisi). Pilihan
  tersimpan lama `16_9` dimigrasi ke `18_9`.
- **Full Screen** (default): gambar memenuhi window, FOV 3D
  melebar, seperti BETA4/BETA5.
- **Panel gear tidak ikut melebar**: panel selalu digambar di rect
  16:9 asli fit di tengah (`panelRect`) di ketiga mode, ukuran dan
  bentuk sama seperti Original; dim latar tetap memenuhi gambar
  game. Sentuh/mouse panel mengikuti rect panel itu, sentuh/mouse
  menu mengikuti rect gambar mode Display. Logika not/lane,
  judgment, dan hit window tidak diubah.

## 2027-01-01 — GH2 v0.0.1 BETA5: menu + Star Power gampang dipencet, Autoplay mengikuti Hyper 2x, pengaturan Display

Order user sesudah BETA4 fullscreen: kasih pengaturannya di panel,
Original / 16:9 / Full Screen, digabung ke BETA5 sebelum dispatch.
Preview panel Graphics 2436x1080:
`preview/gh2-beta5-display-preview.png` (baris Display sesudah
Resolution, chip Original / 16:9 / Full Screen, Full Screen aktif).

- Graphics sekarang 24 baris: Preset, Resolution, **Display**,
  Max FPS, dan seterusnya seperti semula; scroll tetap.
- **Original**: tampilan modul asli, gambar native 16:9 fit di
  tengah dengan bar hitam (NOTE 40: 1920x1080, bar 258 px/sisi).
- **16:9**: rasio dikunci 16:9 fit di tengah; karena gambar native
  GH2 Xbox 360 memang 16:9, di NOTE 40 hasilnya sama dengan
  Original. Tidak dipalsukan beda.
- **Full Screen** (default, perilaku BETA4 dipertahankan): gambar
  memenuhi window, FOV 3D melebar, canvas/menu/HUD/panel ke tepi.
- Pilihan tersimpan `ui_display` di enhanced.json, berlaku langsung
  frame berikut. Pemetaan sentuh/mouse mengikuti rect gambar di
  ketiga mode; logika not/lane, judgment, dan hit window tidak
  diubah. Log sesi mencatat `display=`.


Verdict NOTE 40 tambahan: Autoplay tidak bisa mengikuti Hyper 2x.
Audit: Hyper hanya faktor scroll gambar (tempo, audio, hit window,
dan jadwal Autoplay di waktu lagu tidak berubah), jadi yang tertinggal
adalah presentasi frame-nya. GH2 belum membawa tiga fix pacing GH1
paten: clock gambar mixer masih ease 5% tetap per frame (di FPS
tinggi/irregular tertinggal lalu mengejar terkuantisasi), pacing tidur
sebelum swap (swap meleset grid refresh 120 Hz), Unlimited mematikan
vsync (frame tidak phase-lock), dan fence GPU memblokir CPU sampai
1 detik. Di Hyper 2x jarak gambar per ms dobel, jadi hit Autoplay
terlihat tidak mengikuti not. Fix port persis GH1 BETA2/BETA6, dua
file (`audio/mixer.cpp` ease berbasis waktu konstanta ~50 ms;
`render/gl_device.cpp` swap dulu baru pacing, Unlimited Android tetap
vsync, fence poll saja). Not, lane, judgment, dan jadwal Autoplay
tidak diubah.



Verdict NOTE 40: Enter/Exit dan menu lain agak sulit dipencet,
kecuali not. Star Power (jurus/listrik) juga sulit dipencet:
tap meter cuma x 900-1200, y >= 430, kalah lane dan batal kalau
jari kedua ikut nempel; tap dua jari batal diam-diam kalau geser
lebih dari 22 unit atau mendarat lebih dari 250 ms terpisah.
Fix Star Power di `input/input.cpp` yang sama, lane/not tetap
dicek duluan dan tidak diubah:

- Zona tap Star Power di luar lane diperlebar: area bawah
  (y >= 380) kanan x 820-1280 dan kiri x <= 300 langsung deploy
  saat jari nempel, jari kedua tidak lagi membatalkan.
- Tap dua jari Star Power boleh geser sampai 56 unit dan
  mendarat sampai 400 ms terpisah; swipe dua jari (ambang 60)
  tetap menang dan tidak berubah jadi tap. Akar: not bertindak saat jari nempel dengan toleransi
0,6 jarak lane, sedangkan menu bertindak saat jari diangkat dan
batal diam-diam kalau jari geser lebih dari 22 unit (~33 px vertikal
di NOTE 40), batal kalau jari kedua ikut nempel dalam 250 ms, dan
hitbox menu adalah batas tinta teks persis dengan toleransi cuma
4 unit (~6 px). Fix tiga file (`input/input.cpp`,
`ui/script_classes.cpp`, `ui/panels.cpp`), sistem paten lain dan
sentuh not tidak diubah:

- Tap menu boleh geser sampai 56 unit (tetap di bawah ambang swipe
  dua jari 60, jadi swipe Up/Down menu tidak berubah jadi klik).
- Jari kedua yang ikut nempel tidak lagi membatalkan tap menu; tap
  pertama yang bertindak, pasangannya tidak klik dua kali.
- Toleransi hitbox item menu 24x16 unit, help bar Enter/Exit
  diperlebar; item bertumpuk tetap dimenangkan pusat terdekat.
- Panel gear tetap aturan lama (drag scroll bukan tap).

## 2027-01-01 — GH2 v0.0.1 BETA4: fullscreen tanpa bar hitam

Verdict NOTE 40 BETA2: tidak fullscreen, ada bar hitam kiri-kanan.
Akar: gambar 16:9 (1280x720) di-letterbox di tengah layar NOTE 40
2436x1080 (20,3:9), sisa 258 px tiap sisi hitam. Immersive/cutout
sudah sama persis GH1 paten, bukan nav bar. Fix dua file
(`render/renderer.cpp` pictureRect + pemetaan sentuh/mouse di
`app.cpp`), sistem paten lain tidak diubah:

- Layar lebih lebar dari 16:9: gambar memenuhi seluruh window.
  Kamera 3D track/venue memakai aspect viewport sehingga FOV
  melebar (tidak melar); canvas 2D/menu/HUD/panel gear direntangkan
  ke tepi layar seperti preview yang disetujui user.
- Pemetaan sentuh dan mouse mengikuti: sumbu x diskala lebar penuh
  window, supaya tombol/panel tetap kena persis di tempat tampilnya.
- Layar lebih sempit dari 16:9 tetap letterbox seperti semula.

## 2027-01-01 — GH2 v0.0.1 BETA3: No Fail + Autoplay di panel Cheats

Verdict NOTE 40 BETA2: ISO sudah kebaca; user minta No Fail dan
Autoplay seperti GH1. Mesin modul gd02 sebenarnya sudah mendukung
keduanya (enhanced key `no_fail`/`autoplay`, default Off), hanya
baris panel gear-nya yang belum ada. Delta satu file
(`gd-game-02/engine/src/app.cpp`), sistem paten lain tidak diubah:

- Panel Cheats sekarang 9 baris persis preview: Unlock All, Air
  Guitar, Performance, Flaming Head, Eyeball Head Crowd, Monkey Head
  Crowd, **No Fail**, **Autoplay**, Hyper Speed. Catatan Unlock All
  tetap tampil di bawahnya.
- No Fail On: rock meter tidak bisa menggagalkan lagu, lagu main
  sampai selesai. Autoplay On: game memainkan semua not sendiri.
  Keduanya berlaku mulai lagu berikutnya (sama seperti GH1) dan
  tersimpan di enhanced.json yang sama.

## 2027-01-01 — GH2 v0.0.1 BETA2: ISO kebaca + PILIH FOLDER asli

Verdict NOTE 40 BETA1: ISO tidak kebaca dan PILIH FOLDER tidak bisa,
padahal di APK original bisa. Akar + fix, sistem paten lain tidak diubah:

- `Xdvdfs.java`: urutan validasi dibalik persis probe native
  (`iso_probe.cpp` probeDisc: XDVDFS dulu, ISO9660 sesudahnya). ISO
  Xbox 360 XGD punya partisi video ISO9660 di awal (CD001 sektor 16);
  BETA1 menolak CD001 duluan sehingga ISO Xbox 360 asli tertolak
  sebagai "ISO PS2". Sekarang partisi XDVDFS + default.xex title ID
  415607E7 dicek dulu; penolakan PS2 hanya bila XDVDFS tidak ada.
  Anak kanan entri padding root juga tetap dijelajahi.
- `LauncherActivity.java`: PILIH FOLDER sekarang membuka picker
  folder asli (SAF `ACTION_OPEN_DOCUMENT_TREE`), folder dipilih dicari
  `.iso`-nya (kedalaman 4) dan divalidasi isinya; sebelumnya tombol
  ini hanya menukar folder aplikasi. IMPOR tidak lagi menolak dari
  akhiran nama, isi file yang divalidasi. Scan otomatis mencoba semua
  kandidat `.iso` di folder GH2-Xbox, GH2, dan Download satu-satu
  (sebelumnya hanya file pertama di GH2-Xbox). Baris path folder
  digabung ke teks panel supaya tampil utuh.

## 2027-01-01 — GH2 v0.0.1 BETA, delta dari Guitar Dream Engine

Basis persis: Guitar Dream Universal Launcher **1.1.12**
(`gd-engine-launcher/launcher-info.yaml`) + modul gd02 **1.1.12**
(`gd-game-02/game-info.yaml`, `engine/CMakeLists.txt`). Sistem
Android-nya sama persis GH1 v0.0.1 paten CryOfAbyssTEAM (repo GH1):
gear transparan tanpa lingkaran tengah atas, panel besar
Graphics/UI/Cheats/Credits bisa di-scroll, D-pad Up/Down kiri,
START pojok kanan atas, opacity drag default 60%, Hyper
Off/1.25/1.5/1.75/2, log kumplit satu file `Logs/log.txt`,
langsung landscape tanpa loading card/daftar game, izin
NANTI/IZINKAN teks utuh, signing stabil. Engine/gameplay/menu
original gd02, Enhanced Settings bawaan, GAMEPADS, save format,
dan renderer tidak diubah selain yang disebut di bawah. Tiap file
berubah bertanda `Modified by CryOfAbyssTEAM on 2027-01-01: ...`
di atasnya.

### Dipotong (hanya file perlu, Android arm64 saja)

- Repo ini hanya berisi `gd-engine-launcher/` (trim, tanpa modul
  game lain), `gd-game-02/` (trim: README, game-info, engine
  CMake/src/cmake/res icon+gear+font, build_android/build_common,
  tests/ui_stubs, lisensi third_party), `LICENSE` +
  `LICENSE-ADDITIONAL-TERMS.md`. Game gd-game-01/03..26, docs,
  tools, dan sumber desktop-only tidak ikut; build yang didukung
  repo ini Android arm64 saja.
- `gd-engine-launcher/games.yaml`: hanya `gd-game-02`; signature
  Xbox 360 (xdvdfs, title ID 415607E7) dari `game-info.yaml`-nya.
- `gd-engine-launcher/scripts/build.sh` / `verify_bundle.sh`:
  resep/cek modul game lain dibuang, tinggal gd-game-02 (+FFmpeg).

### Langsung main, tanpa daftar game

- `gd-engine-launcher/src/main.cpp`: Android auto-play
  `gd-game-02` + exit-after.
- `gd-engine-launcher/src/launcher.cpp`: tanpa flash daftar game;
  ISO kosong = picker ISO langsung, dipilih = save + main langsung;
  picker dibatalkan = dialog Indonesia (IMPOR LAGI / KELUAR);
  judul GH2; satu log `Logs/log.txt`; landscape sejak frame pertama
  (hint orientasi + window fullscreen non-resizable) dan tanpa
  loading card launcher (langsung game, layar hitam saja).
- `gd-engine-launcher/src/catalog.cpp`: scan ISO di folder
  GH2-Xbox; ISO `content://` tersimpan tetap dipakai.
- `gd-engine-launcher/src/module_host.cpp`: log game digabung
  (append) ke satu `Logs/log.txt`.

### Android shell + permission

- Package `com.cryofabyssteam.gh2xbox`, label GH2, versionName
  `v0.0.1 BETA`, arm64-v8a saja, langsung landscape, icon gambar
  CryOfAbyssTEAM persis (`drawable-nodpi/ic_launcher_cover.jpg`).
- Baru: `LauncherActivity.java` + `Xdvdfs.java`: panel Akses
  Penyimpanan NANTI/IZINKAN, folder
  `/storage/emulated/0/GH2-Xbox` (NANTI = folder aplikasi), panel
  File Game Diperlukan PILIH FOLDER/IMPOR, validasi ISO Xbox 360
  (partisi XDVDFS + default.xex title ID 415607E7; ISO PS2 ditolak
  dengan pesan jelas), ISO dibaca langsung tanpa disalin, siap =
  boot langsung tanpa panel, error = layar Indonesia detail.
- `platform.cpp` + `sdk/gd_module_shim.cpp`: save/settings/config
  di `/storage/emulated/0/GH2-Xbox/` bila folder itu benar-benar
  bisa ditulis (probe file nyata), kalau tidak folder aplikasi.

### Layout paten + gear kita

- `gd-game-02/engine/src/input/input.{h,cpp}`: tombol Up/Down/Start
  bawaan diganti layout paten persis: gear transparan tanpa
  lingkaran tengah atas, D-pad Up/Down kiri, START pill pojok kanan
  atas sejajar zona Pause Corner original. Lane touch lagu, meter,
  swipe, dan shake whammy tetap upstream. Selama panel gear
  terbuka sentuhan jadi tap panel/scroll/slider, bukan lane.
- `gd-game-02/engine/src/app.cpp`: gear membuka panel kita —
  **Graphics** (preset, Resolution 448p-2160p, Max FPS, AA, FSR,
  HDR, efek venue, FPS Counter; besar, bisa di-scroll),
  **UI** (Dpad Up/Down/Start On/Off + Opacity slider drag,
  default On/60%), **Cheats** (7 cheat original GH2 yang ada di
  modul: Unlock All, Air Guitar, Performance, Flaming Head,
  Eyeball Head Crowd, Monkey Head Crowd — toggle cheat native
  modul — plus Hyper Speed Off/1.25x/1.5x/1.75x/2x, 1.5x = cheat
  native; Horse Head tidak ada di modul, tidak dipalsukan),
  **Credits** (GH2 v0.0.1 BETA, CryOfAbyssTEAM + atribusi wajib).
  Unlock All: peringatan save, tap On dua kali untuk aktif.
  Log sesi kumplit (mulai/berkala 30 detik/panel ditutup/keluar
  bersih: FPS rata-rata/terendah/sekarang, frame terburuk,
  resolusi, Max FPS, window, refresh, GPU, setting Graphics/UI,
  opacity, cheat aktif) ke satu `Logs/log.txt`.
- `gd-game-02/engine/src/ui/enhanced_panel.cpp`: setting panel gear
  (`ui_dpad_up/down`, `ui_start`, `ui_opacity`, `ui_preset`,
  `cheat_hyper`) di enhanced.json yang sama; default Android
  720p/60 FPS/FPS Counter On. Enhanced Settings bawaan tetap ada.
- `gd-game-02/engine/src/ui/panels.cpp`: baris kredit GH2
  v0.0.1 BETA CryOfAbyssTEAM di awal credits roll; credits
  original utuh sesudahnya.
- `gd-game-02/engine/CMakeLists.txt`: gear + font panel ter-embed
  (`res/gh2_gear.png`, `res/gh2_font.ttf`, stb_truetype).

### Build / signing

- Workflow GitHub Actions Android-only arm64 (manual dispatch):
  decode binary `.b64` + verifikasi SHA-256, build
  `gd-engine-launcher/scripts/build.sh android`, audit APK
  (package/versionName/label/arm64/tanpa .b64/data game, modul
  gd-game-02 + FFmpeg ada), artifact `GH2-v0.0.1-BETA.apk`.
- Signing stabil dari secret GitHub `GH2_KEYSTORE_BASE64` /
  `GH2_KEYSTORE_PASSWORD` / `GH2_KEYSTORE_ALIAS`. Fallback debug
  key hanya bila input `allow_debug_signing=true`, dengan
  peringatan uninstall trap di log + ringkasan workflow.
