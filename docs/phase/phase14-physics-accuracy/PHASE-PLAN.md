# Rencana Fase 14: Akurasi Perhitungan Fisik (Power, Kecepatan, Elevasi)

**Status:** selesai 2026-12-09 (D-152, D-153). Ditutup atas permintaan pemilik tanpa verifikasi ride nyata (RULE-EXCEPTION, lihat D-153 dan §7 Penutup fase).
**Acuan:** `docs/core/05-DATA-MODEL.md` §3.1–3.2 (kecepatan), §3.5 (elevasi), §3.7 (estimated power), §3.10 (kalori); `docs/core/09-RELIABILITY-RULES.md` (MEM-05 ring buffer); `docs/MEMORY.md` (D-148, kandidat sebelum fase ini dibuka).

---

## 1. Permintaan

Pemilik membandingkan angka RideComp dengan Strava dan merasa kurang akurat secara umum pada: estimated power, kecepatan/GPS, kalori, dan grade/tanjakan. Diminta diimprovisasi berdasarkan model fisika referensi (power_v_speed.html, model Gribble — F_roll + F_grav + F_aero + F_acc, sama dengan yang sudah dipakai RideComp).

## 2. Kondisi saat ini (hasil audit kode)

Model fisika yang dipakai sekarang **sudah benar secara struktur** dan identik dengan referensi: `P = max(0, (F_roll+F_grav+F_aero+F_acc)·v / η)` (`core/.../engine/metrics/SensorMetrics.kt:106-144`). Celah akurasinya ada di **konstanta yang dibuat tetap padahal datanya sudah tersedia**, bukan di rumusnya:

| Area | Implementasi sekarang | Celah |
|---|---|---|
| Estimated power | `EstimatedPowerConfig` (`core/.../config/MetricsConfig.kt:21-34`): ρ udara tetap **1.16 kg/m³**, Crr 2 pilihan (road/gravel), CdA 3 pilihan (tops/hoods/drops), efisiensi drivetrain tetap 0.97 | ρ udara tidak menyesuaikan tekanan aktual (barometer sudah dibaca tiap detik untuk elevasi, §3.5) — di dataran tinggi/cuaca ekstrem F_aero meleset |
| Kecepatan GPS | `ExponentialSmoother` alpha tetap 0.3 (`GpsConfig.SPEED_EMA_ALPHA`), filter spike/akurasi di `GpsFilter.kt` (tolak fix akurasi > 30 m) | Alpha tetap tidak membedakan fix yang sangat akurat (±3 m) vs yang pas lolos ambang (±29 m) — smoothing sama padahal kualitas datanya beda jauh |
| Kalori | Rumus Keytel (HR) + kJ power meter (`SensorMetrics.kt:146-166`), prioritas power→HR→estimated power sesuai §3.10 | Sudah rumus standar industri (sama dipakai Garmin/TrainingPeaks); **tidak diubah** — deviasi vs Strava lebih mungkin dari sumber power yang beda, bukan rumus kalorinya |
| Grade/elevasi | Barometer + kalibrasi offset sekali + moving average 10 s + histeresis anchor; GPS altitude fallback + median 30 s + step-limit 0.5 m/s (`ElevationTracker.kt`) | Barometer drift jangka panjang & GPS altitude noise tetap jadi batas akurasi; perbaikan nyata butuh referensi eksternal (DEM) — sudah ditandai `docs/MEMORY.md` D-148 sebagai kandidat terpisah sebelum fase ini |

## 3. Keputusan

| # | Keputusan | Catatan |
|---|---|---|
| R1 | ρ udara dihitung dinamis dari tekanan barometer aktual (model atmosfer standar ISA), **tanpa sensor suhu tambahan** — pakai asumsi suhu standar ISA per ketinggian, bukan suhu terukur | Tidak nambah dependency/sensor baru |
| R2 | Smoothing kecepatan GPS jadi **alpha adaptif** berdasar akurasi fix yang sudah dibaca `GpsFilter` (fix lebih akurat → dipercaya lebih besar) | Tidak ada Kalman filter — ditolak karena nambah beban sensor/baterai terus-menerus di HP low-end, tidak sepadan dengan gain akurasi di gerak sepeda (bukan pejalan kaki di urban canyon) |
| R3 | Kalori **tidak diubah** di fase ini | Rumus Keytel sudah sesuai standar industri; risiko regresi lebih besar dari manfaatnya |
| R4 | Koreksi grade/elevasi pakai DEM offline (D-148) **dikeluarkan dari fase ini**, jadi fase/task terpisah dengan rencana sendiri (data DEM per provinsi, storage, lookup — scope besar) | Supaya Fase 14 tetap satu fokus (satu fase per sesi, CLAUDE.md §3) |
| R5 | Semua konstanta baru tetap satu tempat per lapisan: `EstimatedPowerConfig`/`GpsConfig` di `core.config` (prinsip 7 CLAUDE.md), tanpa magic number baru di kode fitur | — |

