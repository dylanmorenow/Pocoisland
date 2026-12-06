# PocoIsland

Aplikasi Android pribadi untuk mencoba pulau kecil di layar. Gratis, lokal, tanpa iklan atau pelacakan. Versi proof of concept: **0.1.3 standard**. Perangkat uji: POCO X8 Pro Max, model sistem `2602BPC18G`, Android 16/API 36, HyperOS `OS3.0.304.0.WPLIDXM`. realme 9 Pro+ menjadi perangkat tambahan bila tersedia.

## Status milestone 1

Implementasi dan rangkaian uji dasar siap direview. Pengguna melaporkan Mulai/Berhenti, pencabutan/pemberian ulang izin, force stop/buka ulang dengan kalibrasi 6dp tersimpan, serta pembukaan/penggunaan rutin BCA mobile, GoPay, dan Bank Jago berjalan normal pada kondisi yang diuji. Hasil ini terbatas pada skenario/perangkat tersebut, tanpa transaksi. Lihat ringkasan terkini dan bukti di [TESTING.md](TESTING.md).

Lock screen bertema Dynamic Island membuat visibilitas pulau saat terkunci belum dapat disimpulkan. Dua tes instrumentasi belum dijalankan; reboot/penggunaan semalam dan performa release belum diukur. Status ini bukan klaim siap rilis. Milestone 2 menunggu review/arahan pengguna.

Proyek Kotlin/Compose sudah dibuat. Varian `standard` menyediakan halaman izin, kalibrasi x/y/lebar/tinggi dalam dp, pilihan di bawah status bar atau mendekati kamera, serta Mulai/Berhenti. Ketuk pulau untuk menghentikan layanan. Posisi disimpan lokal; status berjalan tidak disimpan. Pulau dilepas saat layar mati/terkunci dan muncul kembali setelah dibuka selama layanan masih hidup. Tidak ada pemulihan otomatis setelah force stop atau proses mati.

