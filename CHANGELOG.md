# Changelog

## Milestone 1 — uji dasar siap review

- Pengguna mengonfirmasi BCA mobile, GoPay, dan Bank Jago tetap normal setelah overlay dihentikan manual. Matriks kini mencatat hasil terbatas untuk kondisi idle, aktif, dan dihentikan manual, tanpa transaksi.
- Menutup rangkaian uji dasar 0.1.3: Mulai/Berhenti, pencabutan/pemberian ulang izin, force stop dengan kalibrasi 6dp tersimpan, serta penggunaan rutin dengan aplikasi finansial sudah dilaporkan berhasil. Hasil awal homescreen, sentuhan luar, keyboard, dan pemulihan unlock tetap tercatat; landscape diterima pengguna setelah perbaikan.
- Merapikan README, roadmap, dan checkpoint untuk review pengguna. Visibilitas lock screen masih tidak dapat disimpulkan karena tema; rincian landscape per arah, dua tes instrumentasi, keandalan semalam/reboot, dan performa release belum dinyatakan lulus.
- Tidak mengubah kode aplikasi/versi APK pada sesi QA lanjutan. Hasil build, 18 unit test, dan lint terakhir tetap digunakan; tidak mengulang tes untuk dokumentasi saja. Milestone 2 belum dimulai dan menunggu review/arahan pengguna.

## Snapshot Git milestone 1 — 2026-12-06

- Pengguna mengizinkan commit lokal sebelum melanjutkan jeda. Snapshot memuat proyek standard 0.1.3, dokumentasi, checkpoint, dan tes; milestone 1 belum dinyatakan sepenuhnya selesai.
- Membuat path SDK/profil pada panduan lebih portabel, menambah pengecualian env, material signing, APK/AAB, dan log. local.properties serta hasil build tetap diabaikan. Pemeriksaan pola kredensial pada kandidat commit tidak menemukan hasil; bukan audit keamanan menyeluruh.
- Menggunakan identitas noreply dari akun GitHub yang sudah terhubung untuk metadata commit, tanpa mengubah konfigurasi Git global. Push dan perubahan visibilitas repo tidak dilakukan pada langkah ini.
- Menetapkan executable bit/LF untuk gradlew dan aturan CRLF untuk batch agar checkout lintas sistem tetap dapat digunakan. Pemeriksaan staging dan diff lulus. Repo GitHub terkonfirmasi sudah PUBLIC; tidak mengubah visibilitasnya.
- Snapshot fbd2ac7 kemudian berhasil dipush dan SHA origin/main diverifikasi sama dengan lokal atas permintaan pengguna. Pengguna meminta melanjutkan pengujian milestone 1; checkpoint diperbarui. Pemeriksaan awal sesi lanjut tidak mendeteksi perangkat ADB; uji manual tombol Berhenti belum dilakukan.
- Pada sesi lanjut, pengguna mengonfirmasi tombol Berhenti di halaman menghilangkan pulau dan mengubah status layanan menjadi berhenti pada 0.1.3. PASS menurut pengguna; pengujian berlanjut ke pencabutan izin manual.
- Pengguna mengonfirmasi pencabutan izin overlay manual menghilangkan pulau, menampilkan status izin belum diberikan, dan menghentikan layanan. PASS menurut pengguna pada 0.1.3; uji pemberian ulang izin tanpa mulai otomatis masih berlanjut.
- Pengguna mengonfirmasi pemberian ulang izin overlay tidak menyalakan pulau atau layanan otomatis. PASS menurut pengguna pada 0.1.3; pengujian berikutnya force stop dan kalibrasi tersimpan.
- Pengguna mengonfirmasi setelah Paksa berhenti dan buka ulang, layanan tetap berhenti dan jarak atas masih 6dp pada 0.1.3. PASS menurut pengguna; reboot, proses dibunuh OS, dan penggunaan semalam belum diuji. Pengujian berlanjut ke GoPay dengan layanan berhenti.
- Pengguna melaporkan BCA, GoPay, dan Bank Jago berhasil dibuka pada langkah dengan layanan berhenti. PASS terbatas untuk pembukaan, bukan seluruh navigasi/login atau kondisi overlay aktif. Jenis aplikasi BCA masih perlu dikonfirmasi. Uji GoPay dengan overlay aktif disiapkan.
- GoPay pada uji overlay aktif dilaporkan normal; pengguna memperjelas tulisan PocoIsland tetap terlihat terus. PASS terbatas untuk kondisi yang dicoba pada 0.1.3. Konfirmasi kondisi aktif BCA/Jago dan nama aplikasi BCA masih diperlukan.
- Pengguna melaporkan BCA dan Bank Jago aman pada langkah overlay aktif. PASS terbatas untuk kondisi yang dicoba; nama tepat BCA belum dijawab dan visibilitas pulau di kedua aplikasi tidak dirinci terpisah. Tidak ada uji transaksi.
- Pengguna memperjelas aplikasi BCA yang diuji adalah BCA mobile. Matriks diperbarui; myBCA tidak diuji. Langkah penutup adalah pembukaan ketiga aplikasi setelah overlay dihentikan manual.

