# QA protocol
Manual/device tests remain NOT RUN unless a result below explicitly says otherwise. Record date, device, Android/firmware, app version, mode, expected/actual and pass/fail. Do not record financial details or credentials.

## Banking matrix (repeat on both phones)
For BCA Mobile, Bank Jago, GoPay test baseline with app absent, standard idle, standard active, standard paused, enhanced active, enhanced auto-hide, enhanced paused with accessibility disabled. Verify launch/login and normal navigation; no actual transfer needed. If bank refuses, stop and use supported manual pause/disable or standard variant. Never bypass or conceal service status. Auto-hide is not equivalent to disabling accessibility. Re-enable manually only after leaving bank.

## Overlay
Check camera alignment, status bar, portrait/landscape, keyboard, notification shade, full-screen game, lock/unlock, touch outside overlay, rapid gestures, protected windows, permission revoked, service stop. Verify no invisible touch-blocking area.

## Reliability
Test screen off overnight, recent apps dismissal, battery saver, restart/unlock, notification listener reconnect, force stop (expected no automatic recovery), HyperOS autostart settings. Verify no restart loops.

## Features
Media play/pause/next/seek supported vs unsupported, charging/unplug, notification allowlist and redaction, burst events, Bluetooth permission denied, simultaneous timer/music, pause/resume.

## Performance
Use release build for final measurements. Compare matched baseline and enabled usage over 24h, same brightness/network/activity. Record battery percentage and Android battery stats; use `adb shell dumpsys meminfo com.pocoisland.app` for PSS (adjust package for flavor), Android Studio profiler and frame timing/Perfetto where available. Do not claim 120 FPS without measurements. Check idle CPU and no animation while screen off.

## Release gate
No unresolved banking blocker in chosen mode, no crash in routine use, no sensitive data persistence, permissions audited, performance measured, manual stop works. Document exceptions honestly.

## Status akhir uji dasar milestone 1 — 0.1.3

Implementasi standard overlay dan rangkaian uji dasar siap untuk review pengguna. Ini status proof of concept milestone 1, bukan pernyataan bahwa release gate di atas sudah terpenuhi. Milestone 2 belum dimulai.

| Pemeriksaan | Hasil terakhir | Bukti/batas |
| --- | --- | --- |
| Build APK utama, unit test, lint | PASS: build berhasil, 18 tes lulus, lint 0 error/11 warning | Hasil otomatis terakhir untuk kode 0.1.3; sesi lanjut hanya mengubah dokumentasi |
| Izin manual, Mulai, ketuk pulau, tombol Berhenti | PASS menurut pengguna | Pulau muncul/hilang dan status layanan sesuai |
| Pencabutan dan pemberian ulang izin | PASS menurut pengguna | Pencabutan menghentikan layanan; pemberian ulang tidak memulai otomatis |
| Kalibrasi portrait dan penyimpanan | PASS menurut pengguna: 6dp, mode kamera | Nilai bertahan setelah rotasi dan force stop/buka ulang |
| Landscape mengikuti kamera | Diterima pengguna setelah 0.1.3 | Perincian kedua arah dan sentuhan setelah rotasi belum dicatat terpisah |
| Homescreen, sentuhan luar, scroll, keyboard | PASS menurut pengguna | Skenario rutin yang dijelaskan pada catatan di bawah |
| Pemulihan setelah unlock | PASS menurut pengguna setelah 0.1.2 | Visibilitas saat terkunci sendiri tetap INCONCLUSIVE karena tema |
| Paksa berhenti/buka ulang | PASS menurut pengguna | Layanan tetap berhenti; bukan hasil reboot/proses dibunuh OS/semalam |
| BCA mobile, GoPay, Bank Jago | PASS terbatas menurut pengguna untuk idle, aktif, dan dihentikan manual | Pembukaan/penggunaan rutin yang dicoba, tanpa transaksi; bukan jaminan semua menu/versi/firmware |
| Tes instrumentasi | NOT RUN; APK tes berhasil dibangun | Dua tes belum dieksekusi karena instalasi USB masih dibatasi |
| Performa dan keandalan release | NOT RUN | PSS, baterai, FPS, ukuran release, reboot, semalam belum diukur |

BCA mobile dan Bank Jago tidak memiliki baseline sebelum pemasangan; myBCA tidak diuji. Tidak mengubah tema atau perlindungan sistem untuk memaksa overlay. Semua hasil fisik yang diberi label "menurut pengguna" berasal dari laporan pengguna, bukan screenshot atau pengamatan layar oleh agent. Detail historis berikut mempertahankan kondisi dan hasil pada saat langkah tersebut dilakukan; ringkasan ini merupakan status terkini.

## Hasil pengembangan milestone 1 — 6 Desember 2026 (WIB)

Host: Windows 11 x64, Android Studio AI-262.10968.63.2622.17032966, Java Studio 25.0.4.1, Gradle 9.4.1, AGP 9.1.1, Kotlin/Compose compiler 2.2.10, SDK 37, Build Tools 36.0.0. Aplikasi 0.1.0, standard, `com.pocoisland.app`. Pada tahap build awal belum ada pengujian emulator atau ponsel fisik. Pembaruan perangkat dan laporan pengguna dicatat terpisah di bawah.

