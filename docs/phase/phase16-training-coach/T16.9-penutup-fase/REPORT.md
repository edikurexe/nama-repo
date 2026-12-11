---
Phase: phase16-training-coach
Status: done
Depends on: T16.1–T16.8, T16.10, T16.11
Related: D-171
---

# Feature Report — T16.9: Penutup fase

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.9-penutup-fase`
**Status:** Diterima — pemilik memutuskan menutup fase tanpa screenshot (D-171)

## 1. Ringkasan
Penutup dokumentasi Fase 16 (coach latihan): menambahkan spesifikasi §10.4 di `12-FEATURE-SPECS.md` (objektif, rencana harian, review, pengingat), mendokumentasikan kunci `settings` pengingat di `05-DATA-MODEL.md`, menyinkronkan checklist `PHASE-PLAN.md`/`STATUS.md` (T16.6, T16.8, T16.9 ditandai, T16.10/T16.11 dicatat sebagai task tambahan di luar breakdown awal), dan memperbarui `MEMORY.md`/`06-ROADMAP.md`. **Tidak ada perubahan kode** — task ini murni dokumentasi.

Satu item di deskripsi T16.9 — screenshot semua layar baru (gelap+terang, 320 dp) — tidak bisa dibuat di sesi ini (perlu perangkat fisik/emulator). Pemilik diberi tahu dan memutuskan menutup fase tanpa item itu (D-171), bukan menundanya dengan task terjadwal.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | - | Tidak ada perubahan kode |
| Data (`:data`) | - | Tidak ada perubahan kode |
| Platform (`:platform`) | - | Tidak ada perubahan kode |
| Presentation (`:feature-*`) | - | Tidak ada perubahan kode |
| Docs | `12-FEATURE-SPECS.md`, `05-DATA-MODEL.md`, `phase16-training-coach/{PHASE-PLAN,STATUS}.md`, `MEMORY.md`, `06-ROADMAP.md` | Spesifikasi §10.4 baru; checklist disinkronkan ke kondisi aktual repo (T16.8 sudah merge PR #13, T16.6 sudah ada Report, T16.10/T16.11 dicatat) |

## 3. Dependency baru
Tidak ada. Dicek `git diff` `gradle/libs.versions.toml` sejak awal Fase 16 (commit `fecae93~1`) sampai `main` saat ini — tanpa perubahan. `dependencyCheckAggregate` dilewati sesuai syarat PHASE-PLAN §11 ("bila ada dependency baru").

## 4. Resource & siklus hidup
Tidak relevan (task dokumentasi, tanpa resource baru).

## 5. Checklist kode
Tidak relevan — tidak ada kode diubah.

## 6. Hasil testing
- `scripts/check-docs-links.sh`: ✅ lulus ("docs links OK")
- `scripts/check-status-sync.py`: ✅ lulus ("status sync OK")
- Tidak ada test otomatis lain (tidak ada kode berubah).

## 7. Keamanan
Tidak relevan — dokumentasi saja, tanpa dependency/kode/izin baru.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Screenshot layar baru (bagian dari deskripsi T16.9 di PHASE-PLAN §11) **tidak dibuat** — disetujui pemilik secara eksplisit (D-171, "sudah cukup sudahi fase 16"), dicatat sebagai keputusan, bukan dilewati diam-diam.

## 9. Risiko & bug yang diketahui
- Tidak ada dokumentasi visual (screenshot) resmi untuk layar baru Fase 16 (Home kartu latihan, layar Latihan baru, BottomNav FAB) — kalau dibutuhkan nanti (mis. rilis notes, galeri), harus diambil terpisah di luar alur fase ini.
- T16.10 dan T16.11 sudah punya Report dan sudah merge ke `main` sebelum sesi ini (ditemukan via `gh pr list`), tapi belum tercentang di `PHASE-PLAN.md`/`STATUS.md` sebelumnya — sudah disinkronkan di task ini.

## 10. Cara menguji (untuk pemilik proyek)
1. `bash scripts/check-docs-links.sh && python3 scripts/check-status-sync.py` — keduanya harus exit 0 (sudah diverifikasi).
2. Baca ulang `docs/core/12-FEATURE-SPECS.md` §10.4 dan `docs/core/05-DATA-MODEL.md` (bagian `daily_plans`) — cek konsisten dengan perilaku aplikasi di HP.
