---
Phase: phase16-training-coach
Status: done
Depends on: T16.3 (GenerateDailyPlanUseCase/DailyPlan), T16.6 (layar Latihan)
Related: D-165
---

# Feature Report — T16.8: Pengingat harian

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.8-pengingat-harian`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Toggle opt-in (default mati) + pemilih jam di layar Latihan. Saat dinyalakan, alarm lokal dijadwalkan
sekali sehari pada jam yang dipilih; saat alarm berbunyi, notifikasi menampilkan ringkasan rencana hari
itu ("Easy ride", "rest day", dsb.) lalu menjadwalkan ulang untuk esok harinya. Tidak ada push/server —
seluruhnya lokal di HP (alarm `AlarmManager` + `NotificationManager`).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `model/TrainingReminderSettings.kt` | Data class `isEnabled`/`hour`/`minute`, validasi rentang jam/menit. |
| Domain (`:core`) | `usecase/TrainingReminderUseCases.kt` | `ObserveTrainingReminderUseCase`, `SetTrainingReminderUseCase`, `RearmTrainingReminderUseCase`, `GetTrainingReminderContentUseCase`. |
| Domain (`:core`) | `source/PlatformSources.kt` | Interface port `TrainingReminderScheduler` (schedule/cancel). |
| Domain (`:core`) | `repository/SettingsRepositories.kt` | `observeTrainingReminder()`, `getTrainingReminder()`, `saveTrainingReminder()` pada `SettingsRepository`. |
| Data (`:data`) | `mapper/SettingsMappers.kt`, `repository/SettingsRepositoryImpls.kt` | Simpan/baca via `SettingEntity` key-value (Room, bukan DataStore) — ikut backup/restore. |
| Platform (`:platform`) | `reminder/AlarmManagerTrainingReminderScheduler.kt` | Implementasi scheduler: `AlarmManager.setAndAllowWhileIdle`, hitung next-occurrence dari `Clock`. |
| Platform (`:platform`) | `reminder/TrainingReminderNotifier.kt` | Channel `training_reminder` (IMPORTANCE_DEFAULT, terpisah dari `ride_recording` yang silent) + build notifikasi. |
| App (`:app`) | `reminder/TrainingReminderReceiver.kt` | `BroadcastReceiver` tidak ter-export, dipicu alarm → ambil `DailyPlan` hari ini, tampilkan notifikasi, re-arm esok hari. |
| App (`:app`) | `RideCompApplication.kt`, `di/PlatformModule.kt`, `di/UseCaseModule.kt`, `AndroidManifest.xml` | Wiring Koin + re-arm saat app start (reboot/update, tanpa `RECEIVE_BOOT_COMPLETED` baru) + deklarasi receiver `exported=false`. |
| Presentation (`:feature-training`) | `ui/TrainingUi.kt` (`ReminderCard`, `ReminderTimePickerDialog`), `viewmodel/TrainingViewModel.kt` (`SetReminder` event) | Kartu toggle + link jam + dialog `TimePicker` Material3. |

## 3. Dependency baru
Tidak ada. Memakai `AlarmManager`/`NotificationManager` platform (tanpa WorkManager) — lihat D-165.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Alarm `AlarmManager` (`com.ridecomp.action.TRAINING_REMINDER`) | Toggle di-ON, atau app start/reboot bila toggle masih ON | Toggle di-OFF; dibatalkan sebelum reschedule saat jam diganti | `adb shell dumpsys alarm` (lihat §6) |

Baris juga ditambahkan ke `09-RELIABILITY-RULES.md` §1 (tabel resource global) sesuai REL-01.

## 5. Checklist kode
Mengikuti `10-FEATURE-CHECKLIST.md` ②: tanpa `!!`, tanpa magic number (jam/menit divalidasi via `require`
dengan konstanta `DEFAULT_HOUR`/`DEFAULT_MINUTE`), `when` exhaustive di `body()` notifier, tidak ada
`GlobalScope`/`runBlocking` (pakai `CoroutineScope(dispatchers.io)` + `goAsync()` di receiver, scope
`SupervisorJob()+default` di Application untuk re-arm satu kali), waktu dari `Clock` yang diinjeksi
(bukan `System.currentTimeMillis()` langsung), penamaan sufiks peran konsisten (`*UseCase`,
`*Scheduler`). N/A: tidak ada perubahan UDF `Effect` baru (reminder cuma update state via Flow).

## 6. Hasil testing
- Unit test baru: `TrainingReminderUseCasesTest.kt` (observe mengikuti repo, set menyimpan+menjadwalkan,
  set dgn `isEnabled=false` membatalkan, rearm hanya menjadwalkan bila masih aktif, get-content null bila
  tanpa profil aktif/tanpa plan hari ini); tambahan kasus di `MappersTest.kt` (round-trip
  `TrainingReminderSettings`) dan `TrainingViewModelTest.kt` (event `SetReminder` diteruskan ke use case,
  state `reminder` ikut `observeReminder`).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ semua lulus (dijalankan ulang saat
  review, tanpa error/warning baru).
- Coverage `:core`: lulus ambang `koverVerify` (tidak turun dari baseline).
- LeakCanary: bersih (log `LeakCanary is running and ready to detect memory leaks`, tanpa laporan leak
  setelah buka layar Latihan, toggle on/off, buka/tutup dialog jam).
- StrictMode: tidak ada violation di logcat selama sesi uji.
- `dumpsys alarm`: toggle ON → `RTC_WAKEUP #.. tag=*walarm*:com.ridecomp.action.TRAINING_REMINDER`
  terjadwal ke next-occurrence jam yang dipilih (`2026-12-11 07:00:00.000`, device waktu saat uji
  2026-12-10 09:0x); toggle OFF → entry alarm hilang dari daftar aktif, hanya tersisa riwayat
  `Reason=alarm_cancelled`.
