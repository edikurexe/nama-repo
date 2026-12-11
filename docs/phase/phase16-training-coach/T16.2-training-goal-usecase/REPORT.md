---
Phase: phase16-training-coach
Status: done
Depends on: T16.1 (skema DB v11, tabel `training_goals`)
Related: T16.3 (GenerateDailyPlanUseCase akan pakai TrainingGoal)
---

# Feature Report — T16.2: SetTrainingGoalUseCase / GetTrainingGoalUseCase

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.2-training-goal-usecase`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Domain + data layer untuk menyimpan dan membaca objektif latihan aktif per profil aktivitas (§2 PHASE-PLAN Fase 16): `ENDURANCE`, `PERFORMANCE`, `WEIGHT_LOSS`, `EVENT_PREP` (dengan tanggal event). Belum ada UI; task ini murni domain/data, dipakai task berikutnya (T16.3 engine rekomendasi, T16.6 layar Latihan).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `model/TrainingGoals.kt` | `TrainingGoalType` enum, `TrainingGoal` data class (validasi `eventDateEpochMs` wajib hanya untuk `EVENT_PREP`). |
| Domain (`:core`) | `repository/SettingsRepositories.kt` | Interface `TrainingGoalRepository` (`get`, `observe`, `set`) ditambahkan ke file gabungan repo interfaces existing. |
| Domain (`:core`) | `usecase/TrainingGoalUseCases.kt` | `GetTrainingGoalUseCase`, `ObserveTrainingGoalUseCase`, `SetTrainingGoalUseCase` (validasi event date, stempel `updatedAtMs` dari `Clock`). |
| Data (`:data`) | `db/dao/TrainingGoalDao.kt` | DAO baru (ditunda sejak T16.1): `get`, `observe`, `insert`, `update` by `activity_profile_id`. |
| Data (`:data`) | `repository/TrainingGoalRepositoryImpl.kt` | Insert-or-update berdasarkan baris existing (unique index `activity_profile_id`), mapper enum↔string lowercase. |
| Data (`:data`) | `db/RideCompDatabase.kt` | `abstract fun trainingGoalDao()` ditambahkan. |
| DI (`:app`) | `di/DataModule.kt` | Binding Koin `single { trainingGoalDao() }` + `single<TrainingGoalRepository>`. |
| Test fixtures (`:core`) | `testing/FakeRepositories.kt` | `FakeTrainingGoalRepository` in-memory. |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource berat baru (murni DB read/write lewat Room, suspend function, tanpa listener/koneksi berumur panjang).

## 5. Checklist kode
- Arsitektur: `:core` tanpa import Android ✅; logika (validasi event date, stempel waktu) di UseCase, bukan di layer lain ✅; mapper eksplisit entity↔domain di `TrainingGoalRepositoryImpl` ✅.
- Penamaan: `TrainingGoalType` SCREAMING_SNAKE entries, sufiks `…UseCase`/`…Repository`/`…RepositoryImpl`, sufiks satuan `eventDateEpochMs`/`updatedAtMs` ✅.
- Tidak ada `!!`, magic number/string (nilai goal disimpan lowercase via `name.lowercase()`/`valueOf(uppercase())`, bukan literal) ✅. `when`/validasi pakai `require`, bukan exhaustive `when` (tidak ada sealed branching di sini).
- Error: tidak ada catch kosong; `set()` tidak throw tak terduga; validasi `EVENT_PREP` pakai `require`/`requireNotNull` (error dini, bukan data tidak konsisten tersimpan).
- Coroutines: semua fungsi DAO/repo/use case `suspend` atau `Flow`, tidak ada `GlobalScope`/`runBlocking`; dispatcher mengikuti Room (IO internal Room sendiri, dipanggil dari `Dispatchers.IO` oleh caller nanti).
- Data: migrasi tabel sudah ada dari T16.1 (tidak ada perubahan skema di task ini); tidak ada log data pribadi.
- N/A untuk item: wakelock, polling/scan/alarm, LeakCanary/StrictMode spesifik (tidak ada resource Android baru), audit layar kecil (tidak ada UI).

## 6. Hasil testing
- Unit test baru:
  - `TrainingGoalUseCasesTest` (5 test): goal belum ada → null; set+get non-event goal dengan stempel clock; `EVENT_PREP` tanpa `eventDateEpochMs` → `IllegalArgumentException`; `EVENT_PREP` dengan tanggal, replace goal lama; goal terpisah per `activityProfileId`.
- Test lain: tidak ada test migrasi baru (skema tidak berubah, DAO baru tidak butuh migration test terpisah — sudah dicakup `RideCompMigrationTest`/`MigrationSqlTest` T16.1).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: semua ✅ (lihat log di bawah; `koverVerify` lulus tanpa penurunan threshold).
- Coverage `:core`: tidak diukur manual per-task (threshold agregat Kover lulus di `koverVerify`).
- LeakCanary/StrictMode: N/A (tidak ada UI/resource Android untuk diuji).
- Uji perangkat: **tidak dilakukan** — tidak ada perubahan yang terlihat/teruji di device (belum ada UI/ViewModel yang memanggil use case ini; akan diuji end-to-end saat T16.6/layar Latihan).

## 7. Keamanan
- Checklist review manual (§D, 13 poin): tidak ada input dari luar aplikasi (BLE/GPX/intent/jaringan), tidak ada data sensitif baru, tidak ada komponen Android baru, tidak ada secret — seluruh 13 poin N/A/aman untuk diff murni domain+DB lokal ini.
- Android Lint Security: 0 temuan (`./gradlew lint` ✅).
- Secret scan: bersih (tidak ada secret ditambahkan).
- Dependency baru: tidak ada.
- Komponen ter-export/izin baru: tidak ada.
- Risiko keamanan sisa: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada.

## 9. Risiko & bug yang diketahui
- Belum ada UI/ViewModel yang memanggil use case ini — fungsionalitas belum terlihat pengguna sampai T16.6 (sesuai urutan task di PHASE-PLAN §11, bukan bug).

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew :core:test --tests "com.ridecomp.core.usecase.TrainingGoalUseCasesTest"` — verifikasi logic use case.
2. `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` — verifikasi penuh (sudah dijalankan, semua lulus).
3. Review kode: `TrainingGoalUseCases.kt`, `TrainingGoalRepositoryImpl.kt`, `TrainingGoalDao.kt`.
