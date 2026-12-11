---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.1, T11.2, T11.2a, T11.2b
Related: -
---

# Feature Report — T11.3: Analisa kecepatan

**Tanggal:** 2026-11-19
**Branch:** `feature/T11.3-speed-analysis`
**Status:** Diterima (rencana disetujui; pemilik memilih kec. maks yang sudah tersaring)

## 1. Ringkasan
Bagian **Kecepatan** di halaman detail kini memuat grafik kecepatan terhadap jarak (elevasi abu-abu di belakangnya, dari T11.1–T11.2) dan daftar angka:
- **Rata-rata (bergerak)**
- **Maksimum**
- **Waktu bergerak**
- **Waktu total**

Satuan mengikuti Setelan (km/j atau mph). Waktu tampil sebagai durasi. Penjelasan ⓘ diperbarui.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `ActivityAnalysisUseCases.kt` | `AnalysisStatKind.MOVING_TIME/ELAPSED_TIME` (detik) dan `isDuration`. `speedStats` menambah waktu dari total ride; kec. maks = nilai tersaring saat merekam (D-118) |
| Presentation (`:feature-history`) | `ActivityDetailViewModel.toSections` | Waktu tidak dikalikan faktor satuan |
| Presentation (`:feature-history`) | `ActivityDetailScreen.Section` | Durasi lewat `UnitFormatter.duration`; label rata-rata kecepatan "Rata-rata (bergerak)" |
| Resource | `strings.xml` en/id | `detail_stat_avg_moving`, `detail_info_speed` diperbarui; label waktu memakai `detail_moving_time`/`detail_elapsed_time` yang sudah ada |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource baru.

## 5. Checklist kode
- [x] Logika di `:core`, konversi satuan di ViewModel, tampilan di Composable.
- [x] `when` exhaustive; tanpa magic number; teks en/id.

## 6. Hasil testing
- **Unit test baru:** "speed analysis lists average, filtered max, moving and total time".
- **Test ViewModel:** waktu tetap dalam detik, tidak dikonversi seperti kecepatan.
- **Gradle:** `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` ✅ exit 0.
- **Uji perangkat** (RMX3830, build debug, "Gowes Pagi", subagent):
  - Kartu Kecepatan menampilkan Rata-rata (bergerak) 25,8 km/h, Maksimum 32,4 km/h (oranye), Waktu bergerak 1:09, Waktu total 1:29. Semuanya sama dengan ringkasan di atas.
  - ⓘ buka/tutup dengan teks baru.
  - Bagian lain tidak berubah.
  - Tidak ada crash.
- **Temuan saat uji:** peta tidak tampil saat detail dibuka dari aplikasi yang baru dijalankan. Ini regresi dari T11.2a, bukan dari T11.3, dan diperbaiki di task terpisah T11.2b.

## 7. Keamanan
Tidak ada input, izin, jaringan, atau komponen baru. Lint Security 0.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Spesifikasi: kec. maks "puncak tersaring (median 3 sampel)".
- Dipakai: kec. maks yang sudah disaring saat merekam (`RideMetricsAccumulator`, perataan EMA, tanpa lonjakan GPS). Nilainya sama dengan layar ride dan ringkasan.
- Disetujui pemilik (D-118).

## 9. Risiko & bug yang diketahui
Ride lama tanpa total (impor) memakai rata-rata dan maks dari titik grafik yang sudah dirata-rata, sehingga nilainya sedikit lebih rendah dari puncak sebenarnya.

## 10. Cara menguji (untuk pemilik proyek)
Riwayat → buka ride → bagian Kecepatan: empat angka sama dengan ringkasan di atas. Ketuk ⓘ untuk penjelasan.
