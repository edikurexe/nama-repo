---
Phase: phase12-smartwatch-hr
Status: done
Depends on: -
Related: T12.5c
---

# Feature Report — T12.5b: Sensor "Jam tangan (eksperimental)" untuk Aolon GTR 3

**Tanggal:** 2026-11-21
**Branch:** `feature/T12.5b-gloryfit-watch`
**Status:** Selesai, diuji di HP dengan jam milik pemilik. Penentu akhir: T12.5c (ride sungguhan 30 menit).

## 1. Ringkasan
Jam Aolon GTR 3 (aplikasi GloryFit) sekarang bisa menjadi sensor detak jantung di RideComp:
1. Di Sensor, nyalakan **Tampilkan semua perangkat Bluetooth**, lalu **Periksa** jam. Jam tersimpan dengan label "Detak jantung · Jam tangan (eksperimental) · tutup GloryFit sebelum ride".
2. Saat ride, RideComp menyambung, memulai mode olahraga jam (`FD 11 02 01`), mengirim jam olahraga `FD 44` tiap detik seperti GloryFit, dan menampilkan HR di layar ride.
3. Saat ride selesai, RideComp mengirim `FD 00 02 01` (jam berhenti mengukur) lalu menutup GATT.

Karena jam hanya mengirim saat nilainya berubah, nilai terakhir ditahan dan diulang tiap detik sampai 30 dtk. Protokol ada di `04-INTEGRATIONS.md` §A.5a.

Bug lama ikut diperbaiki: sensor tersimpan dengan alamat yang bukan alamat Bluetooth (sensor simulasi debug `SIM:0x` yang terbawa ke build release) membuat `getRemoteDevice` melempar error dan mematikan **semua** sensor saat ride. Sekarang sensor seperti itu dilewati.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `GloryFitWatch.kt` (baru) | `GloryFitConfig` (tahan 30 dtk, tick 1 dtk, stop ≤ 2 dtk, 30–230 bpm), `GloryFitCommands` (START/STOP/`workoutClock`), `GloryFitParser.parseHeartRate`, `HeldHeartRate` |
| Domain (`:core`) | `SensorConnection.kt`, `SensorUseCases.kt` | `isGloryFitWatch` di `SavedSensor`, `DiscoveredSensor`, `SensorProbeResult.Supported`; `PairSensorUseCase` menyalinnya |
| Data (`:data`) | `SensorRepositoryImpl` | Token `gloryfit` di kolom `services` (seperti `ftms`): tanpa migrasi, backup lama tetap terbaca |
| Platform (`:platform`) | `BleUuids` | `0x55FF` / `0x33F1` / `0x33F2` |
| Platform (`:platform`) | `AndroidSensorProbe` | Layanan GloryFit tanpa HR standar → `Supported(HR, isGloryFitWatch = true)` |
| Platform (`:platform`) | `AndroidSensorConnector` | Notifikasi `33F2` + START; `tickWatch` (FD 44 + HR ditahan); `stopWorkout` di `finally` (NonCancellable + timeout); alamat tidak sah dilewati |
| Presentation (`:feature-sensors`) | `SensorsViewModel`, `SensorsScreen`, strings en/id | Hasil probe dipasangkan dengan flag; subtitle eksperimental |
| Dokumen | 09 §1 (baris baru), D-136, laporan ini | |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Mode olahraga jam | Tersambung saat ride (13:51:08.580 `FD 11 02 01`) | Ride selesai (14:01:44.737 `FD 00 02 01`, dibalas `E5 00 00 52`) | HCI snoop log |
| Koneksi GATT jam | Ride dimulai | 14:01:44.773 `BluetoothGatt: close()` | Logcat |
| Wakelock rekam / foreground service | 13:51:06 | 14:01:44.733 | `dumpsys power`, `dumpsys activity services` = 0 |

## 5. Checklist kode
- [x] Logika protokol di `:core` (Kotlin murni, diuji unit); platform hanya I/O GATT.
- [x] Tanpa `!!`, tanpa magic number (konstanta di `GloryFitConfig`/`GloryFitCommands`), parser memeriksa batas (SEC-IN-03).
- [x] `CancellationException` tidak ditelan; STOP di `NonCancellable` dengan timeout.
- [x] GATT ditutup di `finally`; job tick dibatalkan bersama stream.
- [x] String en/id; tidak ada perubahan skema DB.