| Pemeriksaan | Harapan | Hasil nyata |
| --- | --- | --- |
| Semua Markdown awal | Dibaca sebelum implementasi | PASS: AGENTS, START_CODEX, README, ROADMAP, ARCHITECTURE, PRD, TESTING |
| Git lokal/remote | Mengetahui kondisi awal | Folder awal tanpa .git; remote tidak mengembalikan refs. Git lokal diinisialisasi dengan origin yang diberikan pengguna; belum commit/push |
| Gradle di sandbox | Menjalankan alat | GAGAL: native-platform.dll tidak dapat dimuat; pengulangan di luar sandbox berhasil |
| ADB di sandbox | Membaca daftar perangkat | GAGAL memulai daemon; pengulangan di luar sandbox berhasil, daftar perangkat kosong |
| Validasi Java/Gradle | Versi kompatibel dapat berjalan | PASS: Gradle 9.4.1 berjalan dengan JDK Studio 25.0.4.1 |
| Scaffold awal + wrapper | Membuat APK awal | PASS: BUILD SUCCESSFUL, 3m 51s; bukan uji menjalankan APK blank di ponsel |
| Build + tes + lint pertama | APK, unit test, tanpa lint error | APK berhasil, 9 tes lulus; gabungan perintah GAGAL karena PropertyEscape di local.properties, 1 error/14 warning |
| Build + tes + lint setelah perbaikan | Kesalahan path dan API inset terselesaikan | PASS: BUILD SUCCESSFUL, 26s; 9 tes lulus, lint 0 error/9 warning. Satu warning konfigurasi backup kemudian diperbaiki; hasil final di bawah |
| Build final + lint setelah atribut backup dilengkapi | APK final berhasil dibuat | PASS: BUILD SUCCESSFUL, 13s. Laporan lint masih memakai hasil cache lama; laporan diperbarui secara eksplisit pada langkah berikutnya |
| Lint final tanpa cache tugas | Laporan sesuai source terakhir | PASS: BUILD SUCCESSFUL, 19s; 0 error/8 warning, semuanya tentang versi Gradle/plugin/dependensi yang lebih baru |
| Audit manifest gabungan + APK | Izin dan layanan sesuai lingkup | PASS: SYSTEM_ALERT_WINDOW, FOREGROUND_SERVICE, FOREGROUND_SERVICE_SPECIAL_USE, serta izin signature internal AndroidX untuk receiver. Tepat satu service non-exported, OverlayService. Tidak ada INTERNET, accessibility service, NotificationListenerService, media, atau izin membaca notifikasi |
| APK debug final | File APK tersedia | PASS: 10.741.057 byte (~10,24 MiB). Bukan ukuran release atau hasil pengukuran performa |
| Instalasi/izin/overlay pada realme | Sesuai checklist manual | NOT RUN: tidak ada perangkat terhubung |
| Bank, baterai, memori, FPS, HyperOS | Pengukuran pada perangkat | NOT RUN |

