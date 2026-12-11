# Rencana Fase 19: Halaman Peta Detail Interaktif

**Status:** T19.1–T19.3 dikerjakan 2026-12-11 (pemilik mendelegasikan keputusan, "pilih yang terbaik"), branch `feature/T19.1-T19.3-map-detail`, menunggu review. Keputusan: D-177 (3D feasible tanpa dependency/API key), D-178 (line-gradient), D-179 (pintu masuk & struktur). Dikerjakan setelah revisi T18.2 lanjutan (branch `feature/T18.2-redesign-latihan-lanjutan`) diterima/di-merge dan setelah Fase 17 selesai, sesuai urutan roadmap (satu fase per sesi).
**Acuan:** kartu peta Rute & Riwayat hasil T18.2 lanjutan §16 (`rememberRouteSnapshot`, D-175); `docs/core/09-RELIABILITY-RULES.md` (siklus hidup `MapView`); `docs/core/08-CODING-RULES.md`; `gradle/libs.versions.toml` (MapLibre `13.7.1`, `android-sdk-opengl` sudah ada — **tanpa dependency baru**).

---

## 1. Latar belakang & tujuan

Kartu peta di Rute & Riwayat saat ini hanya snapshot statis (bitmap off-screen, D-175). Pemilik minta: klik peta itu → buka halaman full-screen dengan peta MapLibre hidup, bisa di-interaksi (zoom in/out, recenter ke posisi/bounds awal), toggle 2D/3D (atau perspektif lain), serta marker & objek sekitar dipercantik.

## 2. Keputusan yang sudah diambil (sesi perencanaan 2026-12-11)

1. **Fase baru nomor 19**, bukan sisipan Fase 18 — dikerjakan setelah Fase 17 & revisi T18.2 lanjutan selesai/di-merge.
2. **Style peta untuk 3D (building extrusion) dicek saat implementasi** (T19.1, riset) — perlu style/tile vector yang punya layer bangunan; opsi (OpenFreeMap, MapTiler free tier, dll.) dan biaya/lisensinya dilaporkan dulu sebelum dipakai (kalau butuh API key/akun → persetujuan eksplisit, DEP-02/SEC terkait).
3. **Garis rute pakai gradient kecepatan** per segmen (bukan warna polos) — perlu hitung speed per titik track dan render multi-segment line (MapLibre `LineLayer` dengan beberapa source, atau `line-gradient` expression kalau tersedia di versi MapLibre terkunci — dicek saat implementasi).
4. **Tanpa dependency baru** — MapLibre native sudah di catalog (`maplibre`, `maplibre-android`), mendukung pitch (3D tilt) & kamera bounds secara native.

## 3. Lingkup

- Halaman baru full-screen: `MapView` MapLibre hidup (bukan snapshot), dibuka dari klik kartu peta di Rute & Riwayat (bawa `rideId`/`routeId`).
- Kontrol: recenter ke bounds rute awal, zoom in/out (tombol selain gesture), toggle 2D/3D (pitch kamera), rotasi/bearing — detail interaksi mana yang masuk MVP vs follow-up ditentukan saat breakdown task resmi.
- Visual: marker custom start/finish, garis rute gradient kecepatan, layer bangunan 3D (kalau style yang dipilih mendukung dan tanpa pelanggaran `11-SECURITY-RULES.md`/tile provider yang melarang bulk download).
- Siklus hidup `MapView` (`onStart/onStop/onDestroy` sesuai Compose lifecycle) terdaftar di tabel reliabilitas §1 (09-RELIABILITY-RULES.md) — tidak ada resource (GPS/BLE) aktif di halaman ini karena bukan rekaman.

## 4. Yang TIDAK termasuk (di luar scope kecuali diminta ulang)

- Tidak mengubah kartu snapshot Rute/Riwayat itu sendiri (hanya tambah `onClick` ke halaman baru).
- Tidak mengganti tile style default dipakai di tempat lain (mode rekaman/navigasi) kecuali pemilik minta.

## 5. Task breakdown (draft — direvisi saat breakdown resmi via `writing-plans`, perlu persetujuan sebelum T19.1 dimulai)

- [x] **T19.1** — Riset style/tile 3D building + opsi `line-gradient` MapLibre versi terkunci; lapor pilihan & dampak (biaya, lisensi, ukuran APK) ke pemilik sebelum lanjut.
- [x] **T19.2** — Halaman `RouteMapDetailScreen` + navigasi dari kartu Rute & Riwayat, kontrol dasar (recenter, zoom, toggle 2D/3D).
- [x] **T19.3** — Marker custom + garis rute gradient kecepatan + layer 3D (kalau T19.1 menemukan opsi yang layak).
- [ ] **T19.4** — Verifikasi & uji perangkat (low-end, LeakCanary/StrictMode, lifecycle MapView, 320 dp, light/dark theme) + Feature Report + penutup fase.

## 6. Acceptance criteria (ringkas)

- Klik peta di kartu Rute/Riwayat membuka halaman detail interaktif tanpa crash, tanpa leak (`MapView` dilepas benar).
- Zoom, recenter, toggle 2D/3D berfungsi; tidak ada GPS/BLE/wakelock aktif di halaman ini.
- Tanpa dependency baru tanpa persetujuan tercatat di `reports/DECISIONS.md`.
- `ktlintCheck detekt lint test koverVerify assembleDebug` + `check-docs-links.sh`/`check-status-sync.py` lulus.

## 7. Dampak data & dokumen

- Kemungkinan tidak ada perubahan skema DB (reuse data track existing).
- Keputusan style tile 3D & pendekatan gradient dicatat di `reports/DECISIONS.md` saat T19.1 selesai.
