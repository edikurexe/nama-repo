---
Phase: phase07-advanced-features
Status: done
Depends on: -
Related: -
---

# Feature Report — T7.1: Pengumuman suara

**Tanggal:** 2026-11-17
**Branch:** `feature/T7.1-voice-announcements`
**Status:** Diuji di perangkat, di-merge ke `main`

## 1. Ringkasan
HP menyebutkan progres ride tanpa perlu melihat layar: tiap 1/5/10 km (atau mil), tiap lap, dan pengingat minum/makan. Memakai suara bawaan HP (TextToSpeech), tanpa internet; musik dipelankan saat bicara. Setelan: Ride, layar & baterai → Pengumuman suara (default Mati) dan Umumkan lap.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `engine/voice/VoiceAnnouncements.kt` | `VoiceSettings`, `Announcement`, `AnnouncementTracker` |
| | `RideSettings.voice` | Disimpan `ride.voice_every`, `ride.voice_laps` |
| Platform (`:platform`) | `voice/VoiceAnnouncer`, `voice/AnnouncementSpeech` | TTS + fokus audio; kalimat en/id dengan plural |
| | `RecordingService` | Tracker dibuat saat ride mulai/dipulihkan; diucapkan dari `handleOutput`; dilepas di `stopPipeline` |
| Presentation (`:feature-settings`) | `RideSettingsScreen`/`RideSettingsViewModel` | Pilihan Mati/1/5/10 km, Umumkan lap, penjelasan selalu tampil |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
TextToSpeech & fokus audio ditambahkan ke tabel 09 §1: `start` saat ride dengan suara aktif, `stop()`+`shutdown()` saat pipeline berhenti; fokus dilepas setelah tiap ucapan.

## 5. Checklist kode
- [x] Logika murni & teruji di `:core`; Android hanya di `:platform`.
- [x] Tanpa magic number (pilihan di `VoiceSettings.EVERY_CHOICES`, konversi di `Units`).
- [x] String en/id, plural untuk angka + kata (lint PluralsCandidate).

## 6. Hasil testing
- Unit test baru: `AnnouncementTrackerTest` (5): sekali per km & tidak mengulang km sebelum lanjut/pemulihan, mil & interval 5, diam saat jeda, lap & pengingat (lap bisa dimatikan), mati = diam.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL.
- Uji perangkat (realme RMX3830, Android 15, Bahasa Indonesia, GPS simulasi): Pengumuman suara 1 km → di 1,0 km app meminta fokus audio `USAGE_ASSISTANCE_NAVIGATION_GUIDANCE`, Google TTS memutar ±7,6 dtk, fokus dilepas segera setelahnya (`dumpsys audio`, stack kosong). Lap otomatis tidak ikut berubah. Ride uji dibuang, service berhenti; GPS simulasi dan Pengumuman suara dikembalikan ke Mati.
- Isi suara tidak bisa didengar lewat ADB; kalimat dibangun dari string en/id yang ditinjau.

## 7. Keamanan
Tidak ada jaringan, izin, atau komponen baru; teks hanya data ride lokal dan diucapkan di HP.

## 8. Penyimpangan
Tidak ada.

## 9. Risiko & bug yang diketahui
- HP tanpa suara bahasa Indonesia memakai suara default HP (bisa terdengar beraksen); pengguna dapat memasang suara di setelan TTS Android.
- Ucapan memakai `QUEUE_ADD`: bila km dan lap bersamaan, keduanya diucapkan berurutan.

## 10. Cara menguji
1. Setelan → Ride, layar & baterai → Pengumuman suara → 1 km.
2. Ride ±1 km (atau GPS simulasi di Developer): HP menyebutkan "1 kilometer. Waktu … Rata-rata … kilometer per jam", musik dipelankan sebentar.
3. Tekan LAP: "Lap 1. Waktu lap …".