Perintah nyata, dari root proyek pada PowerShell dengan Java bawaan Studio. Path profil pribadi ditulis ulang memakai variabel agar panduan portabel:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$sdkPath = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$gradleCache = Join-Path $env:USERPROFILE '.gradle\wrapper\dists\gradle-9.4.1-bin'
$installedGradle = Get-ChildItem -LiteralPath $gradleCache -Filter gradle.bat -Recurse | Select-Object -First 1 -ExpandProperty FullName
# Validasi alat (menggunakan Gradle yang sudah ada):
& $installedGradle --version
# Scaffold awal:
& $installedGradle wrapper --gradle-version 9.4.1 --distribution-type bin :app:assembleStandardDebug --console=plain
# Implementasi milestone 1 (termasuk pengulangan setelah perbaikan):
.\gradlew.bat :app:assembleStandardDebug :app:testStandardDebugUnitTest :app:lintStandardDebug --console=plain
# Setelah perubahan manifest saja, tes logika tidak perlu diulang:
.\gradlew.bat :app:assembleStandardDebug :app:lintStandardDebug --console=plain
# Memperbarui laporan lint yang sempat memakai cache lama:
.\gradlew.bat :app:lintStandardDebug --rerun-tasks --console=plain
# Audit izin APK:
& (Join-Path $sdkPath 'build-tools\36.0.0\aapt2.exe') dump permissions .\app\build\outputs\apk\standard\debug\app-standard-debug.apk
# Koneksi perangkat:
& (Join-Path $sdkPath 'platform-tools\adb.exe') devices
```

Laporan lokal: `app/build/reports/tests/testStandardDebugUnitTest/index.html` dan `app/build/reports/lint-results-standardDebug.html`. XML tes: `app/build/test-results/testStandardDebugUnitTest/`. Empat tes reducer memeriksa izin ditolak, start/stop, error saat cleanup, dan kejadian terlambat. Lima tes geometri memeriksa density/inset, mode kamera, orientasi/layar kecil, density tidak valid, dan inset rusak. Tes murni ini tidak membuktikan perilaku WindowManager pada ponsel.

Peringatan scaffold: AGP membaca SDK XML yang lebih baru dan beberapa library native debug tidak dapat di-strip tanpa alat tambahan. Build tetap berhasil. Versi dependency lebih baru tersedia; tidak dinaikkan sekaligus selama proof of concept.

## Langkah manual milestone 1 di POCO X8 Pro Max

1. Sebelum APK terpasang, catat versi Android, versi lengkap HyperOS/nomor build, dan lakukan baseline bank di bawah. Jangan hapus instalasi yang sudah memuat data penting hanya demi baseline; jika sudah terpasang, tandai baseline tidak tersedia.
2. Aktifkan USB debugging sendiri, sambungkan kabel data, setujui dialog RSA, pastikan `adb devices` menunjukkan `device`. Pilih standardDebug lalu Run di Studio atau pasang APK dengan perintah README.
3. Buka PocoIsland tanpa izin overlay: status belum diberikan, Mulai tidak aktif, tidak ada overlay/layanan. Tolak atau keluar dari halaman izin: keadaan tetap aman.
4. Berikan izin secara manual di Settings. Kembali: status izin berubah, layanan belum otomatis dimulai. Tekan Mulai: pulau muncul, status layanan aktif.
5. Atur horizontal, vertikal, lebar, tinggi. Lepaskan slider; posisi tersimpan. Tutup/buka halaman atau putar layar; ukuran/posisi dibatasi layar. Coba font besar dan navigasi gesture/3 tombol. Pada API 26–29 frame pertama memakai estimasi status bar sebelum menerima WindowInsets; periksa tidak menghalangi navigasi.
6. Uji portrait/landscape, kamera, keyboard, notification shade, game layar penuh, serta sentuhan di luar kotak kecil pulau. Tidak boleh ada area layar penuh yang menangkap sentuhan. Mode kamera boleh dibatasi sistem; fallback di bawah status bar harus tetap tersedia.
7. Ketuk pulau: pulau dan layanan berhenti. Ulangi dengan tombol Berhenti di halaman, lalu aksi Berhenti pada notifikasi jika tersedia. Android 13+ tanpa izin notifikasi dapat menampilkan layanan hanya di Aplikasi aktif. Ulangi mulai/berhenti cepat; tidak boleh crash atau meninggalkan jendela transparan.
8. Dengan layanan aktif, matikan/kunci layar. Pulau harus dilepas, lalu muncul lagi setelah unlock selama layanan masih hidup. Cabut izin overlay melalui Settings: overlay dilepas, layanan berhenti, halaman menunjukkan izin belum diberikan. Izin yang diberikan ulang tetap memerlukan Mulai.
9. Coba recent-apps dismissal, battery saver, force stop, restart. Force stop/proses mati/restart tidak boleh memulai ulang layanan otomatis. Buka aplikasi lalu Mulai secara manual. Catat pembatasan firmware; jangan mengubah secure settings atau memakai bypass.
10. Uji layar yang memang menyembunyikan overlay: hormati penyembunyian sistem. Jangan mencoba menampilkan ulang secara paksa. Lanjutkan matriks bank hanya selama aplikasi bank mengizinkan.

## Matriks bank milestone 1

Lakukan sendiri, tanpa transaksi. Harapan tiap kondisi: aplikasi bank dapat dibuka, login normal, navigasi biasa. Catat hanya pass/fail atau pesan umum; jangan catat saldo, rekening, kredensial, OTP, atau screenshot.

| Aplikasi | Baseline PocoIsland belum terpasang | Standard terpasang, layanan berhenti (idle) | Standard overlay aktif | Standard dihentikan lewat Berhenti (paused untuk M1) | Izin overlay dicabut bila perlu |
| --- | --- | --- | --- | --- | --- |
| BCA mobile | NOT RUN: belum tersedia pada baseline awal | PASS terbatas: aplikasi berhasil dibuka menurut pengguna; nama kemudian dikonfirmasi | PASS terbatas: normal pada langkah overlay aktif menurut pengguna | PASS terbatas: tetap normal setelah Berhenti menurut pengguna | NOT RUN |
| Bank Jago | NOT RUN: belum tersedia pada baseline awal | PASS terbatas: berhasil dibuka menurut pengguna | PASS terbatas: normal pada langkah overlay aktif menurut pengguna | PASS terbatas: tetap normal setelah Berhenti menurut pengguna | NOT RUN |
| GoPay | PASS terbatas: berhasil dibuka menurut pengguna; login/navigasi belum dikonfirmasi | PASS terbatas: berhasil dibuka menurut pengguna | PASS terbatas: dibuka normal, pulau tetap terlihat menurut pengguna | PASS terbatas: tetap normal setelah Berhenti menurut pengguna | NOT RUN |

Jika bank menolak kondisi aktif, hentikan pengujian kondisi itu, tekan Berhenti dan/atau cabut izin lewat pengaturan resmi. Jangan menyamarkan status layanan. Standard M1 belum memiliki deteksi aplikasi bank atau pause otomatis. Enhanced/accessibility: N/A untuk APK ini, uji pada milestone terkait setelah review.

Template hasil perangkat:

| Tanggal/WIB | Perangkat + Android/firmware | Versi/mode | Skenario | Harapan | Aktual tanpa data pribadi | PASS/FAIL |
| --- | --- | --- | --- | --- | --- | --- |
| Belum diuji | POCO X8 Pro Max / Android 16, OS3.0.304.0.WPLIDXM | 0.1.0 standard | — | — | — | NOT RUN |
| 6 Desember 2026 | POCO X8 Pro Max / Android 16, OS3.0.304.0.WPLIDXM | 0.1.0 standard | Instalasi manual | Paket terpasang | Pengguna mengonfirmasi terpasang, ADB menemukan com.pocoisland.app | PASS |
| 6 Desember 2026 | POCO X8 Pro Max / Android 16, OS3.0.304.0.WPLIDXM | 0.1.1 standard | Mulai overlay | Pulau muncul dan layanan aktif | Pengguna melihat pulau bertuliskan PocoIsland; ADB memverifikasi foreground service aktif | PASS |
| 6 Desember 2026 | POCO X8 Pro Max / Android 16, OS3.0.304.0.WPLIDXM | 0.1.1 standard | Ketuk pulau untuk berhenti, lalu Mulai lagi | Pulau hilang lalu muncul kembali | Pengguna mengonfirmasi berhasil | PASS menurut pengguna |
| 6 Desember 2026 | POCO X8 Pro Max / Android 16, OS3.0.304.0.WPLIDXM | 0.1.2 standard | Pemulihan setelah kunci/buka layar | Tulisan PocoIsland kembali setelah unlock tanpa Mulai | Pengguna mengonfirmasi berhasil setelah langkah uji 0.1.2 | PASS menurut pengguna |

## Pembaruan perangkat — 6 Desember 2026

Pengguna mengonfirmasi POCO X8 Pro Max sudah tersedia, sehingga menjadi perangkat uji utama milestone 1. realme 9 Pro+ bersifat tambahan. Pemeriksaan ulang `adb devices -l` berhasil, tetapi daftar perangkat masih kosong. Belum memasang atau menjalankan APK di POCO; semua hasil pengujian fisik tetap NOT RUN. Versi Android, versi lengkap HyperOS, dan nomor model dari sistem belum dibaca.

### Koneksi USB berhasil setelah panduan pengguna

- `adb devices -l`: PASS, satu perangkat berstatus `device` (otorisasi debugging sudah diberikan pengguna). Nomor seri tidak disimpan dalam dokumen.
- Pembacaan properti tertentu dengan `adb -d shell getprop`: model `2602BPC18G`, Android `16`, SDK `36`, build `OS3.0.304.0.WPLIDXM`, versi OS `OS3.0`.
- `adb -d shell pm list packages com.pocoisland.app`: berhasil, hasil kosong; PocoIsland belum terpasang.
- Baseline bank masih menunggu tindakan pengguna. Belum memasang APK, memulai overlay, atau mengubah pengaturan ponsel melalui ADB. Semua uji aplikasi tetap NOT RUN.

### Baseline aplikasi finansial dari laporan pengguna

POCO X8 Pro Max, Android 16, OS3.0.304.0.WPLIDXM, PocoIsland belum terpasang: pengguna melaporkan GoPay berhasil dibuka. Ini hanya memvalidasi pembukaan aplikasi; login dan navigasi belum dikonfirmasi. BCA Mobile dan Bank Jago belum diunduh/data bank belum dipindahkan, sehingga tidak diuji. Tidak perlu memindahkan data bank untuk melanjutkan pengujian overlay milestone 1.

### Percobaan pemasangan APK melalui USB

Perintah `adb -d install -r app/build/outputs/apk/standard/debug/app-standard-debug.apk` gagal dengan `INSTALL_FAILED_USER_RESTRICTED: Install canceled by user`. Pesan ini berasal dari ponsel; penyebab atau tindakan pengguna belum dikonfirmasi. APK belum berhasil dipasang dan halaman pengaturan belum dibuka. Tidak mengubah pengaturan keamanan atau memberikan izin secara otomatis.

### APK disiapkan untuk pemasangan manual

Pengguna melaporkan opsi Install via USB meminta SIM card. Alihkan ke pemasangan manual melalui pengelola berkas dan dialog installer resmi Android. Tidak mengubah persyaratan atau pengaturan instalasi USB.

- `adb -d push app/build/outputs/apk/standard/debug/app-standard-debug.apk /sdcard/Download/PocoIsland-0.1.0-standard-debug.apk`: PASS, 10.741.057 byte tersalin.
- `adb -d shell sha256sum /sdcard/Download/PocoIsland-0.1.0-standard-debug.apk` dibandingkan dengan `Get-FileHash -Algorithm SHA256` pada APK lokal: PASS, hash cocok.
- Baru menyalin berkas. Pengguna perlu membuka APK, memberikan izin instalasi untuk pengelola berkas jika diminta sistem, dan mengonfirmasi pemasangan sendiri. Pemasangan serta uji overlay belum dikonfirmasi.

### Instalasi manual terkonfirmasi

- Pengguna melaporkan APK sudah terpasang di POCO.
- `adb -d shell pm list packages com.pocoisland.app`: PASS, mengembalikan `package:com.pocoisland.app`.
- `adb -d shell appops get com.pocoisland.app SYSTEM_ALERT_WINDOW`: `ignore`; izin overlay belum diberikan, sesuai kondisi awal yang diharapkan.
- Belum membaca layar atau menjalankan overlay. Pembukaan halaman, perubahan status izin melalui UI, serta Mulai/Berhenti masih menunggu uji pengguna. Tidak memberikan izin melalui ADB.

### Izin overlay diberikan manual oleh pengguna

- Pengguna mengonfirmasi langkah pemberian izin selesai.
- `adb -d shell appops get com.pocoisland.app SYSTEM_ALERT_WINDOW`: PASS, `allow`.
- `adb -d shell dumpsys activity services com.pocoisland.app`: tidak ada layanan berjalan. Ini sesuai alur bahwa pemberian izin tidak otomatis memulai overlay.
- Belum menekan Mulai melalui ADB atau membaca layar. Kemunculan pulau dan fungsi Berhenti masih menunggu tindakan/laporan pengguna.

## Kegagalan Mulai pada 0.1.0 dan perbaikan 0.1.1

Perangkat: POCO X8 Pro Max, Android 16/API 36, OS3.0.304.0.WPLIDXM. Pengguna menekan Mulai dan melaporkan "Android menolak memulai overlay". Hasil: FAIL untuk penyiapan overlay pada 0.1.0. `adb -d shell appops get com.pocoisland.app SYSTEM_ALERT_WINDOW` masih `allow`; `adb -d shell dumpsys activity services com.pocoisland.app` tidak menunjukkan layanan berjalan.

Logcat dibaca hanya untuk PID PocoIsland. Exception asli tidak tersedia karena catch RuntimeException sebelumnya tidak mencatatnya. Tidak membaca layar, log aplikasi lain, atau menyimpan log perangkat ke repository.

Inspeksi kode menemukan createWindowContext dipanggil langsung dari context Service yang tidak terkait layar. Dokumentasi Android mensyaratkan context terkait Display. Perbaikan 0.1.1 memilih Display.DEFAULT_DISPLAY melalui DisplayManager, membuat display context, baru window context. Ini memperbaiki bug API yang teridentifikasi; penyebab lengkap kegagalan POCO dan keberhasilan akhir masih memerlukan pengujian ulang.

Tes regresi baru: `app/src/androidTest/java/com/pocoisland/app/overlay/StandardOverlayHostTest.kt`. Membuat/membersihkan host dari context non-visual pada API 30+, tanpa menampilkan overlay, tap otomatis, screenshot, atau perubahan izin. Menjalankan tes tersebut memerlukan instalasi APK instrumentasi melalui tooling Android; saat ini instalasi USB dibatasi ponsel, sehingga hasil eksekusi tes instrumentasi belum tersedia.

### Validasi APK perbaikan 0.1.1

Perintah nyata:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleStandardDebug :app:testStandardDebugUnitTest :app:lintStandardDebug :app:assembleStandardDebugAndroidTest --console=plain
```

