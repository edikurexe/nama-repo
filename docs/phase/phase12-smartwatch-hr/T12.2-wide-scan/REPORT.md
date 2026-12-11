---
Phase: phase12-smartwatch-hr
Status: done
Depends on: T12.1
Related: T12.3
---

# Feature Report — T12.2: Pemindaian luas "Tampilkan semua perangkat Bluetooth"

**Tanggal:** 2026-11-21
**Branch:** `feature/T12.2-wide-scan`
**Status:** Selesai (diuji di HP dengan Aolon GTR 3 milik pemilik)

## 1. Ringkasan
Layar Sensor punya sakelar **Tampilkan semua perangkat Bluetooth** (default mati). Kalau dinyalakan, pindai berjalan tanpa filter layanan, tetap 15 dtk. Yang ditampilkan hanya perangkat bernama dengan sinyal ≥ −90 dBm, dan perangkat tanpa nama hanya bila sangat dekat (≥ −60 dBm). Perangkat yang belum diketahui jenisnya bertanda "Belum diperiksa" dengan tombol **Periksa**: RideComp menyambung sebentar, membaca daftar layanannya, lalu selalu memutus. Bila ada layanan HR/CSC/CP/FTMS, perangkat langsung disimpan sebagai sensor biasa. Bila tidak ada, muncul "… tidak membagikan detak jantung atau data sepeda …". Bila tidak terjangkau, muncul pesan "tidak bisa dihubungi".

Hasil dengan Aolon GTR 3: jam muncul sebagai `Aolon GTR3(ID-A05B)`, dan Periksa menunjukkan tidak ada Heart Rate Service. Ini kasus B di T12.1.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `SensorConnection.kt` | `BleScanner.scan(timeoutMs, isWide)`, `isWideScanCandidate` + `BleConfig.WIDE_SCAN_MIN_RSSI_DBM` (−90) / `WIDE_SCAN_NAMELESS_MIN_RSSI_DBM` (−60), `SensorProbe` + `SensorProbeResult` (Supported / NoSupportedService / Unreachable) |
| Domain (`:core`) | `SensorUseCases.kt` | `ScanSensorsUseCase(isWide)`, `ProbeSensorUseCase` baru |
| Platform (`:platform`) | `AndroidBleScanner` | Tanpa `ScanFilter` saat pindai luas, hasil disaring `isWideScanCandidate` |
| Platform (`:platform`) | `AndroidSensorProbe` (baru) | `GattClient` connect → discover → cek layanan → `close()` di `finally` |
| Presentation (`:feature-sensors`) | `SensorsViewModel`, `SensorsScreen` | Event `WideScan`, state `isWideScan` / `probingAddress` / `probeFailure`; pindai dihentikan sebelum Periksa; sakelar mengulang pindai yang sedang berjalan; `stopScan` langsung mengakhiri status pindai, dan penyelesaian pindai lama yang dibatalkan diabaikan. `WideScanSwitch`, `FoundSensorCard` (Pasangkan / Periksa / Memeriksa…), banner hasil pemeriksaan, 8 string en/id |
| App | `PlatformModule`, `UseCaseModule`, `SensorsFeatureModule`, debug `SimulatedSensors` | Koin + scanner simulasi meneruskan `isWide` |
| Test fixtures | `FakeBleScanner(wideResults, isEndless)`, `FakeSensorProbe` | |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Scan BLE tanpa filter | Cari sensor (sakelar menyala) | Timeout 15 dtk, Hentikan, Periksa (dihentikan dulu), ON_STOP | `dumpsys bluetooth_manager`: LE scans 9/9 started/stopped, tiap pindai ±15.006 ms |
| Koneksi GATT pemeriksaan | Tombol Periksa | Setelah discover services (`finally`) | Logcat `BluetoothGatt: close()` lalu `GATT_Disconnect`, 1 dtk kemudian `Disconnected … GATT_CONN_TERMINATE_LOCAL_HOST` |
| Foreground service, wakelock, GPS | — | — | `dumpsys activity services` 0, `dumpsys power` tanpa RideComp |

Baris baru di tabel 09 §1. BAT-04 diberi pengecualian untuk pindai luas (D-134).

## 5. Checklist kode
- [x] Clean Architecture: antarmuka di `:core`, implementasi di `:platform`, ViewModel hanya memanggil UseCase.
- [x] Tanpa `!!`, tanpa magic number (ambang RSSI di `BleConfig`), `when` exhaustive untuk `SensorProbeResult`.
- [x] `CancellationException` tidak ditelan (diabaikan hanya di `onCompletion`, status diakhiri di `stopScan`).
- [x] Callback BLE lewat `callbackFlow` + `awaitClose { stopScan }`; GATT ditutup di `finally`.
- [x] Screen stateless, string di `strings.xml` (en/id), komponen dari `:ui-common` (`ListCard`, `SwitchRow`, `AlertBanner`).

