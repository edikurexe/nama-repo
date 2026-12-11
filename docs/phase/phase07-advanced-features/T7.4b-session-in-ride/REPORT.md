---
Phase: phase07-advanced-features
Status: done
Depends on: -
Related: -
---

# Feature Report — T7.4b: Sesi rencana di ride

**Tanggal:** 2026-11-17
**Branch:** `feature/T7.4b-session-in-ride`
**Status:** Diuji di perangkat, di-merge ke `main`

## 1. Ringkasan
- **Beranda:** kartu "RENCANA · BASE ZONA 2 · MINGGU 1/4 — Hari ini: Zona 2 · Daya tahan · 45 mnt" + cara merasakannya + tombol **MULAI SESI**; hari istirahat: "Hari ini istirahat".
- **Persiapan ride:** "Sesi hari ini: …" dengan sakelar (aktif default) — dimatikan bila ingin ride bebas.
- **Layar ride:** bilah target di atas halaman data: "Z2 · 128 bpm · di zona · Target 114–133 bpm · 12:30 / 45:00"; sumber HR (HR max profil atau 220 − umur) → power (FTP) → rasa tanpa sensor. Warna: hijau di zona, oranye terlalu berat.
- **Alert:** sesi Zona 1–2 yang terlalu berat ≥ 20 dtk → getar ganda + suara "Terlalu berat untuk zona 2. Pelankan sedikit." (paling sering sekali per menit); semua sesi: "Sesi selesai. Mantap!" sekali saat waktu bergerak mencapai durasi. Sesi Z3–Z5 tidak memberi alert "di bawah zona" agar istirahat antar-interval tidak memicu alarm.
- Sesi disimpan bersama ride (`training.ride_target`) sehingga ride yang dipulihkan tetap diukur.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `engine/training/TargetCoach.kt` | Batas zona, status, waktu di zona, alert |
| | `RideSessionUseCase`, `TrainingPlanRepository.get/setRideTarget`, `RideController.start(withSession)`, `LiveRide.target` | |
| Data | `TrainingPlanRepositoryImpl` (`training.ride_target`) | |
| Platform | `voice/RideVoiceCoach` (suara + coach dipindah dari service), `RecordingService`, `ServiceIntents.EXTRA_WITH_SESSION`, `AnnouncementSpeech.coach` | |
| Presentation (`:feature-ride`) | `HomeScreen`/`HomeViewModel` (kartu), `PreRideScreen`/`PreRideViewModel` (sakelar), `ui/component/SessionTarget.kt`, `model/PlanLabels.kt` | |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
TextToSpeech kini juga dinyalakan saat ride dengan sesi (tabel 09 §1 diperbarui); dilepas di `stopPipeline`.

## 5. Checklist kode
- [x] Logika & batas zona di `:core` dengan test; service tidak bertambah besar (helper `RideVoiceCoach`).
- [x] String en/id; konstanta di `TargetConfig`.

## 6. Hasil testing
- Unit test baru: `TargetCoachTest` (5: batas zona HR/power, urutan sumber, waktu di zona, alert terlalu berat 20 dtk lalu tiap menit, sesi berat tanpa alert + sesi selesai sekali), `PlanUseCasesTest` (+1: sesi disimpan untuk pemulihan / dihapus tanpa sesi), `RideViewModelsTest` (+1: sesi aktif default, bisa dimatikan; tanpa rencana `withSession = false`).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL.
- Uji perangkat (realme RMX3830, GPS simulasi): kartu Beranda tampil (Base Zona 2 · minggu 1/4 · Zona 2 · 45 mnt · MULAI SESI); persiapan ride menampilkan "Sesi hari ini: Zona 2 · Daya tahan · 45 mnt" (aktif); ride: bilah "Z2 · Ringan: masih bisa ngobrol · Dengan rasa (tanpa sensor) · 0:07 / 45:00". Crash buffer kosong.
- Jalur detak jantung (uji oleh subagent Sonnet, strap HR simulasi, HR max profil 190): bilah "Z2 · 161 bpm · terlalu berat · Target 114–133 bpm · 0:06 / 45:00"; alert terlalu berat berbunyi ±23 dtk setelah mulai (`requestAudioFocus` USAGE_ASSISTANCE_NAVIGATION_GUIDANCE 20:26:59.490, TTS diputar sampai 20:27:03.553, fokus dilepas 20:27:03.559). Saat strap simulasi putus 12 dtk, bilah kembali ke "Dengan rasa (tanpa sensor)" lalu HR lagi — sesuai desain. Bersih-bersih: ride uji dibuang, sensor dilupakan, simulasi GPS & sensor dimatikan, rencana Base Zona 2 dihentikan. Crash buffer kosong.
- Catatan UI: pada layar pendek sakelar sesi berada di bawah tombol MULAI yang menempel sampai digulir (tata letak tombol tetap D-86).

## 7. Keamanan
Tidak ada jaringan/izin/komponen ter-export baru; extra intent hanya boolean dari app sendiri (service tidak ter-export).

## 8. Penyimpangan
Tidak ada.

## 9. Risiko & bug yang diketahui
- Ride belum otomatis menandai sesi hari itu "selesai" di rencana.
- Power memakai rata-rata 10 dtk (lebih stabil); tanpa power meter, power estimasi tidak dipakai sebagai target.
