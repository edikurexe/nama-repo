---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.2
Related: T11.2b
---

# Feature Report — T11.2a: StrictMode saat peta dibuat

**Tanggal:** 2026-11-19
**Branch:** `fix/T11.2a-map-strictmode`
**Status:** Diterima (pemilik: "perbaiki dulu sebelum lanjut"; memilih memuat library peta saat peta akan tampil)

## 1. Ringkasan
Uji T11.2 menemukan pelanggaran StrictMode di thread utama saat peta dibuka. Jejak stack lengkap direkam dengan `penaltyListener` sementara (lokal, tidak di-commit), karena ColorOS memotong jejak di log. Ditemukan dua sumber:
1. **±320 ms, sekali per proses aplikasi:** `MapLibre.getInstance()` memuat library native `libmaplibre` (`System.loadLibrary`, baca disk) di thread utama. Terjadi pada peta pertama yang dibuka di layar mana pun.
2. **±8 ms, setiap peta dibuat:** `MapView(context)` membaca atribut tema dari resource (`MapLibreMapOptions.createFromAttributes`). Dengan LazyColumn (T11.2), ini terulang setiap kali peta di-scroll kembali.

Perbaikan: keduanya kini dikerjakan di dispatcher IO sebelum `MapView` dibuat. Selama persiapan, kotak peta kosong dengan ukuran sama, jadi tata letak tidak bergeser.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| UI bersama (`:ui-common`) | `map/MapEngine.kt` (baru) | `LocalMapIoContext` (dispatcher dari aplikasi, CO-03). `MapEngine.loadLibrary`: `LibraryLoader.load()`, yang punya penanda "sudah dimuat" sendiri sehingga panggilan berikutnya langsung kembali. `MapEngine.prepareView`: library + `MapLibreMapOptions` |
| UI bersama (`:ui-common`) | `RouteMap` | `produceState` menyiapkan opsi di IO, lalu `MapView(context, options)`; sebelum siap tidak ada `MapView` |
| UI bersama (`:ui-common`) | `rememberRouteSnapshot` | Snapshotter dimulai setelah library siap |
| App | `MainActivity` | Menyediakan `LocalMapIoContext` dari `DispatcherProvider.io` (Koin) |

## 3. Dependency baru
Tidak ada. `LibraryLoader` dan `MapLibreMapOptions` adalah API publik MapLibre 13.7.1 yang sudah dipakai.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Library native MapLibre | Saat peta pertama akan tampil (pilihan pemilik: bukan saat aplikasi dibuka) | Tetap termuat selama proses hidup (perilaku Android untuk library native) | StrictMode 0 |
| `produceState` persiapan | Saat komposisi peta | Dibatalkan saat peta keluar dari komposisi | Review kode |

## 5. Checklist kode
- [x] Dispatcher diinjeksi (CO-03). Default `EmptyCoroutineContext` hanya untuk preview/test, dan sudah didokumentasikan.
- [x] Tanpa `!!`, tanpa magic number, tanpa catch kosong.
- [x] Tidak ada library yang dimuat saat aplikasi dibuka.

## 6. Hasil testing
- **Build & test:** `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` ✅ exit 0.
- **Uji di realme RMX3830, build debug:**
  - Detail ride dibuka dari proses dingin, lalu 9× scroll turun-naik:
    - **StrictMode: 0 pelanggaran** (sebelumnya 10 × ±320 ms saat dibuka + 1 × ±8 ms per scroll kembali).
    - Peta tampil dan pas dengan rute.
  - Galeri Bagikan, kartu Peta (snapshot), dengan "Sembunyikan awal & akhir rute" dimatikan sementara karena ride uji hanya 0,50 km: peta tampil, StrictMode 0. Opsi itu dinyalakan kembali setelah uji.
  - Tidak ada crash.
- **Frame (debug, buka + 9 scroll):** 404 frame, janky 8,4 %, p99 150 ms. Indikasi saja; angka resmi dengan build rilis di akhir Fase 11.

## 7. Keamanan
Tidak ada input, izin, jaringan, komponen, atau penyimpanan baru. Perilaku `MapLibre.setConnected` tidak berubah. Lint Security 0 temuan.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada.

## 9. Risiko & bug yang diketahui
- **Regresi ditemukan kemudian:** peta tidak tampil saat detail dibuka dari aplikasi dingin. Diperbaiki di T11.2b ([laporan](../T11.2b-map-cold-start/REPORT.md)).
- Peta pertama per proses muncul ±0,3 detik lebih lambat (kotak kosong dulu). Disetujui pemilik.
- Layar ride berpeta memakai `RouteMap` yang sama, jadi ikut diperbaiki. Belum diuji terpisah dengan ride berjalan pada task ini.

## 10. Cara menguji (untuk pemilik proyek)
1. Tutup paksa aplikasi, buka Riwayat, lalu sebuah ride ber-GPS: peta muncul (sekejap kosong) tanpa macet.
2. Scroll ke bawah lalu kembali ke atas: peta muncul lagi.
