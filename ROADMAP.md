# Ten-day flexible roadmap
1–2: generated Android project, blank APK, device connection, Kotlin/lifecycle basics.
3–4: standard overlay proof of concept, calibration, stop tile; test banks; enhanced minimal service experiment only after standard baseline.
5–6: state reducer, custom View, spring transitions, gestures, unit tests.
7–8: battery events, media sessions, notification allowlist; optional Bluetooth.
9–10: settings, cleanup, profiling, POCO alpha. No guarantee all milestones fit ten days.
POCO X8 Pro Max is available as of 2026-12-06. Start device validation directly on POCO: record exact model/firmware, test geometry and banks, HyperOS background/autostart, high refresh rate and battery. Use realme as an optional comparison device. Choose default engine based on evidence.

## Milestone 1 — dimulai 6 Desember 2026

Lingkup dari START_CODEX.md: proyek Android tervalidasi, layar pengaturan Compose, alur izin eksplisit, standard overlay, kalibrasi posisi/ukuran, mulai/berhenti, cleanup, serta tes state/geometri.

**Status: implementasi dan rangkaian uji dasar 0.1.3 siap untuk review pengguna.** Build terakhir berhasil, 18 unit test lulus, lint 0 error/11 warning. Kode aplikasi tidak berubah pada sesi QA lanjutan. Ini proof of concept milestone 1, bukan klaim lolos release gate.

Hasil pengguna pada POCO: Mulai/Berhenti, ketuk pulau, pencabutan/pemberian ulang izin tanpa mulai otomatis, force stop/buka ulang dengan kalibrasi 6dp tersimpan, homescreen/sentuhan luar/keyboard, dan pemulihan unlock berhasil. Landscape yang mengikuti kamera diterima setelah perbaikan 0.1.3, tetapi rincian per arah belum dicatat terpisah. BCA mobile, GoPay, dan Bank Jago normal pada pembukaan/penggunaan rutin yang dicoba saat idle, aktif, serta dihentikan manual, tanpa transaksi. Bukti lengkap dan batas hasil ada di TESTING.md.

## Catatan sebelum milestone berikutnya

Lock screen masih INCONCLUSIVE karena tema Dynamic Island. Dua tes instrumentasi belum dijalankan; baseline sebelum pemasangan BCA/Jago tidak tersedia. Reboot, proses dibunuh OS, semalam, dan performa release belum diuji/diukur. Jangan mengubah catatan ini menjadi klaim lulus penuh. Rencanakan retest relevan ketika perilaku terkait diubah.

## Titik review pengguna

Checkpoint ada di START_CODEX.md. Snapshot kode fbd2ac7 sudah dipush; hasil QA lanjutan disimpan sebagai pembaruan dokumentasi. Tunggu review/arahan pengguna, lalu jelaskan lingkup dan kriteria penerimaan milestone 2 sebelum mulai. Enhanced/accessibility, media, notifikasi, dan integrasi baterai belum ditambahkan.
