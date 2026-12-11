---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: -
Related: -
---

# Feature Report — T11.10: Audit tampilan terang

**Tanggal:** 2026-11-20
**Branch:** `feature/T11.10-light-audit`
**Status:** Selesai (opsi dipilih pemilik; uji HP lulus)

## 1. Ringkasan
Semua token warna tema terang diukur dengan rumus kontras WCAG 2.1 dan dikunci oleh test. Yang gagal diperbaiki **hanya di tema terang**: garis jejak biru, warna zona HR/power, pita grade, oranye aksen, hijau, dan teks peringatan dibuat lebih pekat. Ikon dan cincin peringatan tidak lagi kuning pucat. Logo dengan bagian putih (jarum logo RideComp, "Powered by Strava") mendapat versi hitam. Widget mengikuti mode HP. Tema gelap tidak berubah.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Design system (`:ui-common`) | `RideCompColors.kt` | `TrackLight`, `LightZoneColors`, `LightGradeBandColors`; `AccentLight`/`OkLight`/`WarnTextLight` lebih pekat; `onTrack` putih di terang; KDoc `warn` vs `warnText` |
| Design system (`:ui-common`) | `ThemeContrastTest` (baru), `logo_powered_by_strava_black.xml`, `ic_ridecomp_mark_light.xml` | Test kontras kedua tema |
| Presentation | `ActivityDetailScreen` (piala, ikon power), `PreRideScreen` (cincin GPS), `OnboardingScreen` (ikon notifikasi) | `warn` → `warnText` (gelap tetap kuning) |
| Presentation | `StravaScreen`, `OnboardingWelcome` | Logo hitam di tema terang |
| App | `res/values-notnight/colors.xml` | Widget terang saat HP mode terang |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource baru.

## 5. Checklist kode
- [x] Warna hanya di `Palette`/token; tanpa hex di layar.
- [x] Ambang kontras sebagai konstanta bernama di test; pengecualian tema gelap tercatat dengan alasan.
- [x] Logo Strava resmi: path tidak diubah, hanya warna hitam sesuai varian pedoman.

## 6. Hasil testing
- `ThemeContrastTest` (gelap & terang): teks ≥ 4,5:1 di `bg`/`surface`/`surfaceAlt` (7 token), data ride ≥ 7:1, teks di atas warna isi & kartu bernuansa ≥ 4,5:1, tombol bahaya (teks besar) ≥ 3:1, garis/batang/ikon/zona/pita grade ≥ 3:1. Sebelum perbaikan gagal (contoh terang: `track` 2,6; zona hijau 1,8; kuning 1,6; pita grade 1 ±1,1).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL, exit 0.
- Uji perangkat (realme RMX3830, tema Terang, subagent Sonnet, tangkapan di scratchpad): Beranda, persiapan ride (cincin GPS amber), Riwayat, detail Gowes Pagi (peta, grafik kecepatan/elevasi/HR/power/cadence, batang zona Z1–Z7 semua terlihat, Hasil), Rekor, Segmen & Rute (kosong), Latihan (kosong), Sensor, Setelan (kartu peringatan), Strava (logo hitam terlihat), galeri share. **Layar ride** dengan GPS simulasi ±2,5 mnt: halaman data, peta (jejak biru jelas), elevasi, blok "JEDA OTOMATIS", layar jeda: semua terbaca. Ride uji **dibuang** lewat "Buang ride" (tidak tersimpan); Riwayat tetap 2 ride asli. GPS simulasi dimatikan, tema kembali Gelap. Logcat: tanpa FATAL, StrictMode, atau leak.
- Insiden uji: setelan jeda otomatis sempat tergeser ke 10 dtk oleh ketukan subagent, dikembalikan ke 5 dtk; dicek dari salinan DB HP (`ride.auto_pause_delay_s = 5`, `app.theme = dark`, 2 ride).

## 7. Keamanan
- Checklist §D: tidak ada izin, jaringan, komponen, atau penyimpanan baru. 13 poin: N/A.
- Android Lint Security: 0 temuan. Secret scan: hook pre-commit bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- 02-DESIGN dulu menulis "≥ 7:1" untuk semua tema terang; kini 7:1 untuk data ride, 4,5:1 teks lain, 3:1 grafik (sesuai rencana T11.10, D-127).
- Pengecualian tercatat: pita grade 5 tema gelap 2,8:1 di `surface` (tema gelap dipertahankan, D-110); tombol bahaya kecil (15 sp) di tema gelap 3,3:1 (tidak berubah dari sebelumnya).

## 9. Risiko & bug yang diketahui
- Tidak terlihat di HP karena datanya kosong: profil tanjakan rute (pita grade), grafik tren & batang intensitas Latihan; dijamin oleh test kontras token, belum oleh tangkapan layar.
- Widget versi terang belum ditangkap layar (tidak ada widget di layar utama HP; menambahkannya mengubah launcher pemilik).
- Uji di bawah sinar matahari asli tetap bagian uji lapangan A1–A7 di akhir fase.

## 10. Cara menguji (untuk pemilik proyek)
1. Setelan → Tampilan → Terang, buka detail ride: batang zona & grafik jelas.
2. Rekam ride singkat di luar ruangan dengan tema Terang: angka, peta, dan banner terbaca di bawah matahari.
