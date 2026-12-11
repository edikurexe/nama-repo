---
phase: 18
nama: "Redesign UI — Riwayat, Latihan, Rute, Setelan"
status: aktif
dibuat: 2026-12-10
---

# Fase 18 — Redesign UI (halaman non-ride)

## 1. Latar belakang & batasan

Permintaan pemilik: 4 halaman navigasi utama (Riwayat, Latihan, Rute, Setelan) terasa monoton,
mau dirombak jadi lebih modern. **Layar ride TIDAK termasuk** — tetap tunduk penuh ke
`02-DESIGN.md` §1 (tanpa animasi dekoratif/blur/bayangan berat/gradien, update ≤1 Hz), karena itu
area paling sensitif baterai & performa.

Untuk 4 halaman ini (bukan layar ride), ruang modernisasi lebih longgar tapi tetap tunduk ke:
- **Batasan performa HP low-end** (CLAUDE.md): RAM 2–3 GB, tanpa blur berat, animasi dekoratif
  seperlunya & ringan (durasi pendek, hindari animasi kontinu/looping).
- **DEP-02**: dilarang menambah dependency tanpa izin. Semua komponen baru dibangun dari Compose
  foundation + yang sudah ada di `ui-common` (`Cards.kt`, `ListRow.kt`, `IconTile.kt`,
  `AnalysisCard.kt`, dll) — bukan library desain pihak ketiga.
  **Pengecualian yang perlu persetujuan eksplisit sebelum dipakai:** apakah boleh pakai API
  animasi Compose yang sudah built-in (`animateContentSize`, `Crossfade`, `AnimatedVisibility`,
  shared-element API stabil) — ini bagian dari `androidx.compose.animation` yang kemungkinan
  besar sudah jadi dependency existing (perlu dicek di `08-CODING-RULES.md`/version catalog),
  bukan dependency baru.
- **Design tokens tetap dari `RideCompColors`/`RideCompDimens`/`RideCompTypography` (D-54).**
  Boleh menambah token baru (mis. radius kartu, elevasi varian) tapi didaftarkan di satu tempat
  (`ui-common`), tidak hardcode di masing-masing fitur module (aturan "tanpa magic number").
- **Light/dark theme & kontras tetap dijaga** (`ThemeContrastTest`, T11.10): redesign tidak boleh
  menurunkan rasio kontras yang sudah dikunci test.
- **Preview wajib** (`@ThemePreviews`) untuk tiap screen + state kosong/loading/error (UI-06).
- Tidak mengubah logika/ViewModel/UseCase — murni lapisan presentation (Compose UI), kecuali ada
  state baru yang memang dibutuhkan UI baru (mis. expand/collapse), yang harus tetap di
  `UdfViewModel`.

## 2. Arah visual (diusulkan, perlu konfirmasi pemilik di tiap task ①)

Karena pemilihan "rombak total layout" sudah dikonfirmasi, arah yang diusulkan:
1. **Card-based layout** menggantikan list polos: tiap item (ride, segmen, rute, grup setelan)
   jadi kartu dengan `surface`/`surfaceRaised`, radius konsisten, sedikit elevasi (shadow tipis,
   bukan Material heavy shadow).
2. **Hierarki tipografi lebih tegas**: judul besar di top app bar tiap halaman (sudah ada sebagian,
   diperkuat & diseragamkan lintas 4 halaman lewat satu komponen header baru di `ui-common`).
3. **Micro-interaction ringan**: `animateContentSize` saat expand/collapse, crossfade saat ganti
   tab (Riwayat: Aktivitas/Rekor/Segmen), tanpa animasi looping/berkelanjutan.
4. **Ikon & warna status lebih hidup** di kartu ride (badge jenis aktivitas, badge PR, dsb.)
   menggunakan token warna zona/aksen yang sudah ada — bukan warna baru di luar sistem.
5. **Empty/loading state digambar ulang** biar konsisten dengan arah baru (ilustrasi garis simple
   yang sudah ada di `StateViews.kt`, direstyle bukan diganti asetnya kalau tidak perlu aset baru).
6. **Konsistensi lintas 4 halaman**: komponen kartu/header/list-row baru dipakai bersama via
   `ui-common` (bukan diduplikasi tiap feature module) — supaya hasilnya terasa 1 sistem, bukan
   4 gaya berbeda.

Detail per halaman (layout final tetap diputuskan/disetujui saat task ①-nya masing-masing,
idealnya dengan mockup/sketsa sebelum coding):

### 2.1 T18.1 — Riwayat (`feature-history`)
- `HistoryScreen.kt` (list aktivitas), `ActivityDetailScreen.kt`.
- Ide: kartu ride dengan mini-track sketch (`TrackSketch.kt` sudah ada) + badge PR, tab
  Aktivitas/Rekor/Segmen jadi segmented control modern, grafik detail pakai `LineChart.kt`
  existing dengan styling diperbarui.

### 2.2 T18.2 — Latihan (`feature-training`)
- `TrainingUi.kt`, `RecordsUi.kt`, `PlansUi.kt`, `RideResultsUi.kt`.
- Ide: ringkasan Fitness/Fatigue/Form jadi kartu hero di atas (pakai `TrendChart.kt`), distribusi
  zona pakai `ZoneBars.kt` dengan styling baru, rencana latihan jadi kartu timeline harian.

