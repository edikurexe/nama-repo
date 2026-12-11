---
Phase: phase19-map-detail
Status: done
Depends on: T18.2 (lanjutan, kartu peta snapshot D-175)
Related: D-177, D-178, D-179
---

# Feature Report — T19.1–T19.3: Halaman peta detail interaktif

**Tanggal:** 2026-12-11
**Branch:** `feature/T19.1-T19.3-map-detail`
**Status:** Selesai; regression check penuh di `main` lulus 2026-12-11 (§12). Belum ada uji langsung oleh pemilik.

## 1. Ringkasan
Tap area peta di kartu Rute atau Riwayat membuka halaman full-screen berisi `MapView` MapLibre hidup: geser/zoom/rotasi, tombol zoom +/-, tombol "tampilkan seluruh rute", toggle 2D/3D (pitch 60 derajat, bangunan 3D), penanda Mulai (hijau) dan Selesai (merah). Di Riwayat garis rute berwarna per kecepatan (biru lambat, kuning, merah cepat) dengan legenda; di Rute garis polos warna aksen (data kecepatan tidak ada). Bagian kartu selain peta tetap membuka detail ride/rute seperti sebelumnya.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `ActivityConfig.MAP_DETAIL_MAX_POINTS` (1500) | Batas titik ride untuk halaman peta (grafik tetap 300). |
| UI bersama (`:ui-common`) | `RouteMapDetail.kt` (`RouteMapDetailScreen`), `SpeedGradient.kt`, `OfflineMapStyle.kt` (`isDetail`), `RouteMap.kt` (helper jadi `internal`), `ic_plus.xml`, string `map_detail_*` (en + in) | Layar stateless + MapView lifecycle; style detail menambah layer extrusion, `route_speed` (line-gradient, `lineMetrics`), `endpoints`. |
| Presentation | `:feature-routes` `RouteMapDetailViewModel`/`RouteMapDetailRoute`; `:feature-history` `ActivityMapDetailViewModel`/`ActivityMapDetailRoute`; `RoutesScreen`/`HistoryScreen` (peta kartu `clickable`) | Tidak ada ketergantungan antar fitur (ARCH-02). |
| App | `RideCompNavHost` (`route_map/{routeId}`, `activity_map/{activityId}`) | |

## 3. Dependency baru
Tidak ada. MapLibre 13.7.1 sudah di catalog; tile OpenFreeMap yang sudah dipakai. Tidak ada API key/akun.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| `MapView` (RouteMapDetail) | Composable masuk komposisi (`onCreate`), `onStart/onResume` mengikuti lifecycle | `DisposableEffect.onDispose`: `onPause/onStop/onDestroy` + observer dilepas | 7x buka-tutup halaman beruntun di RMX3830: tanpa crash; `dumpsys meminfo` Activities=1; tidak ada laporan LeakCanary di logcat |
| Jaringan tile | hanya saat `mapSource.isOnline` (`MapLibre.setConnected`) | | sama dengan `RouteMap` |
Terdaftar di 09-RELIABILITY-RULES §1 (baris MapView diperluas). Tidak ada GPS/BLE/wakelock di halaman ini.

## 5. Checklist kode
Tanpa `!!`, tanpa magic number (konstanta bernama), string di `strings.xml` (en + in), `collectAsStateWithLifecycle`, screen stateless, dispatcher diinjeksi (`DispatcherProvider` untuk konversi titik). Detekt: dua `@Suppress` beralasan (`SpreadOperator` pada vararg API MapLibre maks 100 stop; `TooManyFunctions` pada `AppRoutes`).

## 6. Hasil testing
- Unit test baru: 4 (`SpeedGradientTest`: tanpa garis, urutan fraksi & level lambat/cepat, kecepatan konstan, batas stop).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: BUILD SUCCESSFUL (lulus semua).
- Uji perangkat (realme RMX3830, Android 15, build debug via adb, 2026-12-11):
  - Riwayat: tap peta kartu membuka halaman; gradient kecepatan, marker, legenda, tombol tampil benar. 3D: bangunan extrusion muncul dari tile yang sama saat zoom dekat + pitch.
  - Rute: tap peta kartu membuka halaman, garis polos + marker.
  - Buka-tutup 7 kali beruntun + Home dan kembali: tanpa crash (`FATAL` 0), `Activities: 1`.
  - Tema gelap dan terang dicek; di tema terang tombol kontrol tak terlihat (warna sama dengan peta), diperbaiki dengan border tipis, lalu dicek ulang. Tema dikembalikan ke Gelap.
  - StrictMode: tidak ada pelanggaran dari halaman baru. Ada pelanggaran lama `IncorrectContextUse` dari `MapSnapshotter.createTextView` (kartu Riwayat/Rute, kode Fase 18/D-175, bukan dari Fase 19); dicatat di §9.
  - LeakCanary: tidak ada laporan di logcat sepanjang sesi.
- Uji ulang build release/R8: tidak dilakukan.

## 7. Keamanan
- Input luar: hanya titik dari DB lokal; tanpa intent/jaringan baru. Komponen ter-export / izin baru: tidak ada. Tidak ada data lokasi di log. Tile lewat HTTPS yang sama (D-90). Secret: tidak ada.
- Dependency baru: tidak ada. Lint Security lulus.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada. Breakdown PHASE-PLAN digabung (D-179: T19.1 riset dilebur ke laporan ini).

