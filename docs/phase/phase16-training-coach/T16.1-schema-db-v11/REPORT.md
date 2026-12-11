---
Phase: phase16-training-coach
Status: done
Depends on: -
Related: PHASE-PLAN.md §11 (T16.1), T16.2 (domain, selanjutnya)
---

# Feature Report — T16.1: Skema DB v11 (objektif & plan harian latihan)

**Tanggal:** 2026-12-09
**Branch:** `feature/T16.1-schema-db-v11`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Menambah dua tabel Room (skema v10→v11, hanya skema, tanpa perilaku pengguna baru di versi ini): `training_goals` (objektif latihan aktif per profil aktivitas) dan `daily_plans` (rencana harian: jenis hari + durasi target, disimpan per tanggal per profil supaya kartu review nanti bisa bandingkan rencana vs aktual walau app ditutup di antaranya). Murni fondasi data untuk T16.2+ (use case) — belum ada DAO, domain model, atau UI.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | — | Tidak disentuh; enum domain (`TrainingGoalType`, `DayType`) ditambahkan di T16.2 bersama use case. |
| Data (`:data`) | `db/entity/TrainingGoalEntity.kt`, `db/entity/DailyPlanEntity.kt` (baru) | Entity Room, kolom `snake_case`, enum disimpan sebagai TEXT lowercase (konvensi existing). |
| Data (`:data`) | `db/DbNames.kt` | Tambah `TABLE_TRAINING_GOALS`, `TABLE_DAILY_PLANS`. |
| Data (`:data`) | `db/RideCompDatabase.kt` | `VERSION = 11`, dua entity didaftarkan, `MIGRATION_10_11` (CREATE TABLE + index), masuk `RideCompMigrations.ALL`. |
| Data (`:data`, test) | `test/.../MigrationSqlTest.kt` | Test baru: SQL migrasi cocok dengan schema export v11. |
| Data (`:data`, androidTest) | `androidTest/.../RideCompMigrationTest.kt` | Test baru (device): insert baris lalu hapus profil → CASCADE menghapus baris `training_goals`/`daily_plans`. Dijalankan di device fisik, lulus (lihat §6). |
| Platform/Presentation | — | Tidak disentuh. |
| Docs | `docs/core/05-DATA-MODEL.md` | Dua subbagian tabel baru ditambah di §1, format sama dengan tabel lain. |

## 3. Dependency baru
Tidak ada. Room sudah ada di version catalog.

## 4. Resource & siklus hidup
Tidak ada resource baru (tidak ada GPS/BLE/wakelock/listener) — murni tabel database, dibaca/ditulis lewat Room seperti tabel lain.

## 5. Checklist kode
Mengacu `10-FEATURE-CHECKLIST.md` ②:
- Arsitektur: entity+migrasi di `:data`, tidak ada logika bisnis di sini (N/A untuk UseCase — itu T16.2). ✅
- Penamaan: kolom snake_case, enum value lowercase konsisten tabel lain, tidak ada magic number. ✅
- Tidak ada `!!`, tidak ada catch kosong, tidak ada coroutine baru (tidak relevan — skema saja). ✅
- Data: migrasi + test migrasi (DATA-02) ✅; cursor `use{}` dipakai di test (pola existing) ✅; tidak ada data sensitif baru ✅.
- Keamanan §D: tidak ada input luar baru, tidak ada komponen manifest, tidak ada data pribadi, tidak ada jaringan/izin baru → N/A untuk semua 13 poin (skema DB internal murni).
- UI: N/A (tidak ada layar di task ini).

## 6. Hasil testing
- Unit test baru: 1 (`migration 10 to 11 matches the exported training goal and daily plan tables` di `MigrationSqlTest`), total suite `:data:test` tetap hijau.
- Device test baru (androidTest): `migrate_10_to_11_adds_training_goal_and_daily_plan_deleted_with_their_profile` di `RideCompMigrationTest`. Dijalankan di device fisik (RMX3830, Android 15) via `./gradlew :data:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ridecomp.data.db.RideCompMigrationTest`: **9/9 test migrasi lulus, 0 failure** (seluruh suite `RideCompMigrationTest`, bukan cuma kasus 10→11).
- `./gradlew ktlintCheck detekt test koverVerify`: ✅ BUILD SUCCESSFUL.
- `./gradlew lint`: ✅ BUILD SUCCESSFUL, tanpa temuan baru.
- KSP sempat memperingatkan FK `daily_plans.activity_profile_id` tanpa index tersendiri → ditambah index non-unik terpisah, re-run bersih.
- Coverage `:core` (`koverVerify`): lulus (task ini tidak menyentuh `:core`).
- LeakCanary / StrictMode / `dumpsys`: tidak relevan.
- Uji perangkat: dilakukan, lulus (lihat di atas).

Ringkasan output verifikasi (`ktlintCheck detekt test koverVerify`):
```
> Task :data:ktlintCheck
> Task :data:detekt
> Task :data:test
> Task :core:koverVerify
...
BUILD SUCCESSFUL in 11s
330 actionable tasks: 15 executed, 315 up-to-date
```
`lint`:
```
> Task :data:lint
> Task :app:lint
BUILD SUCCESSFUL in 35s
376 actionable tasks: 30 executed, 346 up-to-date
```

## 7. Keamanan
- Checklist review manual (§D, 13 poin): semua N/A.
- Android Lint Security: 0 temuan.
- Secret scan: tidak relevan; hook pre-commit jalan otomatis saat commit.
- Dependency baru: tidak ada.
- Komponen ter-export / izin baru: tidak ada.
- Risiko keamanan sisa: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada.

## 9. Risiko & bug yang diketahui
- Tidak ada bug ditemukan selama pengerjaan. Test migrasi device sudah dijalankan dan lulus (lihat §6).

## 10. Cara menguji (untuk pemilik proyek)
1. `git checkout feature/T16.1-schema-db-v11`
2. `./gradlew ktlintCheck detekt test koverVerify lint` — semua harus lulus (sudah diverifikasi, lihat §6).
3. (Perlu device/emulator) `./gradlew :data:connectedDebugAndroidTest --tests "*RideCompMigrationTest*"`.
4. Review `data/schemas/com.ridecomp.data.db.RideCompDatabase/11.json` (auto-generated) cocok dengan deskripsi di `docs/core/05-DATA-MODEL.md`.
