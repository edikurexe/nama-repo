# BUGS — T17.2

## LIMITATION-lockscreen-silent-notification-hidden — Notifikasi ride tidak muncul di lock screen saat "Mati (data di notifikasi)" dipakai, tergantung setting privasi pengguna
Status: keterbatasan diketahui (bukan bug kode, tidak ada perbaikan direncanakan — lihat alasan di bawah)
Ditemukan di: uji manual mode layar mati (`ScreenMode.OFF`, 02-DESIGN §6) di realme RMX3830 (Android 15) sesi 2026-12-10, setelah T17.2 (redesign `ProgressStyle`).

**Gejala:** Set "Layar saat ride" ke "Mati (data di notifikasi)", mulai ride, matikan layar fisik via tombol power, nyalakan lagi — notifikasi "Perekaman ride" tidak muncul di lock screen sama sekali (hanya notifikasi lain yang tampil). `dumpsys notification` mengonfirmasi notifikasi tetap aktif & ter-update di background; semua setting notifikasi per-app normal (channel aktif, tidak ada toggle tersembunyi nonaktif).

**Akar masalah:** Setting sistem Android *device-wide* **Settings → Notifications → Notifications on lock screen → "Hide silent conversations and notifications"** (dipilih di device uji). Notifikasi perekaman ride memakai `setSilent(true)` (wajib, BAT-06: update ≤1 Hz tanpa bunyi/getar) — Android sengaja menyembunyikan notifikasi silent dari lock screen saat opsi privasi itu aktif. Ini perilaku standar Android (bukan khusus ColorOS/realme), dan merupakan pilihan privasi pengguna sendiri, bukan sesuatu yang bisa/boleh di-override oleh aplikasi.

**Kenapa tidak diperbaiki:** Satu-satunya cara membuat notifikasi lolos filter ini adalah membuatnya tidak silent (`setSilent(false)` / importance lebih tinggi), yang melanggar BAT-06 — notifikasi akan berbunyi/bergetar/mengganggu setiap kali di-update (berkali-kali per ride). Trade-off itu dinilai jauh lebih buruk daripada keterbatasan ini. Tidak ada task perbaikan dijadwalkan; opsi "Mati (data di notifikasi)" tetap berfungsi penuh untuk pengguna yang setting lock screen-nya "Show conversations, default, and silent" (bukan "Hide silent").

**Dampak:** Hanya memengaruhi *visibilitas* data saat layar mati, bukan perekaman itu sendiri (ride tetap akurat direkam). Pengguna dengan setting privasi lock screen default/longgar tidak terdampak.
