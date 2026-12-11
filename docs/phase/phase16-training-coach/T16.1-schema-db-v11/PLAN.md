---
Phase: phase16-training-coach
Status: done
Depends on: -
Related: PHASE-PLAN.md §11 (T16.1)
---

# Rencana — T16.1: Skema DB v11

**Status:** disetujui (rencana fase disetujui pemilik 2026-12-09, lihat `docs/MEMORY.md`; detail teknis migrasi ini adalah pelaksanaan langsung dari PHASE-PLAN §11, tidak ada keputusan baru yang butuh persetujuan terpisah).

## Lingkup
Dua tabel baru (skema v11), tanpa domain/use case (itu T16.2):

1. **`training_goals`** — satu baris per profil aktivitas (index unik `activity_profile_id`): `id, activity_profile_id (FK activity_profiles CASCADE), goal (endurance|performance|weight_loss|event_prep), event_date? (epoch ms), updated_at`.
2. **`daily_plans`** — satu baris per hari per profil (index unik `date_epoch_day, activity_profile_id`): `id, activity_profile_id (FK activity_profiles CASCADE), date_epoch_day, day_type (rest|easy|tempo|interval), target_duration_s, reason?, generated_at`.

Migrasi `MIGRATION_10_11`, pola sama dengan migrasi v8/v9/v10 di `RideCompDatabase.kt` (SQL mentah, dicocokkan ke schema export lewat `MigrationSqlTest`). Tanpa `fallbackToDestructiveMigration`.

## Keputusan teknis kecil (dicatat di sini, bukan DECISIONS.md karena sudah tersirat dari PHASE-PLAN)
- Nilai enum disimpan `snake_case` huruf kecil di kolom TEXT, mengikuti konvensi tabel lain (`activities.status`, `activity_profiles.kind`) — mapping ke enum Kotlin (`:core`) baru dibuat di T16.2 bersama use case, supaya T16.1 murni skema.
- `daily_plans` dapat index tambahan non-unik di `activity_profile_id` saja (selain index unik komposit) karena Room/KSP memperingatkan FK tanpa index langsung bisa full-table-scan saat parent diubah.
- Tidak ada DAO baru di T16.1 — DAO ditambah di T16.2 saat use case butuh query nyata, supaya tidak ada kode tak terpakai.

## Checklist implementasi
- [x] Entity `TrainingGoalEntity`, `DailyPlanEntity` (:data)
- [x] Daftarkan di `@Database` entities, `VERSION = 11`
- [x] `MIGRATION_10_11` + masuk `RideCompMigrations.ALL`
- [x] Nama tabel di `DbNames`
- [x] Unit test SQL (`MigrationSqlTest`) + device migration test (`RideCompMigrationTest`, androidTest — belum dijalankan di device, lihat REPORT §6)
- [x] `docs/core/05-DATA-MODEL.md` §1 ditambah dua tabel baru
