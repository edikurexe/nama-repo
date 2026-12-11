---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.1
Related: T11.2a, T11.3, T11.5, T11.6, T11.7, TM.1
---

# Feature Report — T11.2: Tata letak halaman detail per bagian

**Tanggal:** 2026-11-19
**Branch:** `feature/T11.2-detail-sections`
**Status:** Diterima (rencana disetujui; pemilik memilih LazyColumn dan ⓘ yang membuka teks di tempat)

## 1. Ringkasan
Grafik bertab di halaman detail ride diganti dengan bagian vertikal. Urutannya: peta → ringkasan → kartu bagikan → **Kecepatan → Elevasi → Detak jantung → Power → Cadence** → lap → ekspor & Strava → lainnya. Setiap bagian punya judul, tombol ⓘ yang membuka penjelasan singkat di tempat, grafik `RideChart` (T11.1), dan daftar angka (label kiri, nilai kanan). Bagian tanpa data disembunyikan. Angka baru yang tampil: tanjakan dan turunan di Elevasi, serta NP di Power.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `ActivityAnalysisUseCases.kt` (baru) | `LoadActivityAnalysisUseCase`: titik grafik (≤ 300) dan bagian dalam urutan halaman (`AnalysisSectionKind`), angka SI (`AnalysisStatKind` AVG/MAX/MIN/ASCENT/DESCENT/NORMALIZED) dari total ride bila ada, selain itu dari grafik. Kerangka yang diperluas di T11.3–T11.7 |
| UI bersama (`:ui-common`) | `AnalysisCard.kt` (baru) | Kartu bagian: judul + ⓘ (teks membuka di tempat), slot grafik, baris label/nilai dengan pemisah. Preview `@ThemePreviews` |
| UI bersama (`:ui-common`) | `RouteMap` | Kamera menyesuaikan rute **setelah** view punya ukuran (`afterLayout`); di daftar lazy style bisa selesai dimuat sebelum layout pertama |
| Presentation (`:feature-history`) | `ActivityDetailScreen` | `LazyColumn`. Peta dan ringkasan digabung dalam satu item (lihat §9). Item kosong tidak dibuat. `Section()` per bagian |
| Presentation (`:feature-history`) | `ActivityDetailViewModel` | `charts` → `sections` (`DetailSection`, `SectionStat` dalam satuan tampilan); `ChartKind`/`ChartStatKind` dihapus dan diganti enum `:core` |
| Resource | `strings.xml` en/id | Judul bagian, 5 penjelasan ⓘ, label Tanjakan/Turunan/NP; label Rata-rata/Maksimum/Minimum ditulis penuh; string tab lama dihapus |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| MapView (peta online di detail, sudah ada sejak TM.1) | Item kepala tampil | Item di-scroll jauh / layar ditutup (`DisposableEffect` `RouteMap`) | PSS turun kembali setelah keluar dari detail; LeakCanary 0 temuan |
| Listener layout sekali pakai (`afterLayout`) | Bila view belum berukuran | Dilepas sendiri pada layout pertama | Review kode |

## 5. Checklist kode
- [x] Logika angka di `:core` (UseCase), ViewModel hanya konversi satuan, Composable hanya merangkai.
- [x] Tanpa magic number/string: kunci item, batas titik, dan lap sebagai konstanta. Teks ada di `strings.xml` en/id.
- [x] `when` exhaustive tanpa `else`; tanpa `!!`.
- [x] Komponen reusable (`AnalysisCard`) di `:ui-common` dengan preview.
- [x] Aksesibilitas: judul bagian `heading()`, ⓘ berlabel "Penjelasan …", grafik dengan ringkasan angka.

## 6. Hasil testing
- **Unit test baru (`:core`):**
  - "analysis shows only sections with data, in page order, numbers from the totals" (HR tanpa data disembunyikan; tanjakan/turunan/min/maks; NP; cadence tanpa nol);
  - "analysis without totals takes speed from the moving chart values".
- **Test ViewModel diperbarui:** urutan HR → Power → Cadence; angka dari total ride.
- **Verifikasi build:** `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` ✅ exit 0.
- **Uji perangkat** (realme RMX3830, build debug, ride "Gowes Pagi", dijalankan subagent):
  - Lulus: urutan dan judul bagian, ⓘ buka/tutup (Kecepatan, Elevasi), angka sumbu, baris nilai rapi, latar elevasi di Kecepatan, sentuh-geser, tanpa tab, tanpa celah kosong.
  - Angka yang tampil: Kecepatan 25,8/32,4 km/h; Elevasi 8/0/120/132 m; HR 145/164 bpm; Power 186/NP 181/268 W; Cadence 85/91 rpm.
  - Ditemukan bug: peta tidak tampil saat detail dibuka. Rute datang setelah ringkasan, sehingga item peta tersisip di atas item pertama dan daftar tetap memegang posisi ringkasan.
  - Diperbaiki dengan menggabung peta dan ringkasan dalam satu item, dan kamera disesuaikan setelah layout.
  - Dicek ulang: peta langsung tampil dan pas dengan rute (`fix_open.png`).
- **Indikasi performa (build debug; build rilis di akhir Fase 11):**
  - 469 frame saat membuka detail dan scroll turun-naik 8 kali: janky 5,5 %, p50 13 ms, p90 19 ms, p95 28 ms, p99 73 ms (T11.1 bertab: p90 25 ms, p99 350 ms).
  - PSS: daftar Riwayat 163 MB → detail 168 MB → setelah scroll 199 MB → kembali ke daftar 171 MB.
- **Crash dan kebocoran:** tidak ada crash, tidak ada temuan LeakCanary.
- **StrictMode:** ada pelanggaran di thread utama ±120–320 ms. Muncul tepat sebelum log `Mbgl-ConnectivityReceiver`, saat MapView peta online dibuat. Lihat §9.

## 7. Keamanan
- **Checklist §D:** tidak ada input luar, izin, komponen ter-export, jaringan, penyimpanan, secret, atau log lokasi yang baru. Peta online sudah ada (D-90).
- **Lint Security:** 0 temuan.
- **Secret scan:** hook pre-commit bersih.
- **Dependency baru:** tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Bagian Hasil (T11.7), Zona power (T11.6), dan kartu ajakan HR (T11.5) belum ada, sesuai urutan fase.
- Daftar angka berisi angka yang sudah ada (rata-rata/maks, plus tanjakan/turunan/NP). Analisa rinci menyusul di T11.3–T11.5.

## 9. Risiko & bug yang diketahui
- **[Diperbaiki di T11.2a]** **StrictMode saat MapView dibuat:** jejak stack belum terekam, sehingga jenis pelanggarannya belum diketahui. Dugaan: baca disk di inisialisasi MapLibre. Peta ini sudah ada sejak TM.1, tetapi dengan LazyColumn peta dibuat ulang setiap kali di-scroll kembali ke atas. Diusulkan diperiksa sebagai task perbaikan terpisah, karena aturan 09 memperlakukan temuan StrictMode sebagai bug.
- **Memori:** PSS naik ±31 MB selama scroll di build debug. Batas resmi < 20 MB akan diukur dengan build rilis di akhir fase.

## 10. Cara menguji (untuk pemilik proyek)
1. Riwayat → buka ride yang punya sensor: peta langsung tampil, lalu ringkasan.
2. Scroll: bagian Kecepatan, Elevasi, Detak jantung, Power, Cadence. Masing-masing ada grafik dan daftar angka.
3. Ketuk ⓘ: penjelasan muncul di bawah judul; ketuk lagi untuk menutup.
4. Ride tanpa sensor: hanya Kecepatan dan Elevasi yang tampil.
