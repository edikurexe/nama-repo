---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T3.4
Related: T11.12
---

# Feature Report — T11.13: Paket peta per provinsi

**Tanggal:** 2026-11-20
**Branch:** `feature/T11.13-region-packs`
**Status:** Selesai sesuai cakupan yang dipilih pemilik (skrip lengkap untuk 38 provinsi; uji & unggah 1 provinsi)

## 1. Ringkasan
Skrip `scripts/maps/build-regions` (Python 3 standar, di Mac pemilik) memotong build harian Protomaps per provinsi lewat `pmtiles extract --bbox` (HTTP Range, tanpa mengunduh planet), memverifikasi file, mencatat SHA-256 dan ukuran, mengunggah ke GitHub Release `maps-YYYY-MM` (dengan konfirmasi), lalu menulis **indeks wilayah** yang ikut APK untuk T11.12. Bbox 38 provinsi tersimpan di `scripts/maps/provinces.json`. Uji dan unggahan pertama: **DI Yogyakarta**, rilis publik `maps-2026-11`.

## 2. Perubahan per lapisan
| Bagian | File | Keterangan |
|---|---|---|
| Skrip pemilik | `scripts/maps/build-regions`, `provinces.json`, `README.md` | Perintah `bboxes`, `extract`, `upload`, `index` |
| App | `app/src/main/assets/maps/regions.json` | Indeks skema 1 (670 byte): DI Yogyakarta, url rilis, ukuran, SHA-256; dibaca di T11.12 |
| Atribusi & lisensi | `ui-common` `map_attribution`, `license_openstreetmap.txt` | "© OpenStreetMap contributors, Protomaps"; paket provinsi & OpenFreeMap disebut di teks ODbL |
| Test | `UpdateUseCasesTest` | Tag `maps-2026-11` tidak pernah dianggap pembaruan aplikasi |

## 3. Dependency baru
Tidak ada di aplikasi. Alat di Mac: `pmtiles` 1.31.2 (Homebrew, BSD-3) dipasang atas izin pemilik dan **dicopot lagi setelah task selesai** atas permintaan pemilik (pasang ulang lewat README saat membuat paket).

## 4. Resource & siklus hidup
Tidak ada resource runtime baru (indeks belum dibaca aplikasi sampai T11.12).

## 5. Checklist kode
- [x] Konstanta bernama di skrip (zoom, batas 300 MB, jeda Nominatim, bbox Indonesia); tanpa paket Python tambahan.
- [x] File besar di luar repo (`~/RideComp-maps`); file `.part` diganti hanya setelah `pmtiles verify`.
- [x] Unggah meminta konfirmasi "yes"; rilis peta tidak menimpa rilis aplikasi.

## 6. Hasil testing
- Bbox 38 provinsi dari Nominatim; semua divalidasi berada di dalam batas Indonesia.
- DI Yogyakarta (build `20261118`, basemap v4.15.2, zoom 0–14): **21,3 MB, ±22 detik**, `pmtiles verify` lulus, header PMTiles v3/MVT/gzip.
- Diunggah ke `maps-2026-11`; file yang diunduh ulang dari URL rilis memiliki SHA-256 sama dengan manifest.
- Uji perangkat (realme RMX3830, subagent Sonnet): file diimpor lewat Setelan → Peta → impor: diterima tanpa error ("di-yogyakarta · 21 MB"), lalu dihapus lagi beserta file yang didorong ke HP; HP kembali seperti semula.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL, exit 0; `assets/maps/regions.json` ada di APK.

## 7. Keamanan
- Aplikasi: tidak ada izin, jaringan, atau komponen baru. Indeks memuat SHA-256 yang wajib dicocokkan di T11.12 sebelum file dipakai (bersama validasi header PMTiles yang sudah ada).
- Skrip: HTTPS saja (Protomaps, Nominatim, GitHub); tanpa token di repo (`gh` memakai login pemilik); User-Agent proyek tanpa data pribadi.
- Cek pembaruan aplikasi tetap mengabaikan rilis peta (pola versi + test).
- Secret scan: hook pre-commit bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Zoom 0–14, bukan 0–15 (pilihan pemilik): file ±3–4× lebih kecil dan kemungkinan tidak perlu dipecah per kabupaten. Skrip tetap menandai file > 300 MB.
- Baru 1 dari 38 provinsi dibuat dan diunggah (pilihan pemilik); 37 lainnya dijalankan pemilik dengan `extract` → `upload` → `index`.

## 9. Risiko & bug yang diketahui
- GitHub menampilkan rilis `maps-2026-11` sebagai "Latest" karena rilis aplikasi berstatus pre-release (hanya tampilan halaman Releases; aplikasi tidak terpengaruh).
- Bbox provinsi kepulauan mencakup laut luas, jadi tawaran wilayah di T11.12 bisa tumpang tindih di perbatasan; T11.12 akan memilih wilayah dengan bbox terkecil yang memuat lokasi.
- StrictMode 111 ms saat kembali dari pemilih file impor (fitur impor T3.4, bukan kode baru): masuk daftar task `fix/` StrictMode.

## 10. Cara menguji (untuk pemilik proyek)
1. `brew install pmtiles`, lalu `scripts/maps/build-regions extract --only jawa-tengah` → file di `~/RideComp-maps`.
2. `scripts/maps/build-regions upload --release maps-2026-11` → ketik `yes`.
3. `scripts/maps/build-regions index --release maps-2026-11` → commit `regions.json`.