## 0.1.3 — 2026-12-06 — Kalibrasi kamera mengikuti rotasi

- Pengguna mengonfirmasi nilai 6dp bertahan setelah rotasi dan pulau tetap di layar, tetapi posisi landscape tidak mengikuti kamera. Pengguna memilih pulau mengikuti kamera di sisi layar.
- Memutar koordinat, offset, ukuran jendela sentuh, dan gambar pulau untuk mode kamera pada 0/90/180/270 derajat. API 30+ menggunakan pusat bounding rect DisplayCutout dari WindowMetrics sebagai jangkar bila tersedia. Jika tidak tersedia, memakai pusat sisi kamera berdasarkan rotasi. Mode di bawah status bar tetap memakai area aman dengan pulau horizontal.
- Menjaga kalibrasi portrait 6dp sebagai jarak dari sisi kamera setelah rotasi. Tidak mengubah DataStore atau menambah izin. Menambahkan penjelasan kalibrasi portrait pada halaman pengaturan.
- Menambahkan 9 tes geometri: total 18 unit test lulus (14 geometri, 4 reducer). Build APK utama/instrumentasi berhasil, lint 0 error/11 warning (10 versi lebih baru, 1 saran Canvas.withSave). Tes instrumentasi belum dijalankan.
- APK versionCode 4/versionName 0.1.3 disalin ke Download/PocoIsland-0.1.3-standard-debug.apk; audit izin dan SHA-256 salinan lulus. Penempatan nyata di kedua arah landscape masih menunggu uji pengguna.
- Pengguna merespons positif setelah panduan uji rotasi 0.1.3, kemudian meminta jeda. Hasil per arah tidak dirinci terpisah. Menyimpan checkpoint dan pekerjaan tersisa di START_CODEX/TESTING/ROADMAP; milestone 1 belum dinyatakan selesai. Belum commit/push.

## 0.1.2 — 2026-12-06 — Pemulihan overlay setelah buka kunci

