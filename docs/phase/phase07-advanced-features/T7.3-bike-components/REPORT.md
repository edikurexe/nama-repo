---
Phase: phase07-advanced-features
Status: done
Depends on: -
Related: -
---

# Feature Report — T7.3: Komponen sepeda

**Tanggal:** 2026-11-17
**Branch:** `feature/T7.3-bike-components`
**Status:** Diuji di perangkat, di-merge ke `main`

## 1. Ringkasan
Tiap sepeda tersimpan bisa punya komponen (rantai, ban, kampas rem, sprocket, servis, lainnya). Jarak komponen dihitung otomatis dari ride dengan sepeda itu sejak dipasang (+ jarak awal bila bukan baru). Saat mencapai batas: bilah oranye, "Saatnya diganti atau diservis", dan "⚠ Perlu servis: Rantai" di daftar sepeda dan di persiapan ride. "Baru diganti" mengulang dari 0 km. Setiap ride kini menyimpan sepedanya.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `model/BikeComponents.kt`, `BikeComponentRepository`, `usecase/BikeComponentUseCases.kt` | Jenis + batas umum, keausan, validasi, ganti, hapus |
| | `NewActivity.bikeId`, `RideSetup.bikeId` | Sepeda ride |
| Data (`:data`) | `BikeComponentEntity`, `BikeComponentDao` (jarak dihitung di SQL), `BikeComponentRepositoryImpl`, `ActivityEntity.bikeId` | Skema v9, `MIGRATION_8_9` |
| Platform | `RecordingService.rideSetup` | `bikeId` dari sepeda terpilih |
| Presentation (`:feature-ride`) | `ComponentScreen.kt`, `ComponentEditorViewModel`, `BikesViewModel`/`BikesScreen`, `PreRideViewModel`/`PreRideScreen` | Daftar & form komponen, peringatan |
| App | `BikeRoutes` (rute sepeda dipindah dari `AppRoutes`), DI | |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource baru. Query keausan adalah Flow Room (tabel `activities` + `bike_components`), dikoleksi oleh ViewModel layar.

## 5. Checklist kode
- [x] Migrasi eksplisit + test JVM & perangkat; tanpa destructive migration.
- [x] Tanpa magic number (batas di `ComponentType`, rentang di `ComponentLimits`).
- [x] String en/id; angka km dikelompokkan sesuai locale (observable, lint NonObservableLocale).

## 6. Hasil testing
- Unit test baru: `BikeComponentUseCasesTest` (4), `BikeViewModelsTest` (+2: komponen baru jadi "due" di sepeda, ganti & hapus), `MigrationSqlTest` 8→9; `AppModulesTest` VM baru.
- Test perangkat `RideCompMigrationTest`: **8/8 lulus** (realme RMX3830), termasuk 8→9 (ride lama → sepeda pertama; komponen terhapus bersama sepeda).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL.
- Uji perangkat: dipasang di atas data v8 → migrasi 8→9 tanpa crash, Sepedaku "total 1 km" dari 2 ride lama; tambah Rantai "sudah dipakai 3000 km" → "3.000 / 3.000 km", bilah oranye, "Saatnya diganti"; "⚠ Perlu servis: Rantai" di Sepeda saya dan persiapan ride; Baru diganti → "0 / 3.000 km"; Hapus komponen (konfirmasi) → kosong lagi. Crash buffer kosong.

## 7. Keamanan
Tidak ada jaringan/izin/komponen ter-export baru; input angka divalidasi rentang (0 < batas ≤ 100.000 km, 0 ≤ jarak awal ≤ 100.000 km), nama dipangkas 30 karakter.

## 8. Penyimpangan
D-89 ("tanpa `activities.bike_id`") diganti D-93.

## 9. Risiko & bug yang diketahui
- Ride yang direkam di v8 dengan sepeda selain sepeda pertama tercatat pada sepeda pertama (data sepeda per ride belum ada saat itu).
- Jarak komponen selalu km (juga di satuan imperial).

## 10. Cara menguji
Setelan → Sepeda saya → pilih sepeda → Komponen → Tambah komponen; ride dengan sepeda itu lalu lihat jaraknya bertambah.