Versi 0.1.1 menghubungkan konteks service ke layar utama sebelum membuat window context. Android mensyaratkan konteks yang terkait layar untuk operasi ini; lihat [Context.createWindowContext](https://developer.android.com/reference/android/content/Context#createWindowContext(int,%20android.os.Bundle)). Error layanan hanya dicatat ke Logcat pada build debug, tanpa membaca layar atau data aplikasi lain. Fungsi overlay tetap harus dibuktikan melalui checklist perangkat.

Pengujian perangkat: posisi vertikal 6dp cocok menurut pengguna, ketuk untuk berhenti/Mulai lagi berhasil, dan overlay tetap terlihat saat langsung menuju Home. Masalah pulau tidak kembali setelah kunci layar pada 0.1.1 diperbaiki di 0.1.2; pengguna mengonfirmasi pemulihan setelah unlock berhasil. Geser homescreen, ketuk ikon, scroll Setelan, dan keyboard juga normal dengan overlay aktif menurut pengguna.

Nilai 6dp tetap tersimpan setelah rotasi pada uji pengguna. Versi 0.1.3 membuat mode kamera mengikuti rotasi layar dengan posisi, kapsul, dan area sentuh ikut berputar; pengguna merespons positif setelah panduan uji, tetapi tiap arah landscape belum dirinci terpisah. Kalibrasikan saat HP tegak; jarak atas menjadi jarak dari sisi kamera saat mendatar. Fallback "Di bawah status bar" tetap tersedia. Versi 0.1.3 lolos build dan 18 unit test. Data cutout memakai [API resmi Android](https://developer.android.com/reference/android/view/DisplayCutout#getBoundingRects()), tanpa akses layar atau izin baru.

Belum ada varian enhanced, aksesibilitas, pembacaan notifikasi, media, animasi, tile, atau integrasi baterai. Milestone 2 menunggu review milestone 1 dan hasil pengujian perangkat.

## Lingkungan yang diperiksa pada 6 Desember 2026

| Alat | Hasil |
| --- | --- |
| Sistem | Windows 11 x64 |
| Android Studio | AI-262.10968.63.2622.17032966 / direktori konfigurasi 2026.2.2 |
| Java bawaan Studio | JetBrains JDK 25.0.4.1 |
| Java pada PATH terminal | Oracle JDK 26.0.2.1; build di sini memakai Java bawaan Studio |
| Gradle Wrapper | 9.4.1, dengan checksum distribusi resmi |
| Android Gradle Plugin | 9.1.1, Kotlin bawaan 2.2.10 dan plugin Compose 2.2.10 |
| Android SDK | API 37 (`android-37.0`), Build Tools 36.0.0 |
| Minimum Android | API 26 / Android 8.0 |
| ADB | Terpasang; setelah kabel dan debugging disiapkan, POCO terdeteksi dengan status `device` |
| Git | Snapshot fbd2ac7 berhasil dipush ke main dan diverifikasi pada sesi push; riwayat tersedia lewat git log |

Versi dipatok agar build dapat diulang. Versi stabil yang lebih baru tersedia; pembaruan dapat diuji terpisah. [Kompatibilitas AGP 9.1.1](https://developer.android.com/build/releases/agp-9-1-0-release-notes), [Java/Gradle](https://docs.gradle.org/current/userguide/compatibility.html), [Kotlin bawaan AGP](https://developer.android.com/build/migrate-to-built-in-kotlin).

## Setup awal di Android Studio

1. Pilih **Open**, buka folder proyek yang memuat `settings.gradle.kts`. Proyek sudah dibuat, jadi tidak perlu membuat Empty Activity lagi.
2. Buka **Settings > Build, Execution, Deployment > Build Tools > Gradle**. Atur **Gradle JDK** ke Java bawaan Studio, yaitu `C:\Program Files\Android\Android Studio\jbr` pada komputer ini. Pilih Gradle dari Wrapper.
3. Di **Tools > SDK Manager**, pastikan Android SDK Platform 37, Build Tools 36.0.0, dan Platform Tools terpasang. Lokasi SDK Windows biasanya `%LOCALAPPDATA%\Android\Sdk`; gunakan lokasi yang ditampilkan Studio. Jika Studio menawarkan pembaruan plugin, pertahankan versi proyek dulu.
4. Jalankan **Sync Project with Gradle Files**. Unduhan dependensi saat pengembangan memerlukan internet; aplikasi yang dihasilkan tidak memiliki izin internet.
5. Pilih build variant **standardDebug**, lalu pilih perangkat dan tekan **Run**.

`local.properties` sudah disiapkan untuk komputer ini dan diabaikan Git. Di komputer lain, Android Studio akan membuat ulang path SDK. Jangan membagikan signing key atau log pribadi.

## Build dan tes melalui PowerShell

```powershell
# Jalankan dari folder proyek yang memuat settings.gradle.kts.
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleStandardDebug :app:testStandardDebugUnitTest :app:lintStandardDebug --console=plain
```

`JAVA_HOME` di atas hanya berlaku pada terminal tersebut. APK: `app\build\outputs\apk\standard\debug\app-standard-debug.apk`. Karena memakai flavor `standard`, perintah tes yang tepat adalah `testStandardDebugUnitTest`.

## Menyiapkan POCO X8 Pro Max

1. Catat versi Android, versi lengkap HyperOS, dan nomor build dari halaman informasi ponsel di Pengaturan. Lokasi menu dapat berbeda menurut firmware. Gunakan informasi ini untuk membandingkan hasil uji setelah pembaruan sistem.
2. Di halaman versi, ketuk nomor build beberapa kali hingga opsi pengembang aktif. Buka **Opsi pengembang**, aktifkan **USB debugging**, dan sambungkan kabel data.
3. Buka kunci ponsel lalu setujui dialog sidik jari RSA untuk komputer Anda. Tidak perlu memberikan PIN, kata sandi, atau OTP kepada Codex.
4. Periksa koneksi:

```powershell
$sdkPath = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$adbPath = Join-Path $sdkPath 'platform-tools\adb.exe'
& $adbPath devices
```

Status harus `device`. Jika `unauthorized`, setujui dialog pada ponsel. Jika kosong, coba kabel/port data dan driver OEM melalui Device Manager; jangan mengunduh driver dari situs acak. Panduan resmi: [menjalankan aplikasi pada perangkat](https://developer.android.com/studio/run/device).

5. **Sebelum memasang APK pertama kali**, lakukan baseline BCA Mobile, Bank Jago, dan GoPay sesuai TESTING.md. Cukup pembukaan, login sendiri, dan navigasi biasa; tidak perlu transaksi.
6. Jalankan dari Studio atau pasang APK setelah baseline selesai:

```powershell
& $adbPath install -r .\app\build\outputs\apk\standard\debug\app-standard-debug.apk
```

7. Buka PocoIsland. Pilih **Buka pengaturan izin overlay**. Aktifkan izin secara manual, kembali ke PocoIsland, lalu tekan **Mulai**. Memberi izin tidak otomatis memulai layanan.
8. Ubah slider dan lepaskan untuk menyimpan posisi. Awali dengan **Di bawah status bar** aktif. Ketuk pulau atau tekan **Berhenti** untuk menutupnya.

Android 13+ mungkin menampilkan layanan hanya di **Aplikasi aktif** pada panel sistem karena izin POST_NOTIFICATIONS belum diminta. Notifikasi foreground tetap dibuat dengan aksi berhenti; halaman aplikasi dan ketukan pulau juga menyediakan penghentian. Ini berbeda dari akses membaca notifikasi, yang sama sekali belum ada.

## Memahami kode

- `settings/MainActivity.kt`: layar Compose, status izin, dan tindakan pengguna. Compose menyusun tampilan dari status saat ini.
- `core/model`: kalibrasi dan DataStore, yaitu penyimpanan pengaturan lokal.
- `core/controller`: reducer murni mengubah kejadian menjadi status; StateFlow mengabarkan perubahan tanpa polling.
- `overlay`: custom View menggambar pulau; WindowManager memasang satu jendela sekecil ukuran pulau. Fungsi geometri membatasi ukuran/posisi di layar dan menangani density/inset.
- `service/OverlayService.kt`: layanan foreground yang dimulai pengguna, memantau perubahan izin/layar, dan membersihkan jendela, coroutine, serta receiver saat berhenti.

Layanan menggunakan jenis `specialUse` beserta penjelasan di manifest, karena overlay lokal ini bukan pemutaran media atau transfer data. Mulai hanya dari halaman aplikasi yang terlihat. Lihat [jenis foreground service](https://developer.android.com/develop/background-work/services/fgs/service-types) dan [pembatasan memulai layanan](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start).

## Pengujian dan batas

Lihat [TESTING.md](TESTING.md) untuk hasil nyata, checklist izin/rotasi/sentuhan, dan matriks bank. Android dapat menyembunyikan overlay pada layar terlindungi; aplikasi menghormatinya. Penempatan di area kamera, konsumsi baterai, dan kompatibilitas bank belum dijamin.

Dokumen acuan: [AGENTS.md](AGENTS.md), [START_CODEX.md](START_CODEX.md), [PRD.md](PRD.md), [ARCHITECTURE.md](ARCHITECTURE.md), [ROADMAP.md](ROADMAP.md), [CHANGELOG.md](CHANGELOG.md).