## 9. Risiko & bug yang diketahui
- Gap yang dilaporkan di versi awal (320 dp, landscape, offline, release, ride riil, kontras) sudah ditutup, lihat §11.
- StrictMode `IncorrectContextUse` dari `MapSnapshotter` (kartu D-175): temuan lama, belum ditulis di BUGS.md Fase 18; sudah dicatat di BUGS.md T18.2 (open), perlu task terpisah.
- Menunggu penerimaan pemilik dan merge.

## 10. Cara menguji (untuk pemilik proyek)
1. Riwayat: tap peta pada kartu ride, cek garis warna kecepatan, tombol 2D/3D, recenter, +/-.
2. Rute: tap peta kartu rute, cek garis dan marker.
3. Zoom dekat ke kota lalu tekan 2D/3D untuk melihat bangunan.
4. Buka-tutup halaman berkali-kali, pantau memori/LeakCanary.

## 11. T19.4 — Penutup: semua gap diperbaiki dan diuji (2026-12-11, RMX3830, Android 15)
Commit lanjutan di branch yang sama. Perubahan kode: warna bangunan 3D, inset kamera, tata letak kontrol landscape.

| # | Poin | Hasil |
|---|---|---|
| 1 | Kontras tombol tema terang | Border `RideCompDimens.borderThin` + `RideCompColors.divider` pada tombol bulat dijadikan **fix final** (token tema, bukan hardcode). Dicek gelap dan terang di perangkat: tombol terlihat jelas di keduanya. |
| 2 | Kontras bangunan 3D | Atap extrusion = `lerp(map.building, textPrimary, 0,22)` (satu warna rata, tanpa bayangan/gradien/shading tambahan, biaya render sama). Dicek gelap dan terang, online dan region offline: bangunan terbaca jelas. |
| 3 | 320 dp | `wm density 360` pada layar 720 px = 320 dp. Legenda, 4 tombol, judul, atribusi tidak kepotong/overflow. |
| 4 | Landscape | Rotasi 90 derajat (debug dan release): tombol berpindah jadi satu baris di bawah kanan, legenda utuh, tidak crash, rotasi kembali mempertahankan state 2D/3D. Catatan: area peta pendek karena header dan bottom nav bawaan aplikasi memakai ruang (desain app, bukan halaman ini). |
| 5 | Offline | (a) Wi-Fi/data mati dengan cache tile: peta tampil dari cache. (b) cache dihapus + offline + tanpa region: tidak crash, hanya garis rute di latar kosong. (c) region Protomaps DI Yogyakarta diunduh (21 MB) lalu offline + cache dihapus: peta, garis gradient, dan bangunan 3D (properti `height`) tampil, atribusi "Protomaps" benar. Catatan kecil: pesan "butuh internet atau peta offline" tidak muncul di kasus (b) karena status cache dianggap ada setelah file cache dibuat ulang kosong; tidak berbahaya. |
| 6 | Build release (R8) | `assembleRelease` lulus; APK arm64 dipasang di atas aplikasi rilis pemilik (data utuh, hanya dibaca). Halaman peta berjalan di R8 termasuk `line-gradient`, 3D, rotasi. `gfxinfo` (66 frame, geser+zoom+3D): p50 14 ms, p90 19 ms, p95 20 ms, jank 1,5 persen; GPU p95 9 ms. Buka-tutup 14 kali: `Activities: 1`, PSS stabil sekitar 175–200 MB (tidak naik), tanpa `FATAL EXCEPTION`. |
| 7 | Data ride riil | Debug: ride simulasi (GPS simulator `SimulatedRide`, kecepatan 25–32 km/jam, berhenti tiap siklus) disimpan dan dibuka: gradient biru-kuning-merah bervariasi mengikuti kecepatan. Release: ride asli pemilik 41,8 km menampilkan gradient dengan variasi nyata. |

Tambahan: kamera memberi ruang kosong di kanan (portrait) agar garis dan marker Mulai tidak tertutup tombol; ditemukan saat uji ride simulasi (marker Mulai sempat tertutup tombol).

Verifikasi akhir: `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug assembleRelease` BUILD SUCCESSFUL; `check-docs-links.sh` dan `check-status-sync.py` exit 0. StrictMode lama dari `MapSnapshotter` dicatat di `../../phase18-ui-redesign/T18.2-redesign-latihan/BUGS.md` (open).

Temuan di luar lingkup: di Setelan, baris "Peta" saat subtitle panjang membuat judul terpecah vertikal (satu huruf per baris) pada lebar 360 dp; tidak diperbaiki (bukan Fase 19).

## 12. Regression check penuh di `main` (47ea29d + perbaikan kecil), 2026-12-11
Perangkat RMX3830, build debug dari `main`, simulator GPS.
| Poin | Hasil |
|---|---|
| Buka dari kartu Riwayat: marker Mulai/Selesai, gradient biru ke merah, legenda | Lulus |
| Buka dari kartu Rute (garis polos, tanpa data kecepatan) | Lulus, tanpa crash |
| Zoom +/-, fit-to-route, toggle 2D/3D (pitch) | Lulus. Rotasi dengan dua jari tidak bisa disimulasikan lewat adb; gesture diaktifkan di kode, tidak diuji |
| Tema gelap dan terang (kontras tombol, bangunan 3D) | Lulus |
| 320 dp (360 px density) dan landscape | Lulus setelah perbaikan BUG-tilt-fit-clipped (lihat BUGS.md) |
| Offline: region Protomaps + tanpa cache; rute di luar region | Lulus: peta region tampil; di luar region hanya garis, tanpa crash |
| Buka-tutup 12x | `Activities: 1`, tanpa `FATAL`, tanpa laporan LeakCanary, tanpa StrictMode dari halaman peta |
| Baris Setelan "Peta" (gelap dan terang) | Judul tidak terpecah lagi |
