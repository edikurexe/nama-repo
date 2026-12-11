---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: -
Related: T11.8
---

# Feature Report — T11.7: Bagian "Hasil" di halaman detail

**Tanggal:** 2026-11-19
**Branch:** `feature/T11.7-results`
**Status:** Selesai (opsi dipilih pemilik; uji HP lulus)

## 1. Ringkasan
Kartu **Hasil** langsung di bawah ringkasan ride: jumlah **Usaha terbaik** dan **Segmen**, lalu daftar baris. Usaha terbaik (waktu jarak, power, ride terjauh, tanjakan) hanya tampil bila masuk 3 terbaik **saat ride itu**: label oranye "PR" dengan piala oranye, atau "Terbaik ke-2/ke-3" abu-abu. Semua segmen yang dilewati tampil dengan ikon pin, jarak · kecepatan · power (bila ada), waktu, dan peringkat; ketuk untuk membuka halaman segmen. Lebih dari 3 baris → "Lihat semua hasil (N)" / "Tampilkan lebih sedikit". Ride tanpa hasil tidak menampilkan kartu. Data diperbarui otomatis bila segmen ditambah/dihapus (Room Flow).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `RideResultsUseCases.kt` (baru) | `ResultsConfig.TOP_RANKS`, `RideResults`, `Int.isTopRank`, `ObserveRideResultsUseCase` (gabungan dua Flow, filter 3 besar) |
| Domain (`:core`) | `BestEffortRepository.observeRanked`, `SegmentRepository.observeRanked` | `RankedEffort`, `RankedSegmentEffort` |
| Data (`:data`) | `BestEffortDao.observeRanked`, `SegmentDao.observeRanked`, repository impl | Peringkat = 1 + ride sebelumnya yang sama baik/lebih baik (subquery terkorelasi); tanpa perubahan skema |
| Presentation (`:feature-training`) | `RideResultsViewModel`, `RideResultsUi.kt` (`RideResultsCard`, preview), string en/id; `WATT` jadi `internal` | Kartu memakai `AnalysisCard` + `LinkText` |
| Presentation (`:feature-history`) | `ActivityDetailScreen` | Slot `resultsContent` di item header (di bawah ringkasan) |
| App (`:app`) | `RideCompNavHost`, `UseCaseModule`, `TrainingFeatureModule` | Menyisipkan kartu, membuka detail segmen |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Tidak ada resource berat (dua query Room Flow per layar detail, dikoleksi di `viewModelScope`) | — | — | LeakCanary/StrictMode bersih saat uji HP |

## 5. Checklist kode
- [x] Logika peringkat & filter di `:core`/SQL, layar hanya menampilkan.
- [x] Tanpa magic number (`TOP_RANKS`, `VISIBLE_LINES`), tanpa `!!`, string en/id.
- [x] Baris yang bisa diketuk ≥ 48 dp; baris lain rapat seperti baris angka.
- [x] Preview `@ThemePreviews`.

## 6. Hasil testing
- Unit test: `RideResultsUseCasesTest` (peringkat hanya dibanding ride sebelumnya, peringkat 4 tidak tampil, seri bukan rekor, semua segmen tampil dengan urutan 3 besar dulu), `RecordsViewModelsTest` (urutan & jumlah). Test Room `RankedEffortsTest` (androidTest; dikompilasi, **tidak dijalankan** karena uji instrumentasi memasang/mencopot app di HP pemilik); query yang sama dijalankan dengan `sqlite3` pada salinan DB HP: peringkat cocok dengan `is_pr` tersimpan.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ exit 0 (setelah perbaikan temuan uji).
- Uji perangkat (realme RMX3830, build debug, subagent + cek ulang): "Gowes Pagi" Usaha terbaik 4 (PR: power 5 dtk 264 W, power 1 mnt 197 W, ride terjauh 0,50 km, tanjakan 8 m), Lihat semua/sembunyikan berfungsi; "Gowes Siang" 2 baris "Terbaik ke-2". Segmen uji "Uji T11.7" (0,25 km, dibuat & dihapus atas izin pemilik) tampil di kedua ride dengan jarak · kecepatan · power, ketuk membuka halaman segmen, setelah dihapus Segmen kembali 0. Logcat tanpa FATAL/StrictMode/leak.
- Temuan uji yang diperbaiki: baris terlalu tinggi (jarak antar-anak kartu ikut terpakai), segmen PR tersembunyi di balik "Lihat semua" (kini segmen lebih dulu bila peringkat sama), teks ⓘ belum menyebut power & tanjakan. Jarak baris dicek ulang dengan tangkapan layar.

## 7. Keamanan
- Checklist §D: tidak ada input luar, izin, komponen ter-export, jaringan, atau penyimpanan baru; query Room berparameter. 13 poin: N/A atau tidak berubah.
- Android Lint Security: 0 temuan. Secret scan: hook pre-commit bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Tidak ada. Rekor durasi kecepatan (30 dtk–20 mnt) menyusul di T11.8 dan otomatis ikut tampil di kartu ini.

## 9. Risiko & bug yang diketahui
- Segmen yang dilewati dua kali dalam satu ride lebih dulu menghitung kedua lintasan di ride sebelumnya (peringkat per lintasan, bukan per ride).
- Urutan "segmen lebih dulu" setelah perbaikan diuji lewat unit test; uji HP ulang dengan segmen tidak dilakukan agar data pemilik tidak diubah lagi.

## 10. Cara menguji (untuk pemilik proyek)
1. Riwayat → buka ride: kartu "Hasil" di bawah ringkasan.
2. Ride pertama: semua usaha "PR"; ride berikutnya yang lebih lambat: "Terbaik ke-2".
3. Buat segmen dari ride (menu Lainnya) → buka lagi ride: baris segmen dengan pin, ketuk membuka segmen.
