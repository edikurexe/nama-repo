---
Phase: phase20-ride-screen-redesign
Status: done
Depends on: T18.1 (gaya kartu/Badge Fase 18)
Related: D-180, T20.2
---

# Feature Report — T20.1: Redesign layar ride

**Tanggal:** 2026-12-11
**Branch:** `feature/T20.1-redesign-layar-ride`
**Status:** Selesai; regression check penuh di `main` lulus 2026-12-11 (§11)

## 1. Ringkasan
Layar rekaman ride dirombak visualnya, tanpa mengubah logika. Data field tampil sebagai kartu bulat `surface` dengan jarak antar kartu (bukan garis pemisah menyatu), dengan kartu hero kecepatan lebih besar. Indikator REC/JEDA di bar atas jadi pil solid, tombol LAP jadi tombol tonal (isi `surfaceRaised`) menggantikan outline putih tebal. Palet tidak berubah; tidak ada bayangan, blur, gradien, atau animasi.

## 2. Perubahan per lapisan
| Lapisan | File | Keterangan |
|---|---|---|
| UI bersama | `DataGrid.kt` | Sel = kartu `RoundedCornerShape(cornerRadiusCard)` + `colors.surface`, jarak `cardGap`, padding tepi `spacingSm`. Menggantikan latar pemisah. Dipakai juga oleh pratinjau editor halaman data. |
| UI bersama | `DataField.kt` | Tanpa latar sendiri (kartu digambar grid); label mengalah (ellipsis) saat tag berbagi baris (misal "BERHENTI"). |
| UI bersama | `RideChrome.kt` | REC/JEDA = pil solid (`danger`/`onDanger`, `warn`/`onWarn`) menggantikan titik+teks; LAP = tonal. |
| App/UI | lihat T20.2 | Ikon Play. |
Tidak ada perubahan di `:core`, ViewModel, atau use case.

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource baru (GPS/BLE/wakelock/service tidak disentuh).

## 5. Checklist kode
Tanpa magic number (token `RideCompDimens`), tanpa `!!`, recomposition per field tidak berubah (`RideField` tetap membaca state sendiri), Preview tema tetap ada.

## 6. Hasil testing
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug assembleRelease`: BUILD SUCCESSFUL (R8 release ikut lulus). `check-docs-links.sh` dan `check-status-sync.py` exit 0.
- Uji perangkat (realme RMX3830, Android 15, debug, GPS simulator `SimulatedRide`): rekaman nyata dengan foreground service dan GPS aktif; halaman Utama, Peta (geser), layar Pause, auto-pause, tema gelap dan terang. Tidak ada `FATAL EXCEPTION`; `Activities: 1`.
- Perbandingan performa (build debug, skenario sama: 90 detik rekaman, `gfxinfo`): sebelum p50 69 ms / p90 81 ms / p95 89 ms, PSS 148 MB; sesudah p50 69 ms / p90 85 ms / p95 89 ms, PSS 153 MB. Setara (derau pengukuran; debug build, update 1 Hz sehingga semua frame terhitung "jank" pada kedua versi).
- Ditemukan dan diperbaiki saat uji: (a) label "WAKTU BERGERAK" bertabrakan dengan tag "berhenti" di kartu yang lebih sempit (sekarang label ellipsis); (b) teks "REC" gelap di atas merah pada tema terang (kontras buruk) karena memakai Badge DANGER; diganti pil dengan `onDanger`/`onWarn`.
- Temuan tambahan: pemulihan ride yang belum tersimpan (kartu "Ride belum tersimpan ditemukan") bekerja setelah aplikasi dimatikan paksa saat merekam.

## 7. Keamanan
Tidak ada perubahan input luar, izin, komponen ter-export, atau dependency. Lint Security lulus.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada. 02-DESIGN §3.4 menyebut grid "dipisah garis"; diubah jadi kartu datar dengan jarak (tetap tanpa bayangan/gradien). `02-DESIGN.md` tidak diubah isinya selain catatan di D-180.

## 9. Risiko & gap
- Belum diuji dengan build release saat merekam (simulator GPS hanya ada di debug dan di dalam ruangan tidak ada fix GPS asli); build release hanya dipastikan lolos `assembleRelease`.
- Halaman Tanjakan/Lap, halaman segmen, dan banner rute tidak diperiksa visual satu per satu di perangkat (memakai `DataGrid`/`DataField` yang sama); layar 320 dp ride tidak dicek ulang.
- Pager peta pada halaman Peta menelan geseran horizontal (perilaku lama, bukan regresi).

## 10. Cara menguji
1. Developer: aktifkan Simulated GPS, mulai ride, lihat halaman Utama, geser ke Peta, tekan Pause.
2. Ganti tema Terang dan ulangi.

## 11. Regression check penuh di `main` (2026-12-11, RMX3830, debug, simulator GPS)
| Poin | Hasil |
|---|---|
| Tab tengah = Play; ikon sepeda lama tetap di onboarding, panduan, Strava, Setelan ("Halaman data"), kartu share | Lulus (`ic_nav_ride` masih dipakai di 5 file itu) |
| Rekaman nyata: kartu `DataGrid`, data update, label tidak tumpang tindih | Lulus. Saat ada tag ("berhenti") label panjang dipotong ellipsis ("WAKTU BERG… berhenti"); di 320 dp "KEC. RATA-R… km/h". Terbaca, tidak tumpang tindih |
| REC dan JEDA, tema gelap dan terang | Lulus (pil `danger`/`warn` dengan `onDanger`/`onWarn`) |
| LAP | Lulus (banner "Lap 1 ...", halaman Lap menghitung Lap 2) |
| Auto-pause, lanjut otomatis, pause manual, selesai, simpan | Lulus; ride tersimpan muncul di Riwayat dan detailnya benar |
| Halaman Tanjakan dan Lap | Lulus (kartu tinggi, nilai di atas kartu; sama seperti perilaku lama) |
| Halaman Peta ride + banner rute ("Keluar jalur") di tema terang | Lulus |
| Halaman segmen (`SegmentPage`) | Tidak diuji hidup (tidak ada segmen aktif); memakai `DataField` yang sama |
| Layar ride 320 dp | Lulus (tidak ada elemen terpotong selain ellipsis di atas) |
| Pemulihan ride setelah force-close saat merekam | Lulus: kartu "Ride belum tersimpan ditemukan", Lanjutkan membuka layar jeda |
Tidak ada `FATAL EXCEPTION`. Tidak ada perubahan logika.
