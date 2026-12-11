---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: -
Related: T11.5a, T11.6
---

# Feature Report — T11.5: Analisa detak jantung

**Tanggal:** 2026-11-19
**Branch:** `feature/T11.5-heart-rate`
**Status:** Diterima (rencana disetujui; pemilik memilih kartu sensor yang bisa ditutup permanen dan mengizinkan data uji di HP)

## 1. Ringkasan
Bagian **Detak jantung** di halaman detail kini berisi:
- grafik HR terhadap jarak dengan **garis rata-rata putus-putus**;
- angka HR rata-rata dan HR maks;
- blok **Waktu di zona** Z1–Z5, satu baris per zona: nama, rentang bpm, batang berwarna zona, persen, dan durasi;
- keterangan "Berdasarkan HR max X bpm", ditambah "(perkiraan dari umur)" bila HR max dari 220 − umur, dan tautan **Ubah di Profil**.

Bila HR max dan tahun lahir sama-sama kosong, blok zona diganti ajakan "Isi HR max atau tahun lahir di Profil…" dengan tautan **Buka Profil**.

Ride **tanpa HR** menampilkan kartu gelap **"Pasang sensor detak jantung"** (ikon hati merah) dengan tautan **Buka Sensor** dan ✕ "Jangan tampilkan lagi". Penutupannya permanen dan memakai mekanisme tips yang ada, jadi bisa dimunculkan lagi lewat "Tampilkan lagi semua tips" di Bantuan.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `ActivityAnalysisUseCases.kt` | `HeartRateZones`, `ZoneTimeSlice`, `HrMaxSource`, `HeartRateZoneBounds`. `LoadActivityAnalysisUseCase` menghitung zona dari **track lengkap 1 Hz** (`ZoneTime.heartRate`, sudah ada) hanya bila ride punya HR. HR max dari `LoadInputs` (profil, atau 220 − umur) |
| Domain (`:core`) | `GuideTip.HEART_RATE_ZONES` | Penyimpanan "jangan tampilkan lagi"; detail hanya memeriksa `dismissed`, tidak bergantung level |
| UI bersama (`:ui-common`) | `ZoneBars` (baru) | Baris zona dengan batang, kolom angka lebar tetap; satu kalimat per zona untuk pembaca layar; dipakai lagi di T11.6 |
| UI bersama (`:ui-common`) | `AnalysisCard` | Slot `footer` di bawah angka |
| UI bersama (`:ui-common`) | `TipCard` | Parameter ikon dan warna ikon |
| UI bersama (`:ui-common`) | `RideCompDimens` | `zoneBarHeight`, `zonePercentWidth`, `zoneDurationWidth` |
| Presentation (`:feature-history`) | `ActivityDetailViewModel` | `heartRateZones`, `isHrMaxMissing`, `isHeartRateTipShown`, event `DismissHeartRateTip` |
| Presentation (`:feature-history`) | `ActivityDetailScreen` | `HeartRateZonesFooter`; kartu sensor; `averageY` untuk HR; navigasi `onOpenSensors`/`onOpenProfile` |
| App | `RideCompNavHost` | Tujuan detail dipisah ke `ActivityDetail()` (detekt LongMethod); tautan ke Sensor & Profil |
| Resource | `strings.xml` en/id | Nama zona (sama dengan rencana latihan D-94), rentang, keterangan, kartu sensor, teks tip di Bantuan |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource berat baru. Track dibaca sekali per pembukaan halaman (bertahap, `ReadRideTrackUseCase`), hanya untuk ride ber-HR.

## 5. Checklist kode
- [x] Logika zona di `:core`; tampilan di Composable; tanpa magic number (batas zona dari `HeartRateConfig`).
- [x] `when` exhaustive (termasuk `GuideTip.textRes`); teks en/id; preview `ZoneBars`.

## 6. Hasil testing
- **Unit test baru (`:core`):**
  - zona dihitung dari setiap sampel terhadap HR max profil (60/0/30/0/10 dtk), dengan rentang 0–119/120–139/140–159/160–179/180+;
  - tanpa HR max: dari umur (190), tanpa keduanya: null;
  - ride tanpa HR: tanpa zona.
- **Unit test baru (ViewModel):**
  - kartu sensor tampil dan hilang permanen setelah ditutup;
  - ride ber-HR menampilkan zona, atau `isHrMaxMissing` bila HR max tidak diketahui.
- **Gradle:** `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` ✅ exit 0.
- **Uji perangkat** (RMX3830, build debug, subagent):
  - **Aplikasi dingin:** peta tampil.
  - **"Gowes Pagi" tanpa HR max:** garis rata-rata ±145 bpm terlihat, lalu ajakan isi Profil; "Buka Profil" membuka Profil.
  - **Dengan HR max 190** (diisi atas izin pemilik, lalu dikosongkan lagi):
    - Z1 di bawah 114 bpm 0 % 0:00;
    - Z2 114–132 bpm 10 % 0:07;
    - Z3 133–151 bpm 57 % 0:38;
    - Z4 152–170 bpm 33 % 0:22;
    - Z5 171+ bpm 0 % 0:00.

    Total 100 %, batang proporsional, keterangan "Berdasarkan HR max 190 bpm", tautan "Ubah di Profil".
  - **Ride simulasi tanpa HR** ("Gowes Siang", direkam atas izin pemilik dan disimpan): tanpa bagian Detak jantung; kartu "Pasang sensor detak jantung" tampil; "Buka Sensor" membuka layar Sensor.
  - Switch pengembang dikembalikan ke semula.
  - Crash 0; StrictMode 0 saat membuka detail.
- **Temuan kosmetik:** batang Z1/Z5 sedikit lebih panjang karena "0%" lebih sempit. Diperbaiki dengan kolom angka berlebar tetap; build lulus. Tampilannya belum dicek ulang di HP karena HR max sudah dikosongkan lagi.

## 7. Keamanan
Tidak ada input luar, izin, jaringan, atau komponen baru. Navigasi hanya ke layar internal. Lint Security 0.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Grafik HR terhadap **jarak** (rencana: jarak atau waktu), konsisten dengan bagian lain.
- Kartu ajakan bisa ditutup permanen (pilihan pemilik; rencana tidak menyebut penutupan).

## 9. Risiko & bug yang diketahui
- Halaman detail ride ber-HR kini membaca track lengkap sekali lagi; waktu buka dengan build rilis diukur di akhir fase (§8).
- **[Diperbaiki di T11.5a]** Layar Profil menampilkan tautan "Perkiraan dari umur (220 – umur)" meski tahun lahir kosong.

## 10. Cara menguji (untuk pemilik proyek)
1. Isi HR max di Profil → buka ride ber-HR → bagian Detak jantung → Waktu di zona.
2. Buka ride tanpa HR → kartu "Pasang sensor detak jantung" → ✕ menyembunyikannya permanen.