- Pengguna melaporkan pulau hilang setelah rangkaian uji layar terkunci dan tetap hilang saat kembali ke aplikasi, walaupun layanan aktif. Uji pembanding Berhenti/Mulai lalu Home tanpa mengunci berhasil menampilkan pulau di homescreen. Uji visibilitas pada lock screen tidak dapat dinilai karena tema mempunyai Dynamic Island sendiri.
- Mengganti flag receiver layar menjadi RECEIVER_EXPORTED agar broadcast sistem dari komponen dengan UID berbeda dapat diterima. Filter hanya memakai SCREEN_OFF, SCREEN_ON, USER_PRESENT yang dilindungi sistem; aksi tidak dikenal diabaikan. Tetap memeriksa layar menyala dan keyguard terbuka sebelum menampilkan overlay.
- Menambahkan log debug terbatas untuk sinyal layar dan hasil pemeriksaan screenOn/unlocked, tanpa isi layar atau riwayat aplikasi. Tidak menambah izin, polling, atau mengubah pengaturan HyperOS.
- Menambahkan tes instrumentasi bahwa broadcast layar yang dilindungi tidak dapat dipalsukan aplikasi biasa. Tes instrumentasi dikompilasi, belum dijalankan karena instalasi USB dibatasi.
- Build 0.1.2/versionCode 3 berhasil; 9 unit test lulus; lint 0 error/10 peringatan pembaruan versi. Audit izin APK lulus. APK disalin ke Download/PocoIsland-0.1.2-standard-debug.apk dengan checksum cocok. Pembaruan dan uji ulang lock/unlock pada POCO masih menunggu pengguna.
- Pengguna mengonfirmasi pulau kembali setelah kunci/buka layar pada uji 0.1.2: PASS untuk pemulihan setelah unlock. Visibilitas di lock screen masih belum dapat dibedakan dari tema. Pengujian milestone 1 berlanjut ke sentuhan di luar pulau dan keandalan lainnya.
- Pengguna mengonfirmasi geser homescreen, ketuk ikon aplikasi, scroll Setelan, dan membuka keyboard berjalan normal saat overlay aktif: PASS untuk sentuhan di luar pulau pada skenario tersebut. Uji rotasi dan penyimpanan kalibrasi berlanjut.

## 0.1.1 — 2026-12-06 — Perbaikan awal overlay milestone 1

- Pengguna melaporkan tombol Mulai pada POCO menampilkan "Android menolak memulai overlay". ADB memastikan izin overlay allow dan tidak ada layanan berjalan setelah kegagalan. Exception asli tidak dapat diidentifikasi dari log lama karena sebelumnya ditangkap tanpa dicatat.
- Memperbaiki pelanggaran kontrak API: StandardOverlayHost kini membuat display context untuk layar utama sebelum createWindowContext, sehingga dapat dibuat dari context non-visual milik Service.
- Mengganti pesan awal yang langsung menyalahkan penolakan Android dengan pesan kegagalan penyiapan overlay; menambahkan log exception khusus PocoIsland pada build debug.
- Menambahkan tes regresi instrumentasi untuk pembuatan host dari application context non-visual. Tidak memulai overlay atau melakukan tap. Dependensi tes hanya masuk APK tes.
- Menaikkan versionCode ke 2 dan versionName ke 0.1.1 agar dapat dipasang sebagai pembaruan. Hasil build dan batas pengujian dicatat di TESTING.md; keberhasilan overlay di POCO belum dikonfirmasi.
- Validasi 0.1.1: build utama dan APK instrumentasi berhasil; 9 unit test lulus; lint 0 error/10 peringatan pembaruan versi. Tes instrumentasi belum dijalankan. Audit izin APK lulus. APK 0.1.1 disalin ke Download POCO, SHA-256 cocok; menunggu pengguna memperbarui dan mencoba Mulai.
- Uji ulang POCO berhasil: pengguna melihat overlay bertuliskan PocoIsland. ADB memverifikasi APK 0.1.1/versionCode 2, OverlayService foreground aktif, dan izin overlay allow/running. Uji berhenti, kalibrasi, keandalan, dan aplikasi finansial belum selesai; milestone 2 belum dimulai.
- Pengguna mengonfirmasi ketuk pulau untuk berhenti lalu Mulai lagi berhasil. Posisi pulau dilaporkan terlalu jauh di bawah kamera; kalibrasi posisi belum selesai. Tidak mengubah kode atau menambah izin.
- Kalibrasi lanjutan: pengguna melaporkan jarak atas 6 dp cocok di POCO setelah panduan mode mendekati kamera. Posisi vertikal portrait diterima; uji rotasi, penyimpanan ulang, dan lock/unlock masih menunggu hasil. Default kode tidak diubah.

## Pembaruan rencana pengujian — 2026-12-06

