---
Phase: phase13-small-screen
Status: done
Depends on: T13.1, T13.3, T13.4
Related: -
---

# Feature Report — T13.5–T13.8: Perbaikan audit layar kecil

**Tanggal:** 2026-11-21
**Branch:** `feature/T13.5-T13.8-audit-fixes`
**Status:** Selesai 2026-11-21

## 1. Ringkasan
Sisa temuan audit T13.1 diperbaiki untuk layar < 360 dp: Sambutan onboarding (tombol Mulai langsung terlihat), kartu bulan Riwayat (angka tidak menempel), kolom kontak Keselamatan (bertumpuk). Bersama T13.3 (Rute kosong) dan T13.4 (layar jeda), **semua 4 temuan P2 beres**. Di 360 dp ke atas tidak ada yang berubah.

## 2. Perubahan per lapisan
| Lapisan | File | Keterangan |
|---|---|---|
| `:ui-common` | `AdaptiveDimens` | Token `displaySize`, `displayLineHeight`, `statColumnGap` |
| `:feature-settings` | `OnboardingWelcome` | Judul dari token; kartu contoh hanya di `REGULAR` |
| `:feature-settings` | `SafetyScreen` | Kolom kontak `Column` di `COMPACT`, `Row` di `REGULAR` |
| `:feature-history` | `HistoryScreen.MonthCard` | `spacedBy(statColumnGap)` |
| Dokumen | `13-UI-SCREENS.md` | "Layout harus benar di 320 dp; 360 dp ke atas memakai ukuran normal" (DoD Fase 13) |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak berubah.

## 5. Checklist kode
`when` exhaustive atas `WindowWidthClass`; konstanta di `AdaptiveDimens`; tidak ada target sentuh yang mengecil.

## 6. Hasil testing
- `WindowWidthClassTest`: 9 token (`Regular` = nilai lama, `Compact` dalam batas).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅.
- `compare.py` (APK `main` sebelum task vs task; Riwayat, Keselamatan, Sambutan): **412/390/360 dp identik**; 320 dp ketiganya berubah.
- 320 × 569 dp (tinggi Sony XZ, `wm size 720x1280` + `wm density 360`, lalu dikembalikan): Sambutan menampilkan judul, teks, 3 fitur, dan **tombol Mulai tanpa scroll** (sebelumnya 2× scroll).

## 7. Keamanan
§D 13 poin: tidak berlaku (tata letak saja).

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- T13.6–T13.8 ditutup berdasarkan audit T13.1 (tanpa masalah lain di layar yang diaudit), bukan pemeriksaan ulang setiap butir spesifikasi (D-146).

## 9. Risiko & bug yang diketahui
1. Belum diaudit di 320 dp: Detail rute, editor komponen sepeda, layar insiden, bantuan Strava, galeri share, editor segmen.
2. Utang UI-07 lama (sama di semua lebar): swatch share 32 dp, tab 48 dp, chip Profil aktivitas, baris Bahasa, kotak halaman data 47 dp (audit §3a).

## 10. Cara menguji (untuk pemilik proyek)
`adb shell wm size 720x1280 && adb shell wm density 360`, buka onboarding (HP baru) → tombol Mulai terlihat; kembalikan dengan `wm size reset` dan `wm density reset`.
