---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: -
Related: -
---

# Feature Report — T11.1: Komponen grafik `RideChart`

**Tanggal:** 2026-11-19
**Branch:** `feature/T11.1-ride-chart`
**Status:** Diterima (pemilik menyetujui rencana; pengukuran rilis ditunda ke akhir Fase 11 atas pilihan pemilik)

## 1. Ringkasan
Grafik baru `RideChart` di `:ui-common` menggantikan `AxisLineChart` di halaman detail ride. Angka sumbu kini bulat (1-2-5 × 10ⁿ: 0 · 10 · 20 · 30 km/j, 120 · 125 · 130 m), label jarak bulat di bawah (2 · 4 · 6 km), satuan di pojok sumbu, garis bantu tipis, elevasi abu-abu samar di belakang grafik kecepatan, garis rata-rata putus-putus, serta sentuh/geser untuk membaca nilai. Setiap grafik paling banyak 300 titik (rata-rata per kelompok sampel) sehingga ride 3 jam tetap ringan; celah sensor digambar putus.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `RideConfig.CHART_MAX_POINTS` | 1.000 → 300 (anggaran performa §8) |
| Domain (`:core`) | `LoadRideChartUseCase` (`ChartUseCases.kt`) | Rata-rata per ember `ceil(n/300)` sampel berurutan (kecepatan, elevasi, HR, cadence, power; null dilewati, ember tanpa nilai tetap null = celah). Jarak = sampel terakhir ember. Dibaca per `TRACK_CHUNK_SIZE` |
| UI bersama (`:ui-common`) | `ChartScale.kt` (baru) | `ChartYScale` (FROM_ZERO, DATA_RANGE), `ChartAxis`, `ChartScale.niceStep/yAxis/xTicks/round/decimalsFor` — matematika murni, diuji unit |
| UI bersama (`:ui-common`) | `RideChart.kt` (baru) | Canvas tanpa library; seri latar opsional dengan skala sendiri; lebar gutter minimum tetap (`"8888"`) agar plot tidak bergeser antar tab; preview `@ThemePreviews` |
| UI bersama (`:ui-common`) | `AxisLineChart.kt` (dihapus) | Satu-satunya pemakai beralih ke `RideChart` |
| Presentation (`:feature-history`) | `ActivityDetailScreen.Charts`, `ActivityDetailViewModel` | Memakai `RideChart`; elevasi DATA_RANGE, lainnya dari nol; elevasi sebagai latar di tab Kecepatan; deskripsi aksesibilitas "Kecepatan, AVG …, MAX …"; data class `RideChart` → `DetailChart` (bentrok nama) |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Tidak ada resource berat baru (hanya Canvas Compose; data dimuat sekali per layar oleh ViewModel yang ada) | — | — | LeakCanary (debug) bersih saat uji HP |

## 5. Checklist kode
- [x] Clean Architecture: perhitungan rata-rata di `:core`, skala sumbu murni di `:ui-common`, layar hanya merangkai.
- [x] Tanpa magic number (konstanta di `ChartScale`, `RideChart`, `RideConfig`), tanpa `!!`.
- [x] Warna dari token tema, teks dari skala tipografi; tanpa animasi (layar detail, bukan layar ride).
- [x] Preview `@ThemePreviews`.
- [x] Teks: memakai string yang ada (`detail_chart_hint`, judul & label statistik) — tidak ada string baru.
- [x] Celah data tidak digambar nol.

## 6. Hasil testing
- Unit test baru: `ChartScaleTest` (6 test: langkah 1-2-5, sumbu kecepatan 0–50, elevasi 6–16, garis datar, label jarak 10,99 km → 2·4·6·8·10, desimal) dan `UseCasesTest` "a 3 hour ride becomes at most 300 averaged points, gaps stay gaps" (10.800 sampel).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ exit 0 (setelah perbaikan terakhir).
- Uji perangkat (realme RMX3830, build **debug**, ride simulasi 1 menit "Gowes Pagi" 0,50 km, uji oleh subagent): sumbu bulat di semua tab (Kecepatan 0–40, Elevasi 120–135, HR 0–200, Cadence 0–100, Power 0–300), label 0,1–0,4 km, satuan tampil, sentuh/geser berfungsi, tanpa crash/leak. Temuan (latar elevasi terlalu pekat; plot bergeser antar tab) diperbaiki dan dicek ulang dengan tangkapan layar.
- **Indikasi performa (build debug, bukan rilis — pilihan pemilik):** buka detail + scroll + ganti 5 tab: 200 frame, janky 6,5 %, p50 15 ms, p90 25 ms, p95 36 ms, p99 350 ms (frame pertama membuka layar; < 700 ms). Memori PSS 131 MB (Riwayat) → 193 MB (detail terbuka, termasuk peta MapLibre yang sudah ada sebelum Fase 11). Debug tanpa R8 lebih lambat; **angka resmi §8 diukur dengan build rilis di akhir Fase 11**, termasuk pembanding sebelum Fase 11 untuk batas memori < 20 MB.

## 7. Keamanan
- Checklist §D: tidak ada input luar baru, izin, komponen ter-export, jaringan, penyimpanan, log lokasi, atau secret; data grafik berasal dari DB lokal yang sudah ada. 13 poin: N/A atau tidak berubah.
- Android Lint Security: 0 temuan (lint lulus).
- Secret scan: hook pre-commit bersih.
- Dependency baru / komponen ter-export / izin baru: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Rencana menyebut "rata-rata per ember **jarak**"; diimplementasikan per ember **sampel berurutan** (1 Hz → setara waktu). Lebih sederhana, tanpa ember kosong saat berhenti, dan sumbu X tetap jarak. Dicatat di D-115.
- Pengukuran performa dengan build rilis ditunda ke akhir fase (pemilik: "Ukur dengan debug saja").

## 9. Risiko & bug yang diketahui
- Batas memori §8 belum terbukti dengan build rilis (lihat §6).
- Ride sangat pendek (< 0,1 km) tidak menampilkan label jarak (sengaja, terlalu rapat).

## 10. Cara menguji (untuk pemilik proyek)
1. Buka Riwayat → pilih ride yang punya sensor.
2. Ganti tab Kecepatan/Elevasi/HR/Cadence/Power: angka sumbu bulat, satuan di kiri atas, plot tidak bergeser.
3. Di tab Kecepatan, elevasi tampil abu-abu samar di belakang.
4. Sentuh dan geser grafik: garis penanda + nilai pada jarak itu.
