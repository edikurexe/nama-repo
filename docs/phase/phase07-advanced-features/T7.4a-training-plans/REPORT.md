---
Phase: phase07-advanced-features
Status: done
Depends on: -
Related: T7.4b
---

# Feature Report — T7.4a: Rencana latihan

**Tanggal:** 2026-11-17
**Branch:** `feature/T7.4a-training-plans`
**Status:** Diuji di perangkat, di-merge ke `main` (bagian ride di T7.4b)

## 1. Ringkasan
Tab Latihan kini dibuka dengan kartu **Rencana latihan**. Tiga rencana siap pakai (Base Zona 2 · 4 minggu, Persiapan lomba · 8 minggu, Gran Fondo 100 km · 8 minggu) dan **Buat rencana sendiri** (nama, jumlah minggu, satu minggu berulang; tiap hari Istirahat atau Zona + durasi). Mulai rencana → hari ini = Hari 1 Minggu 1; kartu menampilkan "Hari ini: Zona 2 · Daya tahan · 45 mnt" + cara merasakannya (untuk yang tanpa sensor).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `model/TrainingPlans.kt`, `model/BuiltInPlans.kt`, `TrainingPlanRepository`, `usecase/PlanUseCases.kt` | Model, rencana siap pakai, hari ini, mulai/berhenti, validasi builder |
| Data (`:data`) | `json/PlansJson.kt`, `TrainingPlanRepositoryImpl` | Di tabel `settings` (tanpa migrasi), decode tidak pernah melempar |
| Presentation (`:feature-training`) | `model/PlanText.kt`, `viewmodel/PlanViewModels.kt`, `ui/PlansUi.kt`, `TrainingUi`/`TrainingViewModel` | Kartu, daftar, detail, builder |
| App | `PlanRoutes`, `planGraph`, `TrainingTab`, DI | |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada.

## 5. Checklist kode
- [x] Logika & validasi di `:core`; string en/id dengan plural; tanpa magic number (`TrainingPlanLimits`).

## 6. Hasil testing
- Unit test baru: `PlanUseCasesTest` (4: rencana siap pakai utuh, hari ini bergeser dengan kalender & selesai, daftar + hapus yang diikuti menghentikannya, validasi builder), `PlansJsonTest` (2), `PlanViewModelsTest` (3); `AppModulesTest` VM baru; `TrainingViewModelTest` diperbarui.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL.
- Uji perangkat (realme RMX3830, Bahasa Indonesia): Latihan → kartu rencana → daftar 3 rencana (4 minggu · 15 ride, 8 · 34, 8 · 30) → Base Zona 2 → Mulai → "✓ Kamu sedang mengikuti", Minggu 1 "Hari ini · 1 Zona 2 · Daya tahan · 45 mnt" hijau; builder: Hari 2 → Zona 4 · 90 mnt → Simpan → detail "Rencanaku"; dihapus lagi. Kartu Latihan: "BASE ZONA 2 · MINGGU 1/4 — Hari ini: Zona 2 · Daya tahan · 45 mnt". Crash buffer kosong. Base Zona 2 dibiarkan aktif untuk uji T7.4b.

## 7. Keamanan
Tidak ada jaringan/izin/komponen baru; JSON tersimpan divalidasi saat dibaca (jumlah hari, rentang menit, minggu).

## 8. Penyimpangan
Tidak ada (desain D-94 disetujui pemilik).

## 9. Risiko & bug yang diketahui
- Ride belum ditandai otomatis sebagai "selesai" untuk sesi hari itu (direncanakan di T7.4b).
- Pergantian hari terlihat saat layar dibuka lagi (tidak memperbarui sendiri tepat tengah malam).