- Pengguna sudah memiliki POCO X8 Pro Max; pindahkan perangkat uji utama dari realme ke POCO pada README, PRD, ROADMAP, START_CODEX, dan checklist TESTING. realme tetap dapat dipakai sebagai pembanding.
- `adb devices -l` belum mendeteksi perangkat. Belum memasang APK, menjalankan uji fisik, atau membaca versi Android/HyperOS. Kode aplikasi tidak berubah.
- Pemeriksaan lanjutan setelah pengguna menyambungkan USB: POCO terdeteksi dengan status `device`; Android 16/API 36, model 2602BPC18G, HyperOS build OS3.0.304.0.WPLIDXM. PocoIsland belum terpasang; baseline bank dan pengujian aplikasi masih menunggu pengguna.
- Baseline dari pengguna: GoPay berhasil dibuka sebelum PocoIsland terpasang; login/navigasi belum dikonfirmasi. BCA Mobile dan Bank Jago belum tersedia, tetap belum diuji.
- Percobaan pemasangan APK melalui ADB gagal: INSTALL_FAILED_USER_RESTRICTED, "Install canceled by user". Menunggu langkah manual pada ponsel; belum ada uji overlay.
- Pengguna melaporkan Install via USB meminta SIM. APK disalin ke Download/PocoIsland-0.1.0-standard-debug.apk untuk pemasangan manual; checksum SHA-256 salinan cocok. Tidak mengubah pengaturan keamanan; pemasangan manual dan uji overlay belum dikonfirmasi.
- Pengguna mengonfirmasi instalasi manual berhasil; diverifikasi ADB menemukan com.pocoisland.app. Izin SYSTEM_ALERT_WINDOW masih ignore (belum diberikan). Uji halaman dan overlay belum dikonfirmasi; izin tetap diberikan manual oleh pengguna.
- Pengguna menyelesaikan pemberian izin overlay secara manual; ADB memverifikasi SYSTEM_ALERT_WINDOW allow. Tidak ada layanan PocoIsland yang berjalan setelah izin diberikan, sesuai alur mulai eksplisit. Uji Mulai/Berhenti belum dikonfirmasi.

## 0.1.0 — 2026-12-06 — Milestone 1

- Membuat proyek Android satu modul dengan Kotlin bawaan AGP 9.1.1, Compose, Gradle Wrapper 9.4.1, minSdk 26, compile/target SDK 37. Hanya flavor standard, application ID `com.pocoisland.app`.
- Menambahkan layar pengaturan berbahasa Indonesia: status izin, tautan ke pengaturan sistem, Mulai/Berhenti, kalibrasi x/y/lebar/tinggi, reset, dan pilihan di bawah status bar.
- Menyimpan kalibrasi lokal dengan DataStore; tidak menyimpan status berjalan.
- Menambahkan standard overlay menggunakan WindowManager TYPE_APPLICATION_OVERLAY, custom View statis, area sentuh terbatas, dan ketuk untuk berhenti.
- Menambahkan foreground service specialUse yang dimulai pengguna, notifikasi layanan dengan aksi berhenti, pemantauan izin berbasis AppOps, serta pelepasan jendela saat layar mati/terkunci. Menghapus callback/receiver/coroutine saat berhenti; START_NOT_STICKY.
- Menambahkan 9 unit test untuk reducer/status izin dan geometri/density/inset/rotasi.
- Memperbaiki path Windows yang ditemukan lint dan menghindari resource internal status bar. API 26–29 memakai estimasi 24dp untuk frame awal sebelum WindowInsets tersedia; perlu verifikasi perangkat.
- Menginisialisasi Git lokal dan remote sesuai URL pengguna. Belum commit/push. local.properties, hasil build, dan kunci signing diabaikan Git.
- Validasi: build APK berhasil, 9 unit test lulus, lint final 0 error/8 peringatan pembaruan versi. Audit izin manifest/APK lulus. Belum diuji di emulator atau ponsel. Hasil dan langkah uji perangkat dicatat di TESTING.md. Milestone 2 belum dimulai.