Hasil: BUILD SUCCESSFUL dalam 1m 23s, 80 task dieksekusi. Empat tes reducer dan lima tes geometri lulus, tanpa failure/error. Lint: 0 error/10 warning, semuanya ketersediaan versi alat/dependensi yang lebih baru. APK instrumentasi berhasil dikompilasi; tes instrumentasi BELUM DIJALANKAN. APK utama versionCode 2/versionName 0.1.1, 10.314.297 byte. Audit `aapt2 dump permissions` memastikan izin tetap sama; dependensi instrumentasi tidak menambahkan izin ke APK utama.

`adb -d push app/build/outputs/apk/standard/debug/app-standard-debug.apk /sdcard/Download/PocoIsland-0.1.1-standard-debug.apk`: PASS. SHA-256 salinan dibandingkan dengan APK lokal: PASS. Pembaruan manual pada ponsel belum dikonfirmasi; tidak menghapus instalasi/data versi sebelumnya.

Langkah pengguna berikutnya: buka APK **0.1.1** di Download, pilih Perbarui/Update, buka PocoIsland, pastikan label versi 0.1.1, lalu tekan Mulai dari halaman aplikasi. Catat apakah pulau muncul atau pesan baru. Jika masih gagal, baca hanya tag `PocoIsland` dari PID aplikasi untuk exception yang kini dicatat. Jangan menyatakan perbaikan lulus uji fisik sebelum hasil nyata tersedia.