- Uji perangkat: Android fisik low-end (`0C73C18I221016C7`), build debug via `installDebug`. Alur:
  buka tab Latihan (BottomNav baru T16.5) → kartu "Pengingat harian" tampil dengan deskripsi + "Jam:
  07:00" → toggle ON → alarm terjadwal terverifikasi via `dumpsys` → toggle OFF → alarm batal → tap
  "Jam: 07:00" → dialog `TimePicker` (roda jam 24-format) tampil dan berfungsi, tombol Batal menutup
  tanpa mengubah state. Tidak ada crash/ANR di `logcat` selama pengujian.

## 7. Keamanan
Checklist §D:
1. Input luar baru: tidak ada (toggle/jam dari UI lokal, tervalidasi `require` di model).
2. Komponen manifest baru: ya — `<receiver>` `TrainingReminderReceiver`, `android:exported="false"`,
   intent-filter custom action bernamespace app (`com.ridecomp.action.TRAINING_REMINDER`), tidak
   menerima intent dari luar app (SEC-PLT-01 terpenuhi).
3. Data sensitif baru: tidak — notifikasi hanya berisi jenis hari + durasi (data latihan sendiri, bukan
   lokasi/HR/token), tidak di-log.
4. File dibaca/ditulis/dibagikan: tidak ada.
5. `PendingIntent`: dua dipakai (alarm broadcast, tap-notifikasi buka app) — keduanya
   `FLAG_IMMUTABLE or FLAG_UPDATE_CURRENT` + intent eksplisit (`setPackage`/`getLaunchIntentForPackage`).
6. Request jaringan: tidak ada.
7. SQL di luar `@Query`: tidak ada (reuse `SettingEntity` key-value existing).
8. Rahasia/hardcoded credential: tidak ada.
9. Izin baru: tidak ada izin manifest baru — `POST_NOTIFICATIONS` sudah dideklarasikan & diminta saat
   onboarding (T2.x), direuse apa adanya.
10. Dependency baru: tidak ada.
11. Kebocoran info lewat error: `runCatchingCancellable` di receiver menelan error ke `Logger.warn` (debug
    log saja), tidak menampilkan stack trace ke UI/notifikasi.
12. Fitur debug aktif di release: tidak ada flag debug-only di jalur ini.
13. Menyentuh SMS/kontak darurat/kartu share: tidak.

Android Lint Security: 0 temuan baru (lint lulus, lihat §6). Secret scan: tidak relevan (tidak ada
perubahan kredensial). Komponen ter-export: tidak ada (receiver baru `exported=false`). Risiko sisa:
`setAndAllowWhileIdle` inexact — notifikasi bisa meleset beberapa menit saat Doze (diterima, lihat D-165).

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
**RULE-EXCEPTION:** `AlarmManager.setAndAllowWhileIdle` dipakai untuk alarm pengingat harian, yang
secara literal termasuk larangan BAT-05 (`09-RELIABILITY-RULES.md` §3). Didokumentasikan sebagai
pengecualian eksplisit di BAT-05 (bukan sinkronisasi berkala — satu alarm opt-in per hari, dibatalkan
total saat toggle mati, dijadwalkan ulang sendiri oleh receiver tiap kali berbunyi, bukan
`WorkManager` periodik/`JobScheduler`). Keputusan dicatat di `reports/decisions/phase16-training-coach.md`
(D-165), dipilih pemilik lewat `AskUserQuestion` (AlarmManager vs WorkManager) sebelum implementasi.

## 9. Risiko & bug yang diketahui
Tidak ada bug terbuka. Keterbatasan yang diketahui (bukan bug): alarm inexact bisa telat beberapa menit
saat Doze aktif; tidak ada re-arm via `RECEIVE_BOOT_COMPLETED` (sengaja dihindari supaya tidak menambah
izin baru) — alarm yang hilang karena reboot baru di-reschedule saat app dibuka lagi
(`RearmTrainingReminderUseCase` dipanggil di `RideCompApplication.onCreate`), jadi kalau user tidak
membuka app sampai lewat jam pengingat setelah reboot, satu notifikasi hari itu bisa terlewat.

## 10. Cara menguji (untuk pemilik proyek)
1. Buka tab **Latihan** (perlu objektif aktif, atau kartu reminder tetap tampil independen dari status
   objektif).
2. Nyalakan toggle **Pengingat harian** → cek `adb shell dumpsys alarm | grep TRAINING_REMINDER` ada satu
   alarm `RTC_WAKEUP` terjadwal ke jam default (07:00) hari berikutnya.
3. Tap **Jam: 07:00** → ubah jam di `TimePicker` → **Oke** → cek alarm di `dumpsys` berubah ke jam baru
   (alarm lama otomatis tergantikan, bukan dobel).
4. Matikan toggle → cek alarm hilang dari daftar aktif (`dumpsys alarm`).
5. (Opsional, untuk lihat notifikasi nyata) set jam ke beberapa menit ke depan, tunggu notifikasi
   "Pengingat latihan" muncul dengan ringkasan hari ini, tap → app terbuka.
