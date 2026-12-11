---
Phase: phase16-training-coach
Status: done
Depends on: T16.1 (skema `daily_plans`), T16.3 (`DailyPlan`/`DailyPlanRepository`)
Related: T16.6 (layar Latihan akan panggil use case ini untuk "kartu review" dan memetakan `ReviewInsight` ke teks)
---

# Feature Report — T16.4: ReviewTrainingDayUseCase

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.4-review-training-day-usecase`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Bandingkan rencana harian (`daily_plans`, T16.3) vs ride aktual yang tercatat profil itu pada tanggal yang sama (§5 PHASE-PLAN Fase 16): hasilkan status kepatuhan (`ON_TARGET`/`LIGHTER`/`HEAVIER`) + alasan insight satu-kalimat (kunci, bukan string tampilan). Dihitung on-demand tiap dipanggil (tidak ada tabel baru, tidak ada proses latar belakang) — belum ada UI, hasil dipakai saat T16.6 membangun "kartu review".

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `engine/training/TrainingDayReview.kt` | `ComplianceStatus`, `ReviewInsight` (kunci, UI memetakan teks), `ReviewConfig` (ambang toleransi durasi ±20%, konstanta bernama), `TrainingDayReview` (hasil), `TrainingDayReviewEngine.decide(...)` (logic murni, testable tanpa DB). |
| Domain (`:core`) | `repository/ActivityRepository.kt` | Interface baru `ActivityDayRepository` (satu method `finishedOnDate`) dipisah dari `ActivityRepository` karena sudah kena batas `TooManyFunctions` (20) — bukan ditambahkan ke interface besar itu. |
| Domain (`:core`) | `usecase/TrainingUseCases.kt` | `ReviewTrainingDayUseCase(activities: ActivityDayRepository, dailyPlans: DailyPlanRepository, calendar)`: ambil plan hari itu, ambil ride profil itu pada rentang `[awal hari, awal hari+1)`, jumlahkan `movingS`, delegasikan ke `TrainingDayReviewEngine`. Null kalau tidak ada plan untuk tanggal itu. |
| Data (`:data`) | `db/dao/ActivityDao.kt` | Query baru `getFinishedOnDate(profileId, dayStartMs, dayEndMs)` (status `finished`, `profile_id`, `started_at` dalam rentang). |
| Data (`:data`) | `repository/ActivityDayRepositoryImpl.kt` | Implementasi baru (kelas terpisah dari `ActivityRepositoryImpl`, pola sama seperti `ActivityAnalysisRepositoryImpl`), bungkus `ActivityDao` yang sama. |
| DI (`:app`) | `di/DataModule.kt`, `di/UseCaseModule.kt` | Binding Koin `ActivityDayRepository`/`ActivityDayRepositoryImpl` + `ReviewTrainingDayUseCase`. |
| Test fixtures (`:core`) | `testing/FakeRepositories.kt` | `FakeActivityRepository` juga mengimplementasikan `ActivityDayRepository` (`finishedOnDate` filter in-memory). |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource berat baru. `ReviewTrainingDayUseCase` murni DB read (suspend), dipanggil on-demand (bukan dari trigger analisis/background).

## 5. Checklist kode
- Arsitektur: logic perbandingan di `TrainingDayReviewEngine` (`:core`, tanpa Android), bukan di use case; query tanggal di repository baru, bukan filter in-memory di use case.
- Penamaan: `ComplianceStatus`/`ReviewInsight` enum SCREAMING_SNAKE entries, `…UseCase`/`…Repository`/`…RepositoryImpl`, sufiks satuan (`targetDurationS`, `actualDurationS`).
- Tidak ada `!!`, magic number — ambang toleransi (±20%) di `ReviewConfig` (konstanta bernama, KDoc rujuk §5). `when` exhaustive tanpa `else` untuk cabang compliance.
- Error: tidak ada catch kosong; tidak ada data yang dijatuhkan diam-diam.
- Coroutines: `ReviewTrainingDayUseCase` suspend murni (tidak ada kerja CPU berat yang perlu `Dispatchers.default`); tidak ada `GlobalScope`/`runBlocking`.
- `TooManyFunctions` (detekt, maks 20 method/interface): `ActivityRepository` sudah di batas — method baru dipisah ke `ActivityDayRepository`, bukan menaikkan batas detekt atau memaksakan ke interface lama.
- Data: tidak ada perubahan skema; query baru hanya `SELECT` terindeks (`status`, `profile_id`, `started_at` sudah terindeks dari skema existing).
- N/A: wakelock, polling/scan/alarm, LeakCanary/StrictMode (tidak ada resource Android baru), audit layar kecil (tidak ada UI).

## 6. Hasil testing
- Unit test baru:
  - `TrainingDayReviewEngineTest` (6 test): rest day tanpa ride → on target; ride di hari rest → heavier; tidak ride di hari latihan → lighter (no ride recorded); ride jauh di bawah target → lighter; ride jauh di atas target → heavier; ride dalam toleransi → on target.
  - `ReviewTrainingDayUseCaseTest` (3 test): tidak ada plan → null; ride sesuai target → on target; ride profil lain di hari yang sama diabaikan (filter per `activityProfileId` benar).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: semua ✅.
- Coverage `:core`: threshold agregat Kover lulus (`koverVerify`).
- LeakCanary/StrictMode: N/A (tidak ada UI/resource Android).
- Uji perangkat: **tidak ada UI untuk use case ini**, jadi tidak diuji end-to-end (ditunda sampai T16.6, kartu review di layar Latihan). Sebagai regresi, `app-arm64-v8a-debug.apk` di-install & dijalankan di HP fisik (OPPO, `0C73C18I221016C7`) — app terbuka normal, graph Koin (termasuk binding baru `ActivityDayRepository`/`ReviewTrainingDayUseCase`) resolve tanpa `FATAL`/crash di logcat.

## 7. Keamanan
- Checklist review manual (§D, 13 poin): tidak ada input luar baru, tidak ada data sensitif, tidak ada komponen Android baru — N/A/aman.
- Android Lint Security: 0 temuan.
- Secret scan: bersih.
- Dependency baru: tidak ada.
- Risiko keamanan sisa: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada penyimpangan dari rencana yang disetujui. 3 keputusan implementasi (query ride by profile+date baru alih-alih reuse method existing; review dihitung on-demand tanpa tabel baru; ambang toleransi ±20%) didelegasikan sesuai rencana yang disampaikan ke pemilik sebelum implementasi — dicatat sebagai D-158–D-160 di `docs/reports/decisions/phase16-training-coach.md`.

## 9. Risiko & bug yang diketahui
- Belum ada UI yang memanggil use case ini — tidak terlihat pengguna sampai T16.6.
- Ambang toleransi ±20% belum divalidasi dengan pengguna nyata, bisa disesuaikan setelah uji lapangan Fase 16 selesai.
- Ride lintas tengah malam (mulai sebelum tengah malam, selesai setelahnya) dihitung ke hari `started_at`-nya saja, konsisten dengan `TrainingCalendar`/`DailyPlanEngine` existing (T16.3) yang juga memakai hari mulai, bukan bug baru.

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew :core:test --tests "com.ridecomp.core.engine.training.TrainingDayReviewEngineTest" --tests "com.ridecomp.core.usecase.ReviewTrainingDayUseCaseTest"` — verifikasi logic.
2. `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` — verifikasi penuh (sudah dijalankan, semua lulus).
3. Review kode: `TrainingDayReview.kt` (engine), `ReviewTrainingDayUseCase` (di `TrainingUseCases.kt`), `ActivityDayRepositoryImpl.kt`.
