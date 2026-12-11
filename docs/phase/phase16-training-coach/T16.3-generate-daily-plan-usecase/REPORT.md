---
Phase: phase16-training-coach
Status: done
Depends on: T16.1 (skema `daily_plans`), T16.2 (`TrainingGoal`/`TrainingGoalRepository`)
Related: T16.4 (ReviewTrainingDayUseCase akan baca `daily_plans`), T16.6 (layar Latihan akan tampilkan plan + petakan `PlanReason` ke teks)
---

# Feature Report — T16.3: GenerateDailyPlanUseCase (engine rekomendasi harian)

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.3-generate-daily-plan-usecase`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Engine keputusan harian (rest/easy/tempo/interval + durasi target) untuk hari ini & besok (preview), per activity profile yang punya objektif aktif (§6 PHASE-PLAN Fase 16). Reuse CTL/ATL/TSB existing (tidak ada rumus beban baru), dipicu dari trigger recompute training load yang sudah ada (ride disimpan/dihapus) — bukan proses terjadwal (BAT-05). Belum ada UI; hasil tersimpan di `daily_plans` untuk dipakai T16.4/T16.6.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `engine/training/DailyPlan.kt` | `TrainingDayType`, `PlanReason` (kunci alasan, storage value), `DailyPlan`, `DailyPlanConfig` (konstanta bernama: rest day terjadwal, ambang taper, faktor pertumbuhan/taper, durasi default, batas min/max), `DailyPlanEngine.decide(...)` (logic murni, testable tanpa DB). |
| Domain (`:core`) | `repository/TrainingRepository.kt` | Interface `DailyPlanRepository` (`get`, `save`) ditambahkan. |
| Domain (`:core`) | `usecase/GenerateDailyPlanUseCase.kt` | Loop semua activity profile dengan goal aktif, hitung rata-rata durasi histori 4 minggu + TSB terakhir, generate+simpan plan hari ini & besok. |
| Domain (`:core`) | `usecase/TrainingUseCases.kt` | `TrainingCalendar.nowMs()` ditambah (reuse clock internal, hindari parameter `Clock` terpisah di use case baru — KT-05 maks 6 parameter); `TrainingLoadStep.afterBatch()` & trigger lain memanggil `generateDailyPlan()` setelah `recompute(...)`. |
| Domain (`:core`) | `usecase/ActivityUseCases.kt` | `DeleteActivityUseCase` memanggil `generateDailyPlan()` setelah `recomputeTraining(...)`. |
| Data (`:data`) | `db/dao/DailyPlanDao.kt` | DAO baru (ditunda sejak T16.1): `get`, `insert`, `update` by `activity_profile_id` + `date_epoch_day`. |
| Data (`:data`) | `repository/DailyPlanRepositoryImpl.kt` | Insert-or-update berdasar baris existing, mapper `LocalDate`↔`epochDay`, enum↔string lowercase, `PlanReason` tidak dikenal → null (tidak dijatuhkan, konsisten pola `ComponentType.OTHER`). |
| Data (`:data`) | `db/RideCompDatabase.kt` | `abstract fun dailyPlanDao()` ditambahkan. |
| DI (`:app`) | `di/DataModule.kt`, `di/UseCaseModule.kt` | Binding Koin DAO/repository + `GenerateDailyPlanUseCase`; constructor `DeleteActivityUseCase`/`TrainingLoadStep` bertambah 1 parameter. |
| Test fixtures (`:core`) | `testing/FakeRepositories.kt` | `FakeDailyPlanRepository`. |
| Test (`:app`) | `di/AppModulesTest.kt` | Fake override `TrainingGoalRepository`/`DailyPlanRepository` ditambah (Koin graph test sempat gagal pakai real `RideCompDatabase` tanpa Android context — diperbaiki). |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource berat baru. `GenerateDailyPlanUseCase` murni DB read/write (suspend), dipanggil dari batch analisis/delete yang sudah ada — tidak menambah proses latar belakang (BAT-05).

## 5. Checklist kode
- Arsitektur: logic keputusan di `DailyPlanEngine` (`:core`, tanpa Android), bukan di use case atau layer lain; mapper eksplisit entity↔domain di `DailyPlanRepositoryImpl`.
- Penamaan: `TrainingDayType`/`PlanReason` SCREAMING_SNAKE entries, `…UseCase`/`…Repository`/`…RepositoryImpl`, sufiks satuan (`targetDurationS`, `generatedAtMs`).
- Tidak ada `!!`, magic number — semua ambang/faktor/default di `DailyPlanConfig` (konstanta bernama, referensi §6/§10.2 di KDoc). `when` untuk `TrainingDayType`/goal exhaustive tanpa `else` kecuali mapping goal→hari yang memang punya fallback eksplisit (ENDURANCE sebagai default, didokumentasikan).
- Error: tidak ada catch kosong; reason tak dikenal dari versi lama/baru tidak menjatuhkan data (`PlanReason?` nullable, `fromStorage` me-return null, bukan crash).
- Coroutines: `GenerateDailyPlanUseCase` suspend, keputusan per-profil dihitung di `Dispatchers.default` (CPU-bound kecil); tidak ada `GlobalScope`/`runBlocking`.
- `LongParameterList` (detekt, maks 6 param/KT-05): `GenerateDailyPlanUseCase` awalnya 7 parameter (termasuk `Clock` terpisah) — diperbaiki dengan menambah `TrainingCalendar.nowMs()` (reuse clock yang sudah diinjeksi ke `TrainingCalendar`) daripada menyuntik `Clock` lagi.
- Data: tidak ada perubahan skema (tabel `daily_plans` sudah ada dari T16.1); tidak ada log data pribadi.
- N/A: wakelock, polling/scan/alarm, LeakCanary/StrictMode (tidak ada resource Android baru), audit layar kecil (tidak ada UI).

## 6. Hasil testing
- Unit test baru:
  - `DailyPlanEngineTest` (9 test): rest day terjadwal menang atas form fresh; form sangat rendah → rest; form moderat → easy; form fresh → tipe hari sesuai goal (performance/weight_loss/endurance); endurance & event-prep menaikkan durasi di atas rata-rata histori; tanpa histori → fallback default; event-prep taper di window 2 minggu meski fresh; event-prep build di luar window; durasi di-clamp ke batas min/max.
  - `GenerateDailyPlanUseCaseTest` (3 test): profil tanpa goal dilewati; profil dengan goal dapat plan hari ini & besok; regenerasi mengganti plan hari yang sama (goal baru → reason baru).
- Test existing yang disesuaikan (constructor param baru): `TrainingUseCasesTest`, `UseCasesTest` (`:core`), `HistoryViewModelsTest` (`:feature-history`), `AppModulesTest` (`:app`, fake `TrainingGoalRepository`/`DailyPlanRepository` ditambah supaya graph Koin tidak jatuh ke `RideCompDatabase` asli saat resolve `GenerateDailyPlanUseCase`).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: semua ✅.
- Coverage `:core`: threshold agregat Kover lulus (`koverVerify`).
- LeakCanary/StrictMode: N/A (tidak ada UI/resource Android).
- Uji perangkat: **tidak dilakukan** — belum ada UI yang menampilkan hasil; akan diuji end-to-end saat T16.6 (termasuk verifikasi plan ter-generate ulang di device fisik setelah ride disimpan/dihapus).

## 7. Keamanan
- Checklist review manual (§D, 13 poin): tidak ada input luar baru, tidak ada data sensitif, tidak ada komponen Android baru — N/A/aman.
- Android Lint Security: 0 temuan.
- Secret scan: bersih.
- Dependency baru: tidak ada.
- Risiko keamanan sisa: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada penyimpangan dari rencana yang disetujui. 3 keputusan implementasi (ambang TSB reuse, rest day terjadwal, durasi histori 4 minggu, preview pakai TSB hari ini) sudah didelegasikan eksplisit di PHASE-PLAN §10 "keputusan terbuka yang diputuskan sendiri" — dicatat sebagai D-155–D-157 di `docs/reports/decisions/phase16-training-coach.md`, bukan RULE-EXCEPTION (tidak menyimpang dari spesifikasi, mengisi ruang kosong yang memang didelegasikan).

## 9. Risiko & bug yang diketahui
- Belum ada UI yang menampilkan `daily_plans` — tidak terlihat pengguna sampai T16.6.
- Preview "besok" pakai TSB hari ini (bukan proyeksi): sesuai keterangan eksplisit "bisa berubah" di PHASE-PLAN §5, bukan bug.
- Jika rider belum ride sama sekali (tidak ada histori), durasi pakai fallback default per tipe hari (30/45/40 menit) — belum divalidasi dengan pengguna nyata, bisa disesuaikan setelah uji lapangan Fase 16 selesai.

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew :core:test --tests "com.ridecomp.core.engine.training.DailyPlanEngineTest" --tests "com.ridecomp.core.usecase.GenerateDailyPlanUseCaseTest"` — verifikasi logic.
2. `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` — verifikasi penuh (sudah dijalankan, semua lulus).
3. Review kode: `DailyPlan.kt` (engine), `GenerateDailyPlanUseCase.kt`, `DailyPlanRepositoryImpl.kt`.
