---
Phase: phase20-ride-screen-redesign
Status: done
Depends on: -
Related: D-180
---

# Feature Report — T20.2: Ikon Play pada tab Ride

**Tanggal:** 2026-12-11
**Branch:** `feature/T20.1-redesign-layar-ride`
**Status:** Selesai; dicek ulang di `main` (lihat T20.1 REPORT §11)

## 1. Ringkasan
Tombol tengah bottom navigation ("Ride") yang tadinya ikon sepeda kini ikon Play (segitiga).

## 2. Perubahan
| Lokasi | Perubahan |
|---|---|
| `app/.../navigation/TopLevelDestination.kt` | `HOME.iconRes` = `ic_play` (sebelumnya `ic_nav_ride`) |
| `ui-common/.../component/Navigation.kt` | preview nav memakai `ic_play` |
`ic_nav_ride` tetap dipakai di tempat lain sebagai ilustrasi (onboarding, panduan, kartu share), sengaja tidak diubah.

## 3. Dependency baru / resource lifecycle
Tidak ada. Drawable `ic_play` sudah ada.

## 4. Hasil testing
Dicek di RMX3830 (tema gelap dan terang): tombol tengah menampilkan Play. Lihat verifikasi lengkap di REPORT T20.1 §6.

## 5. Keamanan, penyimpangan, risiko
Tidak ada perubahan relevan; tidak ada RULE-EXCEPTION.