### Hasil uji ulang 0.1.1 di POCO — pulau muncul

- Pengguna melaporkan overlay dengan tulisan PocoIsland muncul setelah pembaruan dan langkah Mulai: PASS untuk kemunculan awal overlay.
- `adb -d shell dumpsys package com.pocoisland.app` (difilter hanya versi): versionCode 2, versionName 0.1.1.
- `adb -d shell dumpsys activity services com.pocoisland.app`: OverlayService aktif, `isForeground=true`, `startRequested=true`, `createdFromFg=true`.
- `adb -d shell appops get com.pocoisland.app SYSTEM_ALERT_WINDOW`: `allow`, running.
- Bukti visual berasal dari laporan pengguna; tidak membaca layar atau mengambil screenshot. Tidak menyimpan dump mentah.
- Perbaikan 0.1.1 lolos uji memulai/menampilkan overlay pada perangkat ini. Belum menyatakan milestone 1 sepenuhnya lulus: uji ketuk untuk berhenti, tombol Berhenti, mulai ulang, posisi/ukuran, rotasi, sentuhan luar, layar terkunci, pencabutan izin, serta pengujian GoPay saat overlay aktif masih menunggu tindakan pengguna. BCA Mobile dan Bank Jago tetap belum diuji.

### Ketuk untuk berhenti dan mulai ulang berhasil; posisi perlu kalibrasi

Pengguna mengonfirmasi pulau hilang saat diketuk dan dapat dimunculkan lagi lewat Mulai pada 0.1.1: PASS untuk kedua langkah manual tersebut. Tombol Berhenti di halaman dan aksi notifikasi belum diuji terpisah.

Pengguna melaporkan posisi pulau masih jauh di bawah kamera. Ini belum memenuhi kalibrasi kamera. Default kode memakai belowStatusBar=true dan offsetY=12dp. Langkah berikutnya: matikan "Di bawah status bar", ubah "Jarak dari atas" menjadi 0dp lalu lepaskan slider, dan jalankan overlay jika belum aktif. Minta pengguna mengonfirmasi perubahan posisi. Penempatan tepat di kamera belum dijamin oleh standard overlay/firmware; jangan menambahkan bypass atau enhanced untuk memaksanya.

### Kalibrasi kamera cocok pada 6 dp

Setelah panduan mematikan "Di bawah status bar" dan menyesuaikan jarak atas, pengguna melaporkan **6 dp** pas untuk kamera POCO X8 Pro Max pada Android 16/OS3.0.304.0.WPLIDXM dengan PocoIsland 0.1.1. PASS menurut pengguna untuk posisi vertikal portrait saat ini. Tidak mengukur piksel kamera atau membaca layar. Nilai horizontal/lebar/tinggi tidak dilaporkan; rotasi dan ketahanan kalibrasi setelah buka ulang belum diuji. Tidak mengubah default kode untuk perangkat lain.

Uji berikutnya: saat layanan aktif, kunci layar dengan tombol daya, nyalakan layar dan periksa lock screen, lalu buka kunci. Harapan: overlay tidak tampak pada lock screen dan muncul kembali setelah unlock tanpa menekan Mulai. Hasil masih NOT RUN sampai dilaporkan pengguna.

## Overlay hilang setelah rangkaian uji lock/unlock pada 0.1.1

- Pengguna melaporkan lock screen memiliki Dynamic Island dari tema, sehingga sulit membedakan hasil visual: INCONCLUSIVE untuk visibilitas PocoIsland pada lock screen. Jangan menandai bagian ini PASS.
- Pengguna melaporkan PocoIsland hilang di homescreen meskipun halaman aplikasi menunjukkan layanan aktif. Saat kembali ke aplikasi tanpa menekan Mulai, pulau tetap hilang.
- Pemeriksaan khusus paket PocoIsland: foreground service masih aktif, SYSTEM_ALERT_WINDOW allow. Tidak ada error baru dengan tag PocoIsland/AndroidRuntime pada log PID aplikasi yang diperiksa. Tidak menyimpan dump/log mentah atau membaca layar/aplikasi lain.
- Tes pembanding dari pengguna: Berhenti lalu Mulai sampai pulau muncul, kemudian Home tanpa mengunci layar. Pulau tetap terlihat di homescreen: PASS untuk perpindahan langsung ke Home. Masalah mengarah ke pemulihan setelah layar terkunci, bukan bukti penolakan overlay di launcher. Tidak mengubah izin tambahan HyperOS berdasarkan dugaan.

### Perbaikan 0.1.2 dan batas validasi

