---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.7
Related: -
---

# Feature Report — T11.8: Usaha terbaik otomatis (rekor durasi + tandai sprint)

**Tanggal:** 2026-11-20
**Branch:** `feature/T11.8-duration-efforts`
**Status:** Selesai (opsi dipilih pemilik; uji HP lulus)

## 1. Ringkasan
- **Rekor durasi:** kecepatan terbaik 30 dtk, 1, 3, 5, 20 mnt (bagian baru "Kecepatan terbaik per durasi" di layar Rekor) dan power 30 dtk & 3 mnt. Hanya waktu bergerak; jeda tidak dihitung. Ikut tampil otomatis di kartu Hasil (T11.7) dan kartu "Rekor baru" di ringkasan ride.
- **Hitung ulang ride lama:** sekali, di latar saat aplikasi dibuka, ride terlama dulu; tanpa migrasi database (D-125).
- **Tandai sprint:** baris usaha jarak/kecepatan di kartu Hasil bertuliskan "Simpan sebagai segmen"; ketuk membuka editor segmen pada jalur usaha itu dengan nama "Sprint 19 Nov". Ride berikutnya dicocokkan oleh mekanisme segmen yang sudah ada.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `BestEfforts.kt` | Jenis `SPEED`, 5 kunci kecepatan + `POWER_30_S`, `POWER_3_MIN`; `bestAverage` (jendela geser O(n) atas waktu bergerak) dipakai power (energi) dan kecepatan (jarak) |
| Domain (`:core`) | `AnalysisConfig` | `BEST_EFFORTS_VERSION` 1 → 4 (langkah terakhir), `VERSION` = 4 |
| Domain (`:core`) | `RideResultsUseCases.kt` | `BestEffort.segmentWindowMs`: jendela waktu bila usaha jarak/kecepatan dengan panjang 200 m–50 km |
| Domain (`:core`) | `LoadTrackOutlineUseCase` | Mengembalikan `TrackOutline(points, windowM)`; rentang jarak dari jendela waktu, track dibaca sekali |
| Presentation (`:feature-training`) | `RecordText.kt`, `RideResultsUi.kt`, `SegmentEditorViewModel` (`SegmentDraft`), `SegmentEditorRoute` (nama "Sprint d MMM" sesuai bahasa HP), string en/id | Baris usaha bisa diketuk (≥ 48 dp) |
| App (`:app`) | `RideCompNavHost` | Rute `segment_new/{id}?startMs=&endMs=` (opsional), `newSegmentGraph` |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Tidak ada resource baru (kalkulasi di `Dispatchers.Default` dalam analisa yang sudah ada; editor memakai pembacaan track yang sudah ada) | — | — | LeakCanary tanpa leak saat uji HP |

## 5. Checklist kode
- [x] Logika rekor & syarat segmen di `:core`; layar hanya menampilkan.
- [x] Tanpa magic number (`target` per kunci, `SegmentConfig`, `NO_WINDOW`, `SPRINT_DAY_PATTERN`), tanpa `!!`, `when` exhaustive untuk `BestEffortType`.
- [x] `storageKey` baru stabil (`speed_30` … `speed_1200`, `power_30`, `power_180`); kunci lama tidak berubah.
- [x] Preview `@ThemePreviews` diperbarui.

## 6. Hasil testing
- Unit test: `BestEffortCalculatorTest` (sprint 30 dtk ditemukan beserta jendelanya, 1 & 20 mnt, jeda tidak dihitung, ride terlalu pendek/diam tanpa rekor, power 30 dtk & 3 mnt), `BestEffortUseCasesTest` (ride yang dianalisa sebelum T11.8 mendapat rekor kecepatan, terlama dulu, PR benar), `RideResultsUseCasesTest` (`segmentWindowMs`), `SegmentViewModelsTest` (draft membuka rentang 600–1200 m dengan nama sprint), `RecordsViewModelsTest`, `SegmentUseCasesTest` (disesuaikan dengan urutan langkah baru).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL, exit 0.
- Uji perangkat (realme RMX3830, build debug dipasang `install -r`, data pemilik utuh; subagent Sonnet + cek tangkapan layar):
  - Rekor: "Kecepatan terbaik per durasi" → Tercepat 30 dtk 27,4 km/j, Tercepat 1 mnt 27,1 km/j (Gowes Siang); power 30 dtk 198 W baru muncul (Gowes Pagi). 3/5/20 mnt tidak muncul karena ride ±1 mnt (benar).
  - Hasil (Gowes Siang): dua baris kecepatan "PR" dengan "Simpan sebagai segmen"; ride terjauh & tanjakan tanpa aksi (benar).
  - Ketuk 30 dtk → editor "Dari 0,25 sampai 0,48 · panjang 0,23 km", nama "Sprint 19 Nov"; 1 mnt → 0,00–0,45 km. Kembali tanpa menyimpan (tidak ada segmen dibuat).
  - Logcat: tanpa FATAL, tanpa "Analysis failed/stopped", tanpa leak.

## 7. Keamanan
- Checklist §D: tidak ada izin, komponen ter-export, jaringan, atau penyimpanan baru. Argumen navigasi baru berupa angka (`LongType`) dari dalam aplikasi; jendela tidak valid diabaikan (editor kembali ke seluruh ride). Nama sprint tanpa Geocoder: lokasi tidak dikirim keluar. 13 poin: N/A atau tidak berubah.
- Android Lint Security: 0 temuan. Secret scan: hook pre-commit bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Tandai sprint **hanya dari baris rekor**, tanpa seret di grafik (pilihan pemilik). Usaha power tidak bisa dijadikan segmen (D-125).
- Nama default dari tanggal, bukan nama jalan (pilihan pemilik, privasi).

## 9. Risiko & bug yang diketahui
- Membuat segmen kini juga menghitung ulang rekor semua ride (langkah rekor paling akhir); hasil sama, sedikit kerja latar.
- Hanya 2 ride pendek di HP: lama hitung ulang untuk riwayat besar belum terukur (diukur bersama anggaran performa akhir Fase 11).
- Tidak diuji di HP: ketuk baris segmen di Hasil (tidak ada segmen di HP; kode jalur itu tidak berubah selain urutan parameter).
- Satu baris StrictMode tanpa stack di thread HTTP MapLibre saat navigasi (bukan kode T11.8; kemungkinan jenis "untagged socket" yang sama dengan catatan `GitHubReleaseSource`), dicatat untuk task `fix/` terpisah.

## 10. Cara menguji (untuk pemilik proyek)
1. Buka aplikasi setelah update, tunggu sebentar → Riwayat → Rekor: bagian "Kecepatan terbaik per durasi".
2. Buka ride dengan PR kecepatan → kartu Hasil → ketuk "Tercepat 30 dtk" → editor terbuka di jalur sprint, nama "Sprint …" → Simpan bila ingin segmen.