## 4. Prinsip teknis

**T14.1 — ρ udara dinamis**
1. Rumus ISA: `ρ = ρ0 · (1 − L·h/T0)^(g·M/(R·L) − 1)` disederhanakan jadi fungsi dari tekanan terukur langsung: `ρ(P) = P / (R_specific · T(h))`, dengan `T(h)` dari lapse rate standar ISA (`T0 − L·h`), `h` dari `BarometricAltitude.altitudeM` yang sudah ada.
2. Tambahan: `EstimatedPowerConfig` dapat fungsi `airDensityKgM3(pressureHpa: Double, altitudeM: Double): Double`, menggantikan konstanta `AIR_DENSITY_KG_M3` sebagai default/fallback (dipakai saat barometer tidak tersedia, mis. HP tanpa sensor barometer).
3. `EstimatedPowerModel.watts` menerima `airDensityKgM3` sebagai parameter `PowerModelInput` (bukan baca konstanta langsung), supaya testable dan tidak melanggar "satu data field = satu sumber state".
4. Tanpa barometer → fallback ke konstanta 1.16 (perilaku sekarang, tidak regresi di HP tanpa sensor ini).

**T14.2 — Smoothing speed adaptif**
1. `GpsFilter`/fix GPS sudah membawa nilai akurasi (dipakai untuk ambang 30 m). Nilai ini diteruskan ke `ExponentialSmoother` sebagai dasar alpha: akurasi baik (≤ beberapa meter) → alpha mendekati batas atas (respons cepat); akurasi mendekati ambang 30 m → alpha mendekati batas bawah (smoothing berat).
2. Rentang alpha (misal `SPEED_EMA_ALPHA_MIN`/`SPEED_EMA_ALPHA_MAX`) tetap konstanta di `GpsConfig`, bukan hardcode di algoritma.
3. Wheel sensor speed (prioritas tertinggi, sudah ada) **tidak terpengaruh** — adaptif ini hanya untuk jalur GPS.
4. Rolling window ring buffer existing (MEM-05) tidak berubah strukturnya, hanya nilai alpha per sampel.

## 5. Dampak pada data/dokumen

- `docs/core/05-DATA-MODEL.md` §3.1–3.2 dan §3.7: perbarui deskripsi ρ udara dan alpha speed jadi "dinamis", catat fallback.
- Tidak ada perubahan skema DB (field yang disimpan tetap sama; hanya cara hitung internal).
- Tidak ada dependency baru (DEP-02 aman).

## 6. Daftar centang Fase 14

- [x] T14.1 ρ udara dinamis dari barometer untuk estimated power
- [x] T14.2 Smoothing kecepatan GPS adaptif berbasis akurasi fix

**Penutup fase**
- [x] `docs/core/05-DATA-MODEL.md` diperbarui
- [⏸] Verifikasi device (uji ride nyata, bandingkan power/speed sebelum-sesudah) — **dilewati atas permintaan pemilik** (D-153, RULE-EXCEPTION). Sudah ada simulasi GPS di realme RMX3830 + unit test lengkap, tapi bukan ride nyata dengan barometer/perubahan ketinggian berarti. Risiko sisa: efek R1/R2 di lapangan belum terkonfirmasi — jadi kandidat pertama bila POWER EST atau kecepatan terasa aneh nanti.
- [x] `docs/MEMORY.md` & `docs/core/06-ROADMAP.md` diperbarui

## 7. Di luar cakupan (ditunda)

- Koreksi grade/elevasi via DEM offline (D-148) — fase/task terpisah.
- Kalori — tidak diubah.
- Headwind/tailwind dari data cuaca eksternal — butuh network call baru + HTTPS + privacy review, belum diajukan.
- Kalman filter fusi GPS+accelerometer — ditolak (R2), biaya baterai tidak sepadan.
