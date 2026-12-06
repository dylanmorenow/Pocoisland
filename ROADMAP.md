# Ten-day flexible roadmap
1–2: generated Android project, blank APK, device connection, Kotlin/lifecycle basics.
3–4: standard overlay proof of concept, calibration, stop tile; test banks; enhanced minimal service experiment only after standard baseline.
5–6: state reducer, custom View, spring transitions, gestures, unit tests.
7–8: battery events, media sessions, notification allowlist; optional Bluetooth.
9–10: settings, cleanup, profiling, POCO alpha. No guarantee all milestones fit ten days.
POCO X8 Pro Max is available as of 2026-12-06. Start device validation directly on POCO: record exact model/firmware, test geometry and banks, HyperOS background/autostart, high refresh rate and battery. Use realme as an optional comparison device. Choose default engine based on evidence.

## Milestone 1 — dimulai 6 Desember 2026

Lingkup dari START_CODEX.md: proyek Android tervalidasi, layar pengaturan Compose, alur izin eksplisit, standard overlay, kalibrasi posisi/ukuran, mulai/berhenti, cleanup, serta tes state/geometri.

Pembaruan uji: pada 0.1.1, perpindahan langsung ke Home berhasil, tetapi setelah rangkaian lock/unlock pulau tetap hilang sementara layanan aktif. Pada uji 0.1.2, pengguna mengonfirmasi pulau kembali setelah unlock tanpa Mulai. Geser homescreen, ketuk ikon, scroll Setelan, dan keyboard dengan overlay aktif juga normal menurut pengguna. Tampilan lock screen belum dapat dibedakan dari Dynamic Island tema. Uji orientasi, penyimpanan posisi, tombol Berhenti terpisah, pencabutan izin, dan aplikasi finansial masih belum selesai. Milestone 1 belum selesai.

Versi lokal terbaru 0.1.3 sudah dibangun dengan 18 unit test lulus; hasil lengkap ada di TESTING.md. Uji POCO sebelumnya sudah memvalidasi izin manual, pulau muncul, ketuk untuk berhenti/Mulai lagi, pemulihan unlock pada 0.1.2, serta sentuhan luar/keyboard. Nilai portrait 6dp bertahan setelah rotasi, tetapi penyelarasan kamera landscape pada 0.1.2 gagal. Pengguna memilih mengikuti kamera di sisi layar; 0.1.3 menerapkan geometri dan area sentuh yang ikut rotasi, menunggu uji nyata kedua arah landscape. Baseline GoPay terbatas berhasil dibuka; BCA dan Jago belum tersedia. Tombol Berhenti terpisah, pencabutan izin, ketahanan penyimpanan/proses, dan kompatibilitas aplikasi finansial masih menunggu uji. Berhenti untuk review pengguna sebelum milestone 2; enhanced/accessibility dan integrasi lain belum ditambahkan.

## Jeda pengguna — 6 Desember 2026

Pengguna merespons positif setelah panduan uji 0.1.3 lalu meminta berhenti dulu. Pengembangan dijeda; lanjut hanya setelah pengguna meminta. Checkpoint utama ada di START_CODEX.md. Sisa milestone 1: tombol Berhenti terpisah, pencabutan izin, force stop/persistensi, kompatibilitas GoPay, dan keandalan lain. Detail landscape per arah dapat dikonfirmasi saat lanjut. Lock screen masih tidak dapat dinilai karena tema Dynamic Island. Milestone 2 belum dimulai. Pengguna kemudian mengizinkan commit lokal; lihat git log/status untuk hasilnya. Push ke GitHub belum dilakukan.
