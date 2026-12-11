---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.2
Related: -
---

# Feature Report — T11.4: Elevasi (rombak)

**Tanggal:** 2026-11-19
**Branch:** `feature/T11.4-elevation`
**Status:** Diterima (rencana disetujui pemilik)

## 1. Ringkasan
Bagian **Elevasi** kini mengikuti susunan referensi: grafik ketinggian terhadap jarak, lalu **Kenaikan elevasi**, **Elevasi maks** (disorot), Penurunan, dan Elevasi min.

Sumbu Y memakai rentang data ditambah ±10 % ruang di atas dan bawah sebelum dibulatkan. Dengan begitu garis tidak menempel di tepi grafik (120–132 m → sumbu 115–135 m). Sumbu tidak turun di bawah 0 bila datanya tidak. Grafik dan bagian disembunyikan bila tidak ada data ketinggian (sudah sejak T11.2).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `elevationStats` | Urutan ASCENT, MAX, DESCENT, MIN |
| UI bersama (`:ui-common`) | `ChartScale.yAxis` | `DATA_MARGIN = 0.1` untuk `DATA_RANGE`, dibatasi ≥ 0 untuk data positif |
| Presentation (`:feature-history`) | `labelRes(section)` | Elevasi memakai label "Elevasi maks"/"Elevasi min" |
| Resource | `strings.xml` en/id | `detail_stat_ascent` → Kenaikan elevasi / Elevation gain; `detail_stat_descent` (id) → Penurunan; baru `detail_stat_elevation_max/min`; `detail_info_elevation` diperbarui |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource baru.

## 5. Checklist kode
- [x] Konstanta bernama (`DATA_MARGIN`); `when` exhaustive; teks en/id; logika urutan di `:core`.

## 6. Hasil testing
- **Unit test:**
  - `ChartScaleTest` "the elevation line keeps room above and below" (120–132 → 115..135; 0,5–30 → mulai 0); test sumbu yang ada tetap lulus.
  - `UseCasesTest`: urutan angka elevasi.
- **Gradle:** `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` ✅ exit 0.
- **Uji perangkat** (RMX3830, build debug, "Gowes Pagi", subagent):
  - **Tangkapan pertama dari aplikasi dingin:** peta gelap dengan rute tampil, EGL mulai (D-119).
  - Elevasi: Kenaikan elevasi 8 m, Elevasi maks 132 m (disorot), Penurunan 0 m, Elevasi min 120 m.
  - Sumbu 115–135 m; garis ±120,3–132,3 tidak menyentuh batas.
  - ⓘ dengan teks baru.
  - Kecepatan tidak berubah.
  - Crash 0, StrictMode 0 saat membuka detail.

## 7. Keamanan
Tidak ada input, izin, jaringan, atau komponen baru. Lint Security 0.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada.

## 9. Risiko & bug yang diketahui
Ruang ±10 % juga berlaku untuk grafik lain yang memakai `DATA_RANGE`. Saat ini hanya elevasi yang memakainya.

## 10. Cara menguji (untuk pemilik proyek)
Riwayat → buka ride → bagian Elevasi: empat angka dalam urutan di atas; garis tidak menempel di tepi grafik.
