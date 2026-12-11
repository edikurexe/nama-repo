---
Phase: phase16-training-coach
Status: done
Depends on: T16.6 (GetTrainingDashboardUseCase, ObserveTrainingGoalUseCase)
Related: T16.8 (pengingat akan reuse goal/profil aktif yang sama)
---

# Feature Report — T16.7: Kartu "Latihan hari ini" di Home

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.7-home-training-card`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Home (`feature-ride`) menampilkan kartu "Latihan hari ini" antara status tiles dan tombol MULAI RIDE: jenis hari + durasi target + alasan singkat + link "Lihat detail" yang membuka tab Latihan. Tanpa objektif latihan aktif, kartu diganti ajakan "Atur tujuan latihanmu" (juga membuka tab Latihan). Kartu ini **menggantikan total** `PlanSessionCard` (`ActivePlan`/T7.4b) di Home sesuai keputusan pemilik — satu sumber rekomendasi harian di Home, bukan dua kartu rencana yang tumpang tindih; fitur plan terstruktur T7.4 sendiri tidak dihapus (masih dipakai di PreRide dan layar Latihan).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Presentation (`:feature-ride`) | `viewmodel/HomeViewModel.kt` | `HomeUiState.plan: ActivePlan?` diganti `trainingGoal: TrainingGoal?` + `trainingDashboard: TrainingDashboard?`. `HomeUseCases.observeActivePlan` diganti grup baru `HomeTrainingUseCases` (`ObserveProfileChoiceUseCase`, `ObserveTrainingGoalUseCase`, `GetTrainingDashboardUseCase` — reuse use case T16.6, tanpa logic baru). Observasi profil aktif → goal → dashboard mengikuti pola `TrainingViewModel` (T16.6), tanpa memicu `GenerateDailyPlanUseCase` (generation tetap trigger dari ride save/delete T16.3 atau saat tab Latihan dibuka, D-162). |
| Presentation (`:feature-ride`) | `ui/HomeScreen.kt` | `PlanSessionCard` dihapus, diganti `TrainingTodayCard` (state kosong via `EmptyState` saat `goal == null`, kartu `RideCompCard(tone = CardTone.OK)` saat ada `todayPlan`). Mapping `TrainingDayType`/`PlanReason` → string dibuat ulang sebagai fungsi privat (modul tidak bisa share composable/fungsi privat lintas `feature-training`/`feature-ride`; nilai/wording dibuat identik). `HomeRoute`/`HomeScreen` dapat parameter baru `onOpenTraining`. |
| `app` | `di/RideFeatureModule.kt` | `factory { HomeTrainingUseCases(get(), get(), get()) }` ditambah. |
| `app` | `navigation/RideCompNavHost.kt` | `onOpenTraining = { navController.navigateToTopLevel(TopLevelDestination.TRAINING) }` pada `HomeRoute` di `rideGraph`. |
| Resource | `feature-ride/src/main/res/values{,-in}/strings.xml` | `home_plan_*` (4 key, khusus `PlanSessionCard` lama) dihapus; `home_training_*` baru (label, cta, empty state, mapping day type & reason — wording Indonesia disamakan dengan `feature-training`'s `training_*`). |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource berat baru. N/A untuk tabel §1 09-RELIABILITY-RULES.

## 5. Checklist kode
Lihat `10-FEATURE-CHECKLIST.md` §②. ARCH (`:feature-ride` hanya impor `:core`/`:ui-common`, use case tetap di `:core`) ✅; penamaan (`HomeTrainingUseCases`, `TrainingTodayCard`) ✅; tanpa `!!`/magic number ✅; string dari resource (UI-05) ✅; tanpa catch kosong/`GlobalScope`/`runBlocking` ✅; collect lifecycle-aware (`collectAsStateWithLifecycle` di `HomeRoute`, sudah ada) ✅; tidak ada perubahan skema DB.

## 6. Hasil testing
- Unit test dipindah & ditambah: `HomeViewModelTest.kt` (file baru, dipisah dari `RideViewModelsTest.kt` karena detekt `LargeClass`) — 5 test: update check, recovery, ride sedang berjalan (3 existing), + 2 baru: tanpa goal → `trainingGoal`/`trainingDashboard` null, goal+plan tersimpan → dashboard terisi sesuai `DailyPlan`.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ semua lulus.
- `scripts/check-docs-links.sh` & `scripts/check-status-sync.py`: exit 0.
- LeakCanary / StrictMode: tidak ada temuan (dicek via logcat saat uji perangkat).
- Uji perangkat: device fisik Android (0C73C18I221016C7, layar 720×1600), build debug. Kartu "Latihan hari ini" muncul di Home dengan data goal "Persiapan event" existing di device (alasan "Taper sebelum event"), konsisten dengan tab Latihan; tap "Lihat detail" membuka tab Latihan dengan benar; tidak ada crash/tombstone dari proses app (tombstone lama di device tidak terkait, sudah ada sebelum sesi ini).

## 7. Keamanan
- Checklist §D (11-SECURITY-RULES): tidak ada input eksternal baru. Tidak ada komponen baru, izin baru, log data sensitif, atau secret.
- Android Lint Security: 0 temuan.
- Secret scan: tidak relevan, hook pre-commit tetap aktif.
- Dependency baru: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada penyimpangan dari PHASE-PLAN §4. Keputusan implementer (didelegasikan §10 PHASE-PLAN):
- D-164: kartu `PlanSessionCard` (`ActivePlan`/T7.4b) di Home diganti total oleh kartu dashboard T16.6 baru, bukan ditampilkan berdampingan — menghindari dua kartu "rencana hari ini" dari sumber berbeda di layar yang sama. Fitur `ActivePlan`/T7.4 sendiri tidak dihapus, tetap dipakai di PreRide dan `PlanCard` layar Latihan.
- Mapping `TrainingDayType`/`PlanReason` → string diduplikasi (bukan di-share) antara `feature-training` dan `feature-ride` karena keduanya modul feature yang tidak saling bergantung (arsitektur: feature hanya depend ke `:core`/`:ui-common`); wording dibuat identik secara manual.

## 9. Risiko & bug yang diketahui
Tidak ada bug baru ditemukan. Catatan non-bug: kartu kosong (`EmptyState`, state belum pilih objektif) belum diuji manual di device sesi ini karena profil aktif di device sudah punya goal dari sesi uji T16.6 sebelumnya — sudah dicakup unit test `HomeViewModelTest`.

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew installDebug`, buka app di Home.
2. Dengan objektif latihan aktif: kartu "Latihan hari ini" tampil (jenis hari, durasi, alasan) di atas tombol MULAI RIDE. Tap "Lihat detail" → pindah ke tab Latihan dengan data yang sama.
3. Hapus/reset objektif (tab Latihan → "Ganti tujuan" lalu — belum ada opsi hapus goal, jadi cek lewat profil aktivitas baru tanpa goal) → Home menampilkan ajakan "Atur tujuan latihanmu"; tap membuka tab Latihan.
4. Pastikan tombol MULAI RIDE dan kartu recovery/backup/update tetap berfungsi seperti sebelumnya (regresi).
