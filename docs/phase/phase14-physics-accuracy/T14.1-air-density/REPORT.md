---
Phase: phase14-physics-accuracy
Status: done
Depends on: -
Related: T14.2 (fase ditutup bersama, D-153)
---

# Feature Report — T14.1: ρ udara dinamis untuk estimated power

**Tanggal:** 2026-12-09
**Branch:** `feature/T14.1-air-density` (sudah di-merge ke `main`)
**Status:** Diterima

## 1. Ringkasan
Estimated power sekarang memakai densitas udara yang dihitung dari ketinggian ride (model ISA troposfer), bukan konstanta tetap 1,16 kg/m³. Tanpa barometer (`altitudeM == null`), perilaku tetap sama persis seperti sebelumnya (fallback ke konstanta). Tidak ada perubahan pada field yang ditampilkan atau disimpan — hanya cara `estimatedPowerW` dihitung secara internal.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `config/MetricsConfig.kt` — `EstimatedPowerConfig.airDensityKgM3(altitudeM)` | Fungsi ISA baru, konstanta `SEA_LEVEL_TEMPERATURE_K`/`TEMPERATURE_LAPSE_RATE_K_PER_M`/`DENSITY_EXPONENT`, hasil diklem ≥ 0 |
| Domain (`:core`) | `engine/metrics/SensorMetrics.kt` — `PowerModelInput.airDensityKgM3` (default konstanta lama) | `EstimatedPowerModel.watts` memakai `input.airDensityKgM3`, bukan konstanta langsung |
| Domain (`:core`) | `engine/recording/SensorRideMetrics.kt` — `onMovingSecond`/`estimate` menerima `altitudeM: Double?` | Null → fallback konstanta; ada nilai → `EstimatedPowerConfig.airDensityKgM3` |
| Domain (`:core`) | `engine/recording/RideRecorder.kt:277-279` | `tick()` meneruskan `elevationSnapshot.altitudeM` ke `sensors.onMovingSecond` |

Data/Platform/Presentation: tidak disentuh (tidak ada perubahan skema, API, atau UI).

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak relevan — tidak ada resource berat baru (tidak ada GPS/BLE/wakelock/listener baru).

## 5. Checklist kode
- Tanpa `!!`, tanpa magic number di luar `com.ridecomp.core.config` — ✅
- `val`/koleksi immutable — ✅
- Satuan SI (meter, kg/m³) — ✅
- Tidak ada perubahan skema DB — ✅ (N/A)
- Tidak ada dependency baru — ✅ (N/A, DEP-02)

## 6. Hasil testing
- Unit test baru: 7
  - `EstimatedPowerConfigTest` (3): densitas di 0 m = konstanta; menurun seiring ketinggian; tidak pernah NaN/negatif di ketinggian ekstrem
  - `EstimatedPowerModelAirDensityTest` (1): densitas lebih rendah → power lebih rendah di kecepatan sama
  - `SensorRideMetricsTest` (2): `altitudeM = null` identik dengan `altitudeM = 0.0`; ketinggian tinggi → power lebih rendah
- `./gradlew ktlintCheck detekt lint test koverVerify`: ✅ (semua BUILD SUCCESSFUL, termasuk `:app`/`:data` test)
- Coverage `:core`: lolos `koverVerify` (ambang proyek tidak berubah)
- LeakCanary/StrictMode: N/A — tidak ada perubahan Android/lifecycle
- `dumpsys`: N/A
- Uji perangkat: Simulated GPS di realme RMX3830 (`com.ridecomp.app.debug`, 2026-12-09) — ride 2:28, `track_points.est_power` merespons akselerasi tanpa crash (93–436 W), `alt_m` dari GPS fallback mengalir ke `airDensityKgM3`. Swing altitude simulator kecil (120–135 m) sehingga efek ρ belum terlihat jelas (ρ 1,1467 vs 1,1450 kg/m³, ~0,15%). **Ride nyata dengan barometer & perubahan ketinggian berarti tidak dilakukan** — dilewati atas permintaan pemilik (D-153, RULE-EXCEPTION)

## 7. Keamanan
- Checklist review manual (§D): tidak ada input luar baru, tidak ada komponen Android baru — tidak relevan untuk 13 poin
- Android Lint Security: 0 temuan (bagian dari `./gradlew lint` di atas)
- Secret scan: tidak ada file sensitif disentuh
- Dependency baru: tidak ada
- Komponen ter-export/izin baru: tidak ada
- Risiko keamanan sisa: tidak ada

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
D-153: fase ditutup tanpa verifikasi ride nyata (dilewati atas permintaan pemilik). Implementasi sendiri tidak menyimpang dari R1 (PHASE-PLAN.md §3) atau PLAN.md.

## 9. Risiko & bug yang diketahui
- **Belum diverifikasi dengan ride nyata** (dataran tinggi/perubahan ketinggian berarti, HP dengan barometer) — hanya unit test + simulasi GPS (lihat §6). Jika POWER EST terasa aneh di ride nyata nanti, cek fungsi ini dulu (D-153).
- `docs/core/05-DATA-MODEL.md` §3.7 sudah diperbarui.

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew :core:test --tests "*EstimatedPowerConfigTest*,*EstimatedPowerModelAirDensityTest*,*SensorRideMetricsTest*"` — semua hijau.
2. Baca `EstimatedPowerConfig.airDensityKgM3` di `core/src/main/kotlin/com/ridecomp/core/config/MetricsConfig.kt` untuk verifikasi rumus ISA.
3. Verifikasi lapangan (ride nyata dengan barometer di dataran tinggi vs rendah) belum dilakukan — lakukan sendiri bila ingin memastikan efek nyatanya sebelum rilis.
