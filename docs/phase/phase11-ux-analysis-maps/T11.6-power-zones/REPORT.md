---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.5
Related: T11.8
---

# Feature Report — T11.6: Perkiraan zona power Z1–Z7

**Tanggal:** 2026-11-19
**Branch:** `feature/T11.6-power-zones`
**Status:** Selesai (rencana & opsi dipilih pemilik; uji HP lulus)

## 1. Ringkasan
Halaman detail ride kini menampilkan waktu di zona power Z1–Z7 (Pemulihan aktif … Neuromuskular) dengan rentang watt, persen, dan durasi per zona, memakai komponen `ZoneBars` dari T11.5. Ride **dengan power meter**: blok "Zona power" di bawah angka bagian Power. Ride **tanpa power meter**: kartu terpisah "Perkiraan zona power" dari estimated power (tanpa grafik power), dengan ⓘ yang menjelaskan bahwa ini gambaran kasar dan tidak pernah disimpan sebagai power di FIT. Hanya detik bergerak yang dihitung. Di bawah zona tampil sumber FTP ("Berdasarkan berat 70 kg dan perkiraan FTP 175 W") dan tautan **Ubah di Profil**. FTP: profil → 95 % usaha 20 mnt terbaik power meter 6 minggu terakhir → berat × W/kg level (D-121).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `ZoneUseCases.kt` (baru) | `FtpConfig`, `FtpSource`, `FtpEstimate`, `EstimateFtpUseCase`, `PowerZones`, `PowerZoneBounds` (atas `floor(FTP×%)` inklusif, Z7 terbuka), `ZoneCounter` (HR + power dalam satu kali baca track per `TRACK_CHUNK_SIZE`; power hanya saat `speedMps > 0`) |
| Domain (`:core`) | `LoadActivityAnalysisUseCase`, `ZoneTimeSlice` | Menghasilkan `powerZones`; `ZoneTimeSlice.minBpm/maxBpm` → `low/high` (dipakai bpm & W) |
| Domain (`:core`) | `BestEffortRepository.bestSince` | Usaha terbaik sejak waktu tertentu (hanya kunci "lebih tinggi lebih baik") |
| Data (`:data`) | `BestEffortDao.maxSince`, `BestEffortRepositoryImpl` | MAX join `activities.started_at`; tanpa perubahan skema |
| Presentation (`:feature-history`) | `ActivityDetailScreen`, `ActivityDetailViewModel` | `PowerZonesBlock`, `EstimatedPowerZonesCard`, `ftpCaption`, `ZoneKind`; `DetailPowerZones`; string en/id (nama zona, rentang, sumber FTP, info) |
| App (`:app`) | `UseCaseModule` | DI `EstimateFtpUseCase` |
| Dokumen | `05-DATA-MODEL` §3.9, `DECISIONS` D-121 | Rumus batas & perkiraan FTP |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Tidak ada resource berat baru (pembacaan track per potongan, sekali per layar, di dispatcher default) | — | — | LeakCanary/StrictMode bersih saat uji HP |

## 5. Checklist kode
- [x] Logika zona & FTP di `:core`, tampilan hanya merangkai.
- [x] Konstanta di `FtpConfig`/`PowerConfig`, tanpa `!!`.
- [x] Estimated power tidak pernah ditulis ke FIT `power` (hanya dibaca dari `est_power` untuk tampilan).
- [x] Track dibaca sekali untuk HR + power (sebelumnya HR saja sudah satu kali baca tambahan).
- [x] String en/id, warna dari token tema.

## 6. Hasil testing
- Unit test baru (`UseCasesTest`): urutan sumber FTP (profil, 20 mnt terbaik × 0,95, ride > 6 minggu diabaikan, berat × W/kg level), batas watt zona, zona estimasi (10 dtk Z1, 5 dtk Z6, detik berhenti tidak dihitung), ride tanpa power → tanpa zona; `HistoryViewModelsTest` disesuaikan.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ exit 0.
- Uji perangkat (realme RMX3830, build debug, subagent), semua lulus:
  - Aplikasi dingin → peta tergambar pada tangkapan pertama di kedua ride.
  - "Gowes Pagi" (power meter simulasi): blok Zona power Z1 0 % · Z2 10 % · Z3 22 % · Z4 25 % · Z5 10 % · Z6 27 % · Z7 4 %, rentang 97–131 W … 263+ W, total 67 dtk ≈ waktu bergerak 1:09; tidak ada kartu "Perkiraan zona power".
  - "Gowes Siang" (tanpa power meter): tidak ada bagian Power; kartu "Perkiraan zona power" + teks ⓘ benar; Z7 45 % — dicek dari DB: ride simulasi menanjak ±2,4 % sambil berayun 19–32 km/j, estimasi 400–450 W di puncak sesuai fisika (bukan bug).
  - "Ubah di Profil" membuka Profil, Back kembali ke detail.
  - Logcat: tanpa FATAL, StrictMode, maupun leak.
- Jumlah persen 98–99 % karena pembulatan per zona.

## 7. Keamanan
- Checklist §D: tidak ada input luar, izin, komponen ter-export, jaringan, atau penyimpanan baru; query baru memakai parameter Room. 13 poin: N/A atau tidak berubah.
- Android Lint Security: 0 temuan. Secret scan: hook pre-commit bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Usaha terbaik 20 mnt dari estimated power tidak dipakai untuk FTP (belum disimpan); menyusul bersama rekor durasi T11.8 (D-121).

## 9. Risiko & bug yang diketahui
- FTP dari berat × W/kg hanya perkiraan kasar; ditandai jelas dengan sumber dan tautan Profil.
- Persen per zona dibulatkan sendiri-sendiri (total bisa 98–101 %).

## 10. Cara menguji (untuk pemilik proyek)
1. Riwayat → ride dengan power meter → scroll ke Power: blok "Zona power" Z1–Z7.
2. Ride tanpa power meter: kartu "Perkiraan zona power", ⓘ menjelaskan perkiraan.
3. Isi FTP di Profil → buka lagi: keterangan berubah menjadi FTP dari profil dan rentang watt ikut berubah.
