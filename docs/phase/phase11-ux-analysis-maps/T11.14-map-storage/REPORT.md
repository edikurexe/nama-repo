---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T3.4, T11.11, T11.13, T11.12
Related: -
---

# Feature Report — T11.14: Penyimpanan, baterai, keamanan peta offline

**Tanggal:** 2026-11-20
**Branch:** `feature/T11.14-map-storage`
**Status:** Selesai (opsi dipilih pemilik; uji HP lulus)

## 1. Ringkasan
Batas total peta offline yang bisa dipilih (500 MB / **1 GB** / 2 GB) untuk peta impor dan peta provinsi bersama. Peta yang tidak muat ditolak dengan pesan yang jelas. Setelan → Peta memberi peringatan kalau sisa ruang HP kurang dari 500 MB. Unduhan langsung gagal kalau server menyebut ukuran yang tidak sesuai indeks. File sementara usang dibersihkan otomatis. Atribusi gabungan tampil saat cache dan peta wilayah tampil bersama. Teks panduan Peta diperbarui.

Syarat yang sudah dipenuhi task sebelumnya: validasi header PMTiles (T3.4), HTTPS saja dan unduhan yang bisa dibatalkan (T11.12), atribusi peta offline OSM + Protomaps (T11.13).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `OfflineMapLimit` (+`roomFor`), `OfflineMapConfig.LOW_SPACE_WARNING_BYTES`, `MapImportError/MapPackError.TOTAL_LIMIT`, `RideSettings.offlineMapLimit`, `ImportOfflineMapUseCase` (sisa batas), `MapLimitCheck`, `MapPackDownloads` (cek batas), `ObserveMapRegionsUseCase` (bersihkan file sementara), `OfflineMapRepository.import(maxBytes)/cleanTemporary` | |
| Data (`:data`) | `SettingsKeys.OFFLINE_MAP_LIMIT`, mapper | Tanpa migrasi |
| Platform (`:platform`) | `AndroidOfflineMapStore` (batas saat impor, `cleanTemporary`, penanda impor berjalan), `AndroidMapPackDownloader` (cek `Content-Length`) | |
| Presentation | Setelan → Peta: chip batas, peringatan ruang, pesan batas; Beranda: pesan batas; teks panduan | en/id |
| Design system | `RouteMap` atribusi gabungan | |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource baru. Pembersihan file berjalan di IO saat daftar wilayah dibaca.

## 5. Checklist kode
- [x] Batas sebagai enum; konstanta ruang di `OfflineMapConfig`; tanpa magic number.
- [x] `when` exhaustive untuk error baru di Beranda dan Setelan.
- [x] Pembersihan tidak menyentuh impor yang sedang berjalan atau unduhan wilayah yang masih ada di indeks.

## 6. Hasil testing
- Unit test: `OfflineMapUseCasesTest` (impor dalam batas, nama sama mengganti, batas dinaikkan), `MapPackUseCasesTest` (provinsi yang tidak muat ditolak `TOTAL_LIMIT`; daftar nama yang dipertahankan saat pembersihan), test lain disesuaikan.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL, exit 0.
- Uji perangkat (realme RMX3830, dicek langsung): dua file sementara uji (`old-region.download`, `cut.part`) dibuat di `files/maps` lalu **terhapus begitu Beranda dibuka**; Setelan → Peta menampilkan "Batas peta offline" 500 MB / **1,0 GB (terpilih)** / 2,0 GB dengan keterangannya; tanpa peringatan ruang (sisa 12 GB, benar). Logcat tanpa crash.

## 7. Keamanan
- Checklist §D: ukuran unduhan dicek terhadap indeks sebelum menulis (SEC-IN); file sementara tidak tertinggal; tidak ada izin, jaringan, atau komponen baru. 13 poin: N/A atau tidak berubah.
- Android Lint Security: 0 temuan. Secret scan: hook pre-commit bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Tidak ada. Cache tile MapLibre tidak termasuk batas total karena punya batas sendiri (T11.11).

## 9. Risiko & bug yang diketahui
- Peringatan ruang dan penolakan karena batas belum dilihat langsung di HP (sisa ruang 12 GB, tidak ada peta tersimpan); keduanya dicakup unit test dan string.
- Pengukuran anggaran performa §8 dengan build release masuk penutup fase.

## 10. Cara menguji (untuk pemilik proyek)
1. Setelan → Peta → Batas peta offline: pilih 500 MB, lalu impor/unduh peta yang melebihi batas: muncul pesan batas penuh.
2. Kembalikan ke 1 GB.