## 6. Hasil testing
- Unit test baru:
  - `SensorWideScanTest`: perangkat bernama dalam jangkauan dan tanpa nama yang dekat ikut terdaftar.
  - `SensorsViewModelTest`, "show all devices finds watches…": jam dengan HR diperiksa lalu disimpan; jam tanpa HR memunculkan pesan.
  - `SensorsViewModelTest`, "switching to all devices during a scan restarts it, stopping ends it".
  - `AppModulesTest` mengikat `SensorProbe`.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` → exit 0 (2026-11-21).
- Crash: 0 (`FATAL EXCEPTION` tidak ada di logcat sesi).
- Uji perangkat: realme RMX3830, Android 15, **build release lokal** 0.9.3 dipasang di atas yang lama (`install -r`, data tetap, tanpa GitHub Release).

| Uji | Hasil |
|---|---|
| Pindai biasa, jam menyala | 0 hasil, pesan "Tidak ada sensor baru…" (jam tidak mengiklankan `0x180D`) |
| Pindai luas, versi awal tanpa saringan | Iklan mentah terlalu banyak (94–127 per pindai) → saringan nama/RSSI ditambahkan |
| Pindai luas dengan saringan, Bluetooth jam aktif & GloryFit ditutup | `Aolon GTR3(ID-A05B)` · "Belum diperiksa · sinyal kuat" · tombol Periksa; daftar tidak kosong sehingga pesan "tidak ada" tidak tampil (benar) |
| Periksa | Tersambung, 3 layanan dibaca dalam ±0,6 dtk, `close()`; pesan "Aolon GTR3(ID-A05B) tidak membagikan detak jantung …"; tidak disimpan |
| Sensor tersimpan tetap ada | 4 sensor tersimpan tidak berubah |

Catatan: perbaikan terakhir untuk status pindai saat sakelar diubah di tengah pindai (commit `4f09819`) diverifikasi dengan unit test. Build di HP belum memuatnya; perbaikan itu akan ikut di build berikutnya.

## 7. Keamanan
- Checklist §D:
  1. Input luar: nama dan UUID dari iklan BLE hanya ditampilkan atau dibandingkan, tidak dieksekusi atau disimpan sebelum pengguna menekan Periksa.
  2. Tidak ada komponen ter-export baru.
  3. Tidak ada izin baru (Nearby devices yang sudah ada, tetap `neverForLocation`).
  4. Tidak ada data sensitif atau log alamat BLE di release.
  5. Tidak ada file atau share baru.
  6. Tidak ada PendingIntent.
  7. Tidak ada jaringan.
  8. Tidak ada SQL baru.
  9. Tidak ada rahasia.
  10. Tidak ada dependency baru.
  11. Pesan error tanpa detail teknis.
  12. Tidak ada fitur debug di release.
  13. Tidak ada bonding: Periksa hanya koneksi GATT sementara, tanpa pairing sistem.
- Lint Security: 0 temuan. Secret scan: hook pre-commit.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- BAT-04 ("scan selalu dengan filter UUID") dilonggarkan untuk pindai luas: opsional, default mati, tetap bertimeout. Dokumen 09 diperbarui (D-134).
- Spesifikasi menyebut "simpan sebagai sensor HR". Implementasi menyimpan semua jenis yang ditemukan (HR/CSC/CP/FTMS), supaya sensor sepeda yang tidak mengiklankan layanannya juga bisa dipakai.

## 9. Risiko & bug yang diketahui
1. Jam tangan sering tidak mengiklankan diri selama aplikasi bawaannya (mis. GloryFit) memegang koneksi. Panduan untuk ini masuk T12.3.
2. Saringan −90/−60 dBm bisa menyembunyikan sensor tanpa nama yang jauh. Pindai biasa tetap menemukan sensor standar.
3. Sakelar tidak diingat setelah layar ditutup (sengaja, default mati).

## 10. Cara menguji (untuk pemilik proyek)
1. Sensor → nyalakan **Tampilkan semua perangkat Bluetooth** → Cari sensor (Bluetooth jam aktif, aplikasi bawaan jam ditutup).
2. Jam muncul "Belum diperiksa" → **Periksa**.
3. Jam dengan berbagi HR → tersimpan sebagai sensor HR. Jam tanpa HR → pesan "tidak membagikan detak jantung".
