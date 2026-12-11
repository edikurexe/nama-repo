---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: -
Related: -
---

# Feature Report — T11.15: Redesign halaman Segmen baru

**Tanggal:** 2026-11-21
**Branch:** `feature/T11.15-segment-editor`
**Status:** Selesai (permintaan pemilik setelah uji lapangan simulasi; desain "Lengkap bertahap" dipilih pemilik; uji HP lulus)

## 1. Ringkasan
Pemilik menilai halaman Segmen baru membingungkan karena hanya ada sketsa garis, grafik dengan slider, dan kolom nama. Halaman ini kini terdiri dari **tiga langkah bernomor**:
- **1 · Pilih bagian:** peta jalan (online, cache, atau file wilayah; sketsa bila tidak ada peta) dengan seluruh ride oranye, bagian terpilih biru, titik mulai hijau, dan titik selesai putih. Ada **pintasan** "Seluruh ride" dan sampai 3 tanjakan terbesar yang terdeteksi, grafik elevasi dengan slider, serta tombol **−/+ 50 m** untuk ujung awal dan akhir.
- **2 · Periksa:** grid statistik bagian terpilih, yaitu Panjang, Kenaikan, Rata-rata (kemiringan), Waktumu dan Kecepatan di ride ini, serta Elevasi (terendah sampai tertinggi), plus peringatan bila panjangnya di luar 200 m–50 km.
- **3 · Beri nama:** kolom nama, kartu penjelasan cara pencocokan segmen, lalu Simpan.

## 2. Perubahan per lapisan
| Lapisan | File | Keterangan |
|---|---|---|
| Domain (`:core`) | `SegmentSelection.kt` (`TrackProfile`, `SegmentSelectionStats`), `LoadTrackOutlineUseCase` (profil resolusi penuh + tanjakan `ClimbDetector`) | Kenaikan memakai `RouteBuilder.ascent` dan rumus kemiringan yang sama dengan segmen tersimpan; waktu diinterpolasi, pencarian biner |
| Presentation | `SegmentEditorUi.kt` (baru), `SegmentEditorViewModel` (`SegmentEditorUseCases`, event `Nudge`/`SelectWholeRide`/`SelectClimb`, sumber peta), string en/id | `SegmentsUi.kt` mengecil |
| Design system | `ic_minus`, `ic_plus` | |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
`RouteMap` (MapView) di layar editor, dengan siklus hidup dan pelepasan sama seperti layar lain (09 §1). Profil track disimpan di ViewModel: tiga array sepanjang jumlah sampel (±260 KB untuk ride 3 jam) dan dilepas bersama ViewModel.

## 5. Checklist kode
- [x] Logika statistik di `:core`; layar hanya menampilkan.
- [x] Konstanta di `SegmentEditorConfig` (langkah 50 m, 3 pintasan tanjakan); tanpa `!!`.
- [x] Preview `@ThemePreviews`; tombol ≥ 48 dp dengan label aksesibilitas ("Mulai maju 50 m", dan seterusnya).

## 6. Hasil testing
- Unit test: `SegmentSelectionTest` (panjang/kenaikan/kemiringan/waktu/kecepatan/elevasi, interpolasi waktu, tanpa altitude, bagian kosong), `SegmentViewModelsTest` (statistik mengikuti pilihan, −/+ dibatasi, mulai tidak melewati selesai, Seluruh ride).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL, exit 0.
- Uji perangkat (realme RMX3830, build release lokal dipasang di atas yang lama; data pemilik utuh; subagent Sonnet + cek ulang):
  - "Gowes Pagi" (0,50 km): peta jalan dengan bagian biru, titik hijau dan putih; pintasan "Seluruh ride" disorot; grid: 0,50 km · 10 m · 2,4% · 1:09 · 26,0 km/j · 120–132 m.
  - Selesai − ×3 lalu Mulai + ×2 menggeser 50 m per ketukan (0,10–0,35 km, 0,25 km, 0:35); peta, rentang grafik, dan slider ikut bergerak.
  - Bagian 0,10 km: peringatan "Panjang segmen harus 200 m sampai 50 km." dan Simpan nonaktif.
  - Tema terang: semua terbaca, tanpa teks terpotong atau tumpang tindih. Tema dikembalikan ke Gelap; tidak ada segmen tersimpan; tanpa crash.
- Temuan uji diperbaiki: kotak keenam grid kosong → diisi Elevasi (min–maks).

## 7. Keamanan
Tidak ada input luar, izin, atau jaringan baru (peta memakai sumber yang sudah ada). 13 poin §D: N/A. Lint Security 0; secret scan bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tambahan di luar rencana Fase 11 atas permintaan pemilik (D-133). Desain 13-UI-SCREENS untuk editor segmen diperbarui.

## 9. Risiko & bug yang diketahui
- Pada bagian sangat pendek, "Kenaikan 0 m" bisa tampil bersama "Rata-rata 1,5%": kenaikan memakai ambang histeresis seperti segmen tersimpan, sedangkan rata-rata memakai selisih bersih. Ini disengaja agar sama dengan angka segmen setelah disimpan.
- Pintasan tanjakan hanya muncul bila ride punya tanjakan yang lolos ambang deteksi rute (D-52).

## 10. Cara menguji
Riwayat → ride → Lainnya → Buat segmen dari ride ini → coba pintasan, −/+, dan lihat angka di "2 · Periksa".
