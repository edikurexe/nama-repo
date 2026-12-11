---
Phase: phase09-trainer-widget
Status: done
Depends on: -
Related: -
---

# Feature Report — T9.1: Smart trainer (FTMS + ERG)

**Tanggal:** 2026-11-17
**Branch:** `feature/T9.1-smart-trainer`
**Status:** Diuji di perangkat (trainer simulasi), di-merge ke `main`

## 1. Ringkasan
Smart trainer modern (BLE **FTMS**: Wahoo KICKR, Tacx, Elite, Zwift Hub, Thinkrider, dll.) bisa dipasangkan di tab Sensor ("Smart trainer (ERG)"). Saat ride, trainer memberi power, cadence, dan kecepatan (sensor milik sepeda tetap diutamakan), dan **ERG** menahan beban di target watt: bilah di layar ride "ERG −10 · 143 W · +10"; sesi rencana dengan FTP → target awal di tengah zona (sesi interval Z4–Z5 mulai di Z2 dengan tombol **Santai** / **Zona N**); tanpa FTP 100 W. Target dilepas saat ride berakhir.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `engine/sensors/SmartTrainer.kt` | `IndoorBikeDataParser`, `FtmsCommands`, `ErgConfig`, `TrainerControl`, `TrainerState` |
| | `SensorFusion` (`SensorReading.Trainer`), `SavedSensor/DiscoveredSensor.isTrainer`, `ObserveTrainerUseCase`, `SetTrainerTargetUseCase` | |
| Data | `SensorRepositoryImpl` (token `ftms`, tanpa migrasi) | |
| Platform | `BleUuids` FTMS, `AndroidBleScanner` (filter FTMS), `GattClient` (indikasi + write dengan respons), `AndroidSensorConnector` (Request Control, Start, Set Target Power), `RecordingService` (target awal, lepas di akhir) | |
| Presentation | `ui/component/TrainerBar.kt`, `RideViewModel` (`trainer`, `ergPresets`, `onTrainer`), `SensorsScreen` (label) | |
| Debug | `SimulatedSensors` "SIM Smart Trainer" (paket FTMS asli, mengikuti target ERG) | |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Koneksi GATT trainer mengikuti aturan sensor yang ada (09 §1: `disconnect()` + `close()` saat koleksi berhenti); penulisan ERG berjalan di job yang dibatalkan bersama stream; `TrainerControl.onLink(false)` di `finally`.

## 5. Checklist kode
- [x] Parser memvalidasi panjang & rentang (SEC-IN-03, STB-09); operasi GATT serial dengan timeout (CONC-03).
- [x] Tanpa magic number (`ErgConfig`, konstanta parser); string en/id.

## 6. Hasil testing
- Unit test baru: `SmartTrainerTest` (6: Indoor Bike Data lengkap, more-data/pendek/absurd, perintah control point, target awal per sesi & tanpa FTP, batas & lepas, fusion trainer vs power meter), `SensorMapperTest` (+1 token `ftms`), `RideViewModelsTest` (+1 tombol Santai/Zona 4 & ERG).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL.
- Uji perangkat (subagent Sonnet, realme RMX3830, trainer & GPS simulasi, FTP 220): scan "SIM Smart Trainer · Smart trainer (ERG) · sinyal kuat" → dipasangkan; ride: bilah "ERG · −10 · 143 W · +10" (65 % × 220), power 3 dtk ±142 W, cadence 83 rpm, kecepatan 26 km/h; +10 ×2 → "163 W", power 3 dtk 157–168 W dalam beberapa detik; −10 → "153 W". Bersih-bersih: ride dibuang, trainer dilupakan, simulasi mati. Crash buffer kosong.
- Temuan UI: label −10/+10 tidak di tengah tombol → diperbaiki (Box tengah).

## 7. Keamanan
Tidak ada izin/jaringan/komponen baru; perintah hanya ke perangkat yang dipasangkan pengguna; data trainer divalidasi seperti sensor lain.

## 8. Penyimpangan
Tidak ada.

## 9. Risiko & bug yang diketahui
- Belum diuji dengan trainer fisik (hanya simulasi melalui parser yang sama); trainer non-FTMS (protokol lama Wahoo/Tacx) tidak didukung.
- Mode resistansi/simulasi tanjakan belum ada.