### 2.3 T18.3 — Rute (`feature-routes`)
- `RoutesScreen.kt`, `RouteDetailScreen.kt`.
- Ide: kartu rute dengan thumbnail peta (`RouteSnapshot.kt`/`RouteMap.kt` existing) + badge
  jarak/elevasi, detail rute reorganisasi info (peta lebih besar, profil elevasi `GradeProfile.kt`
  distyle ulang).

### 2.4 T18.4 — Setelan (`feature-settings`)
- `SettingsScreen.kt` + sub-layar (`ProfileScreen.kt`, `RideSettingsScreen.kt`, dll.).
- Ide: grup pengaturan jadi kartu bersekat jelas (bukan list polos panjang), ikon kategori lebih
  menonjol (`IconTile.kt` existing), highlight status (mis. "Backup 48 hari lalu" jadi badge warna
  `warn`).

## 3. Urutan & alur kerja

Satu halaman = satu task = satu branch, sesuai aturan CLAUDE.md:

| Task | Branch | Scope |
|---|---|---|
| T18.1 | `feature/T18.1-redesign-riwayat` | Riwayat (list + detail aktivitas) |
| T18.2 | `feature/T18.2-redesign-latihan` | Latihan (fitness, rekor, segmen, rencana) |
| T18.3 | `feature/T18.3-redesign-rute` | Rute (list + detail) |
| T18.4 | `feature/T18.4-redesign-setelan` | Setelan (halaman utama + sub-layar utama) |

Tiap task mengikuti `10-FEATURE-CHECKLIST.md` penuh: ① Rencana detail (mockup/deskripsi
layout konkret per screen, komponen `ui-common` baru yang diusulkan) → persetujuan pemilik →
② implementasi + Preview semua state → ③ verifikasi (`ktlintCheck detekt lint test koverVerify`,
`ThemeContrastTest`, uji perangkat low-end, screenshot sebelum/sesudah) → ④ Feature Report.

**Komponen `ui-common` baru** (kalau muncul kebutuhan di T18.1, misal header halaman seragam atau
varian kartu baru) didesain supaya langsung reusable untuk T18.2–T18.4, dicatat di laporan T18.1
dan di-reuse (bukan dibuat ulang) di task-task berikutnya.

## 4. Keputusan (2026-12-10)

1. **Fase 18 jalan duluan**, mendahului Fase 17 (T17.3 tetap tercatat tertunda, lihat
   `docs/MEMORY.md`).
2. **Mockup dulu, dibuat di Figcraft** (`docs/design/RideComp-Fase18-Mockups.figcraft`, 1 frame
   mobile per halaman: Riwayat, Latihan, Rute, Setelan) sebelum coding tiap task.
3. **Palet warna TIDAK berubah** — tetap persis token `RideCompColors`/`02-DESIGN.md` §4.1
   (bg/surface/accent/ok/warn/danger/track/zona, dst). Redesign murni di komponen & layout:
   bentuk kartu, spacing, hierarki tipografi, susunan info, micro-interaction ringan — bukan
   skema warna baru.
4. Ikon kategori & badge: pakai set ikon yang sudah ada di `ui-common`/Material Symbols yang
   sudah disalin sebagai vector drawable (sesuai 08-CODING-RULES §Ikon) — tidak menambah aset
   ikon baru kecuali task tertentu benar-benar butuh dan disetujui saat rencana ①-nya.
5. Rilis: diputuskan belakangan per task (bisa digabung jadi satu rilis setelah T18.1–T18.4
   selesai, atau menyusul keputusan pemilik saat T18.4 kelar) — tidak memblokir mulai coding.

## 5. Mockup acuan

`docs/design/RideComp-Fase18-Mockups.figcraft` — dibuat 2026-12-10, mockup kasar awal
(placeholder untuk map/chart/track sketch) sebagai acuan arah layout, direview ✅ oleh pemilik
dengan catatan "palet warna tetap sama, hanya desain & komponen yang diperbarui". Tiap task
T18.x merujuk frame yang sesuai di file ini saat menulis rencana ①-nya, dan boleh diperhalus
lagi (mockup bukan final, detail bisa berubah saat implementasi Compose).

## 5. Status

- [x] T18.1 — Redesign Riwayat (diterima 2026-12-10 — [REPORT](T18.1-redesign-riwayat/REPORT.md))
- [x] T18.2 — Redesign Latihan (diterima 2026-12-10 — [REPORT](T18.2-redesign-latihan/REPORT.md); `PlansUi.kt` ditunda, lihat REPORT §8)
- [x] T18.3 — Redesign Rute (diterima 2026-12-10 — [REPORT](T18.3-redesign-rute/REPORT.md))
- [x] T18.4 — Redesign Setelan (diterima 2026-12-11, revisi ke-6 — [REPORT](T18.4-redesign-setelan/REPORT.md))

**Fase 18 selesai (4/4) 2026-12-11.**

Fase 17 (Live Update Notification) ditunda sementara (T17.3 di-skip) —
perlu konfirmasi pemilik: Fase 18 ini jalan sekarang menggantikan fase aktif, atau antre setelah
Fase 17 ditutup (CLAUDE.md §3: "satu fase per sesi").