## 6. Hasil testing
- Unit test baru:
  - `GloryFitWatchTest` (4 test; paket asli dari rekaman: HR, nilai pemanasan 0, gema, ringkasan, histori, paket pendek, batas 30/230, perintah persis seperti GloryFit, `HeldHeartRate` 30 dtk);
  - `SensorMapperTest` (token `gloryfit`);
  - `SensorsViewModelTest` (jam GloryFit hasil Periksa tersimpan sebagai HR eksperimental).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` → exit 0 (dua kali: fitur + perbaikan alamat).
- Uji perangkat: realme RMX3830, Android 15, **build release lokal** (`install -r`, data tetap, tanpa GitHub Release); HP diam di dalam ruangan, jam di pergelangan.

| Uji | Hasil |
|---|---|
| Periksa | Tersimpan, subtitle "Detak jantung · Jam tangan (eksperimental) · tutup GloryFit sebelum ride", ikon hati |
| Ride ke-1 | **Gagal**: "Sensors unavailable, retrying" tiap 5 dtk karena 4 sensor `SIM:0x` tersimpan → bug alamat diperbaiki (commit `986496c`) |
| Ride ke-2 (13:51:08–14:01:44, 10,5 mnt) | HR tampil di halaman 1 sejak ±13:52 (72, 83, 88, 79 bpm). HCI log: **tanpa putus**, 127 paket HR 67–90 bpm, jeda median 3,0 dtk, maks 28,0 dtk (< tahan 30 dtk); 608 tulis `FD 44` (±1/dtk); START & STOP terkirim |
| Ringkasan | Rata-rata 71 / maks 73 bpm: dihitung dari **detik bergerak** saja (desain `SensorRideMetrics`), di uji ini hanya 1:24 dari lompatan GPS dalam ruangan; bukan bug HR |
| Setelah ride | Wakelock dilepas, 0 service, 0 crash, 0 StrictMode |

## 7. Keamanan
Checklist §D:
1. **Input luar:** paket BLE divalidasi (prefix, panjang, 30–230 bpm), dan paket lain diabaikan.
2. **Komponen ter-export:** tidak ada.
3. **Izin baru:** tidak ada.
4. **Log:** tanpa alamat atau data lokasi. Log baru hanya memuat nama sensor.
5. **File/share:** N/A.
6. **PendingIntent:** N/A.
7. **Jaringan:** tidak ada.
8. **SQL:** tidak ada perubahan skema.
9. **Rahasia:** tidak ada. Protokol tanpa kunci.
10. **Dependency:** tidak ada.
11. **Pesan error:** N/A.
12. **Debug:** tidak ada di release.
13. **Bonding:** tidak ada. Perintah hanya dikirim selama ride.

Clean-room: protokol dipelajari dari rekaman perangkat sendiri.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Spesifikasi menyebut pesan "Putuskan dulu dari aplikasi Aolon". Catatan itu sekarang ada di subtitle sensor tersimpan ("tutup GloryFit sebelum ride"). Belum ada deteksi otomatis bahwa GloryFit sedang memegang jam.
- Perbaikan alamat sensor tidak sah (bug lama) dikerjakan di task ini, karena memblokir uji.

## 9. Risiko & bug yang diketahui
1. **Jeda HR terlama 28 dtk**, mendekati batas tahan 30 dtk. Kalau HR stabil lebih lama, kolom HR bisa kosong sebentar sampai paket berikutnya. Dipantau di T12.5c.
2. **Putus koneksi.** Di uji nRF tanpa `FD 44` koneksi putus di menit 7,5; dengan `FD 44` 10,5 mnt tanpa putus. Kalau terjadi, sambung ulang otomatis lalu START lagi (belum teramati di HP).
3. **Notifikasi `E5 11` setelah STOP** (14:01:45). Jam mungkin memulai pengukuran sendiri. GATT sudah ditutup, dan dampaknya ke baterai jam dipantau di T12.5c.
4. **Bila GloryFit terbuka,** jam tidak bisa disambung dan HR tidak muncul (tanpa crash).
5. Pembaruan firmware atau GloryFit bisa mengubah protokol (label eksperimental).

## 10. Cara menguji (untuk pemilik proyek)
1. Tutup GloryFit.
2. Sensor → **Tampilkan semua perangkat Bluetooth** → Cari → **Periksa** Aolon GTR3.
3. Ride → mulai. HR muncul ±15 dtk kemudian.
4. Selesaikan ride. Jam berhenti mengukur.