Receiver layar sebelumnya memakai RECEIVER_NOT_EXPORTED. Panduan resmi Android menjelaskan bahwa beberapa broadcast sistem berasal dari komponen sistem dengan UID berbeda dan memerlukan RECEIVER_EXPORTED. Versi 0.1.2 memakai flag tersebut hanya untuk tiga protected broadcast layar (SCREEN_OFF, SCREEN_ON, USER_PRESENT); handler mengabaikan aksi lain. Pemeriksaan isInteractive dan isKeyguardLocked tetap berlaku. Ini memperbaiki potensi sinyal unlock yang terlewat; penyebab pada firmware ini dan hasil akhir masih perlu uji ulang nyata. Sumber: [Broadcasts overview](https://developer.android.com/develop/background-work/background-tasks/broadcasts), [ACTION_USER_PRESENT](https://developer.android.com/reference/android/content/Intent#ACTION_USER_PRESENT).

Perintah nyata:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleStandardDebug :app:testStandardDebugUnitTest :app:lintStandardDebug :app:assembleStandardDebugAndroidTest --console=plain
# Setelah menambahkan tes keamanan protected broadcast:
.\gradlew.bat :app:assembleStandardDebugAndroidTest :app:lintStandardDebug --console=plain
```

Hasil: BUILD SUCCESSFUL, masing-masing 11s dan 2s. Sembilan unit test lulus (4 reducer, 5 geometri), lint 0 error/10 warning pembaruan versi. APK utama dan APK instrumentasi berhasil dibangun. Dua tes instrumentasi (non-visual context dan larangan memalsukan protected broadcast) BELUM DIJALANKAN. APK utama versionCode 3/versionName 0.1.2, 10.314.297 byte. Audit aapt2 memastikan izin utama tetap sesuai daftar yang disetujui.

`adb -d push app/build/outputs/apk/standard/debug/app-standard-debug.apk /sdcard/Download/PocoIsland-0.1.2-standard-debug.apk`: PASS; SHA-256 salinan cocok. Hanya menyalin berkas; belum memasang/mengaktifkan overlay melalui ADB.

Uji pengguna berikutnya: perbarui APK ke 0.1.2, Mulai, pastikan pulau bertuliskan PocoIsland terlihat di homescreen, kunci dan buka kunci ponsel, lalu periksa apakah tulisan PocoIsland kembali tanpa Mulai. Tidak perlu mengganti tema untuk menguji pemulihan setelah unlock. Pemeriksaan visual lock screen tetap INCONCLUSIVE sampai bisa dibedakan. Hasil pemulihan 0.1.2 masih NOT RUN.

### Hasil pemulihan setelah unlock pada 0.1.2

Pengguna mengonfirmasi "yes work skrg" setelah langkah pembaruan dan uji kunci/buka layar: PASS menurut pengguna untuk pulau kembali setelah unlock tanpa Mulai. Bukti berasal dari laporan pengguna; tidak membaca layar atau merekam log/screenshot tambahan. Tidak menyimpulkan visibilitas pada lock screen sudah lulus karena tema mempunyai Dynamic Island sendiri; bagian tersebut tetap INCONCLUSIVE. Uji sentuhan di luar pulau, keyboard, orientasi, tombol Berhenti terpisah, pencabutan izin, dan GoPay dengan overlay masih belum dikonfirmasi.

### Sentuhan di luar pulau dan keyboard — 0.1.2

Pengguna mengonfirmasi semua langkah uji berikut berjalan normal saat overlay aktif: menggeser halaman homescreen, mengetuk ikon aplikasi, scroll di Setelan, serta mengetuk kolom pencarian sampai keyboard muncul. PASS menurut pengguna untuk skenario tersebut. Ini mendukung bahwa jendela overlay tidak memblokir sentuhan di area layar lainnya pada skenario yang diuji; bukan klaim bahwa seluruh kombinasi aplikasi/gesture sudah diuji.

Uji berikutnya: aktifkan rotasi otomatis secara manual, buka PocoIsland, putar ke landscape lalu kembali portrait. Periksa pulau tetap berada di dalam layar dan nilai jarak atas tetap 6dp setelah rotasi. Hasil orientasi dan penyimpanan setelah rekreasi Activity masih NOT RUN.

## Rotasi dan kalibrasi kamera — 0.1.2 ke 0.1.3

Pengguna mengonfirmasi nilai 6dp tetap dan pulau berada di layar setelah rotasi pada 0.1.2: PASS menurut pengguna untuk kalibrasi tersimpan melalui rekreasi Activity dan pembatasan jendela pada orientasi yang dicoba. Pengguna melaporkan posisi landscape tidak berada di kamera: FAIL untuk penyelarasan kamera landscape. Belum menguji penyimpanan setelah force stop/proses mati. Pengguna secara eksplisit memilih mengikuti kamera di sisi layar, bukan menyembunyikan pulau saat landscape.

Versi 0.1.3: camera mode memutar koordinat dan ukuran jendela berdasarkan rotasi layar; gambar dan teks ikut diputar sehingga kapsul dan area sentuh tetap seukuran jendela kecil. Offset yang dikalibrasi saat portrait ikut berputar, sehingga 6dp menjadi jarak dari sisi kamera. Pada API 30+, pusat cutout dibaca dari bounding rect pada WindowMetrics jika tersedia; jika tidak, memakai pusat sisi layar yang sesuai rotasi. API 26–29 memakai estimasi pusat sisi layar dengan kalibrasi manual. Perangkat target berorientasi alami portrait; perangkat lain belum diuji. Fallback di bawah status bar tetap horizontal pada area aman.

Perintah nyata:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleStandardDebug :app:testStandardDebugUnitTest :app:lintStandardDebug :app:assembleStandardDebugAndroidTest --console=plain
```

Hasil: BUILD SUCCESSFUL dalam 8s. Total 18 unit test lulus: 4 reducer, 14 geometri, tanpa failure/error. Sembilan tes geometri baru mencakup portrait 6dp, landscape kiri/kanan dengan cutout di luar pusat layar, reverse portrait, fallback aman, cutout tidak tersedia/tidak valid, layar kecil/offset ekstrem di seluruh rotasi, dan rotasi tidak valid. Lint 0 error/11 warning (10 pembaruan versi dan 1 rekomendasi gaya Canvas.withSave). APK instrumentasi berhasil dibangun; dua tes instrumentasi tetap BELUM DIJALANKAN.

APK 0.1.3/versionCode 4, 10.314.297 byte. Audit aapt2 memastikan daftar izin tidak berubah. `adb -d push app/build/outputs/apk/standard/debug/app-standard-debug.apk /sdcard/Download/PocoIsland-0.1.3-standard-debug.apk` berhasil dan SHA-256 salinan cocok. Pemasangan pembaruan, gambar/teks di kedua arah landscape, sentuhan pulau setelah rotasi, serta kembali portrait masih menunggu pengguna.

Uji berikutnya: pasang sebagai pembaruan 0.1.3, pertahankan mode kamera (Di bawah status bar nonaktif) dan jarak atas 6dp, tekan Mulai, putar ke landscape kedua arah lalu kembali portrait. Harapan: pulau mengikuti sisi kamera, tidak keluar layar, posisi portrait tetap cocok, dan ketuk pulau masih menghentikan layanan. Hormati pembatasan penempatan jendela dari sistem; hasil pada POCO belum dapat dinyatakan PASS sebelum laporan pengguna.

### Tanggapan uji 0.1.3 dan jeda pengguna

Setelah panduan pembaruan/uji rotasi 0.1.3, pengguna merespons "mantap oke" lalu meminta berhenti dulu. Dicatat sebagai penerimaan pengguna terhadap hasil perbaikan rotasi yang baru dicoba; tiap arah landscape dan ketukan setelah rotasi tidak dijelaskan terpisah. Tidak menambahkan klaim pengukuran atau bukti ADB yang belum dilakukan.

Pengembangan dijeda atas permintaan pengguna. Hasil terakhir dan langkah lanjut disimpan di START_CODEX.md. Belum mengonfirmasi penghentian layanan pada akhir sesi; pengguna diarahkan menekan Berhenti dan memeriksa pulau hilang sebelum mematikan USB debugging serta mencabut kabel. Tidak mematikan ponsel, aplikasi, izin, atau laptop secara otomatis.

Pekerjaan tersisa: tombol Berhenti di halaman/aksi notifikasi bila tersedia, pencabutan izin dan alur pemberian ulang, force stop dan penyimpanan kalibrasi setelah buka ulang, GoPay saat overlay berhenti/aktif, serta uji keandalan lebih lanjut. Lock screen tetap INCONCLUSIVE karena tema. BCA/Jago dan dua tes instrumentasi belum diuji. Milestone 1 belum ditandai selesai.

## Pemeriksaan snapshot Git sebelum commit

Pengguna mengizinkan commit lokal. Kandidat snapshot diperiksa dengan `git diff --cached --check`, audit nama berkas staging, serta pencarian pola kredensial pada indeks menggunakan `git grep --cached -I -l -E`. Tidak ditemukan pola private key/token yang diperiksa, path profil pribadi, atau nomor seri perangkat yang diperiksa. Berkas local.properties, signing key, env, hasil build, APK/AAB, dan log tidak masuk staging. Ini pemeriksaan terbatas, bukan jaminan tidak ada seluruh jenis rahasia.

Path profil dalam README/rekaman perintah di atas diganti variabel portabel. Metadata commit memakai alamat noreply yang sesuai akun GitHub terhubung. Wrapper shell diberi executable bit dan aturan LF; batch memakai CRLF. Kode aplikasi tidak diubah dalam langkah persiapan commit, sehingga build/18 unit test terakhir tetap menjadi bukti validasi kode; tes tidak dijalankan ulang hanya untuk dokumentasi dan aturan Git. Dua tes instrumentasi serta sisa uji perangkat tetap belum selesai.

Status GitHub saat pemeriksaan: repo yang diberikan pengguna sudah PUBLIC dan masih kosong. Langkah ini hanya membuat commit lokal; tidak melakukan push atau mengubah visibilitas repo.

## Pemeriksaan awal setelah pengguna meminta lanjut

Sesudah commit lokal, pengguna mengizinkan push. Commit fbd2ac7 berhasil dipush ke origin/main dan SHA remote diverifikasi sama dengan lokal pada sesi push. Pada awal sesi lanjut, `git status --short --branch` menunjukkan working tree bersih pada main dengan tracking origin/main; HEAD masih fbd2ac7. Tidak menjalankan build/tes ulang karena kode tidak berubah.

`adb devices -l` berhasil dijalankan, tetapi tidak ada perangkat terdeteksi. Tidak membaca versi/izin/layanan ponsel pada tahap ini. Pengujian manual dapat dilanjutkan tanpa kabel: minta pengguna membuka PocoIsland, memastikan label 0.1.3, menekan Mulai lalu tombol Berhenti di halaman, dan melaporkan pulau hilang serta status layanan berhenti. Hasil uji tombol tersebut masih NOT RUN.

### Tombol Berhenti di halaman — 0.1.3

Pengguna mengonfirmasi pulau hilang dan status menjadi "Layanan: berhenti" setelah menekan Mulai lalu tombol Berhenti di halaman PocoIsland: PASS menurut pengguna. Ini mengonfirmasi kontrol berhenti di halaman, terpisah dari ketuk pulau yang sudah diuji sebelumnya. Tidak ada verifikasi ADB karena perangkat belum terhubung.

Uji berikutnya: Mulai, buka halaman izin overlay sistem, cabut izin PocoIsland secara manual, lalu kembali ke aplikasi. Harapan: pulau hilang, status izin belum diberikan, layanan berhenti; pesan izin dicabut boleh muncul. Hasil pencabutan izin masih NOT RUN.

### Pencabutan izin overlay — 0.1.3

Pengguna mengonfirmasi hasil sesuai langkah uji: setelah izin overlay dicabut secara manual dan kembali ke PocoIsland, pulau hilang, status izin belum diberikan, dan layanan berhenti. PASS menurut pengguna; tidak memverifikasi melalui ADB atau mengasumsikan mekanisme internal penghentian proses pada firmware ini.

Uji berikutnya: berikan izin overlay kembali secara manual, kembali ke halaman PocoIsland, dan amati sebelum menekan Mulai. Harapan: izin diberikan tetapi layanan tetap berhenti dan pulau tidak otomatis muncul. Hasil pemberian ulang tanpa mulai otomatis masih NOT RUN.

### Pemberian izin ulang tidak memulai overlay otomatis — 0.1.3

Pengguna mengonfirmasi izin kembali diberikan, layanan tetap berhenti, dan pulau tidak muncul sebelum menekan Mulai. PASS menurut pengguna untuk alur pemberian ulang izin tanpa mulai otomatis. Izin saat terakhir dilaporkan aktif, layanan berhenti. Tidak mengubah izin atau layanan melalui ADB.

Uji berikutnya: Mulai kembali, hentikan PocoIsland secara manual melalui Info aplikasi > Paksa berhenti, lalu buka ulang aplikasi. Harapan: pulau hilang setelah force stop, tidak pulih otomatis, layanan tetap berhenti saat aplikasi dibuka ulang, dan kalibrasi jarak atas tetap 6dp. Hasil force stop/persistensi masih NOT RUN.

### Paksa berhenti dan kalibrasi tersimpan — 0.1.3

Pengguna mengonfirmasi hasil setelah langkah force stop dan buka ulang: layanan tetap berhenti dan jarak atas masih 6dp. PASS menurut pengguna untuk skenario manual ini. Tidak menyamakan force stop dengan seluruh kondisi proses dibunuh OS, reboot, atau penggunaan semalam; kondisi tersebut belum diuji.

Uji berikutnya: biarkan layanan PocoIsland berhenti, buka GoPay dan coba navigasi menu biasa tanpa transaksi. Ini mengisi kondisi standard terpasang/idle; baseline pembukaan sebelum pemasangan sudah dilaporkan sebelumnya. Hasil GoPay pada kondisi idle masih NOT RUN.

### Pembukaan BCA, GoPay, dan Bank Jago pada langkah idle — 0.1.3

Setelah instruksi membiarkan layanan berhenti dan membuka GoPay, pengguna melaporkan "saya buka bca gpay bank jago aman". Dicatat sebagai PASS terbatas untuk pembukaan ketiga aplikasi pada langkah kondisi idle. Tidak menganggap login, seluruh navigasi, transaksi, atau kondisi overlay aktif sudah teruji. Aplikasi BCA belum dirinci apakah BCA mobile atau myBCA; konfirmasi nama tepat masih diperlukan. BCA dan Bank Jago kini dilaporkan tersedia, berbeda dari baseline awal ketika belum diunduh/data belum dipindahkan. Tidak merekonstruksi baseline sebelum pemasangan untuk keduanya.

Uji berikutnya: mulai overlay secara manual, lalu buka GoPay dan coba navigasi biasa tanpa transaksi. Catat apakah aplikasi terbuka normal dan apakah sistem/aplikasi menyembunyikan overlay. Hormati penyembunyian/penolakan; bila ditolak, hentikan overlay dengan kontrol resmi dan laporkan pesan umum. Hasil kondisi aktif masih NOT RUN.

### GoPay dengan overlay aktif — 0.1.3

Pengguna menjawab afirmatif pada uji GoPay normal dengan overlay aktif. Ketika diminta memperjelas apakah tulisan PocoIsland masih terlihat atau hilang, pengguna mengonfirmasi "masi dan drtd selalu ada". Dicatat sebagai PASS terbatas: GoPay dilaporkan normal dan pulau tetap terlihat selama uji tersebut. Tidak menyimpulkan transaksi, seluruh menu, atau seluruh versi aplikasi sudah kompatibel; tidak membaca layar atau data GoPay.

Berikutnya konfirmasi BCA dan Bank Jago dengan overlay aktif. Nama aplikasi BCA belum dipastikan (BCA mobile atau myBCA). Uji sebelumnya ketika pengguna menyebut ketiganya aman dicatat pada langkah idle; jangan menganggap kondisi aktif untuk BCA/Jago sudah dikonfirmasi hanya dari laporan GoPay ini.

### BCA dan Bank Jago pada langkah overlay aktif — 0.1.3

Setelah instruksi membiarkan pulau aktif dan mencoba BCA serta Bank Jago dengan navigasi biasa tanpa transaksi, pengguna menjawab "aman". PASS terbatas menurut pengguna untuk kondisi yang dicoba. Tidak menyimpulkan transaksi/login baru/seluruh menu atau versi lain sudah diuji. Visibilitas pulau pada masing-masing aplikasi tidak dijelaskan terpisah; hanya pada GoPay sebelumnya dikonfirmasi tetap terlihat. Nama tepat aplikasi BCA masih belum dijawab, sehingga catatan tidak boleh diatribusikan khusus ke BCA mobile atau myBCA sebelum konfirmasi.

### Nama BCA dikonfirmasi dan uji penghentian setelah kondisi aktif

Pengguna menjawab "bca mo" pada pertanyaan BCA mobile atau myBCA; identitas aplikasi uji dicatat sebagai **BCA mobile**. Catatan BCA sebelumnya kini berlaku untuk BCA mobile, bukan myBCA. Tidak ada hasil uji myBCA.

Uji penutup matriks finansial: tekan Berhenti di PocoIsland setelah pengujian overlay aktif, pastikan pulau hilang, lalu buka kembali BCA mobile, GoPay, dan Bank Jago dengan navigasi biasa tanpa transaksi. Harapan: ketiganya tetap normal. Ini kondisi standard dihentikan manual (paused pada matriks M1); hasil masih NOT RUN sampai dikonfirmasi pengguna.

### Hasil setelah overlay dihentikan manual — penutup uji dasar

Pengguna mengonfirmasi ketiga aplikasi tetap normal setelah langkah Berhenti dan pembukaan kembali BCA mobile, GoPay, serta Bank Jago. PASS terbatas menurut pengguna untuk kondisi standard dihentikan manual. Tidak ada transaksi atau pengamatan layar oleh agent. Status terakhir yang dilaporkan: pulau dihentikan melalui kontrol aplikasi.

Uji dasar milestone 1 siap direview dengan batas yang tercatat pada ringkasan di atas. Kode aplikasi tidak diubah selama sesi pengujian lanjutan; hanya README/ROADMAP/START_CODEX/TESTING/CHANGELOG diperbarui. Hasil build 18 unit test dan lint terakhir digunakan kembali; tidak menjalankan tes ulang untuk perubahan dokumentasi saja. Tunggu review/arahan pengguna sebelum milestone 2.
