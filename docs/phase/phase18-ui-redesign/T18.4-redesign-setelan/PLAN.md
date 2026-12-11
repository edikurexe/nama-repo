---
task: T18.4
nama: "Redesign Setelan"
fase: 18
status: rencana (tahap ①) — menunggu persetujuan
dibuat: 2026-12-10
branch: feature/T18.4-redesign-setelan
mockup: docs/design/RideComp-Fase18-Mockups.figcraft (frame "4 — Setelan")
---

# T18.4 — Redesign Setelan (tahap ①: rencana)

## 1. Temuan
`SettingsScreen.kt` **sudah** memakai `ListCard`/`ListCardRow` dikelompokkan jadi 2
`SectionCard` (RIDE_SECTIONS, APP_SECTIONS) dengan `ValueTone` (mis. warna warn untuk status
tertentu) — jauh lebih rapi dari dugaan awal rencana Fase 18 ("list polos panjang"). Yang betul2
hilang dibanding mockup: **tidak ada label grup** di atas tiap `ListCard` (pembaca tidak tahu kartu
pertama itu "Ride" dan kedua "Aplikasi" kecuali menghitung urutan baris).

## 2. Perubahan
- Tambah `SectionHeader` "Ride" dan "Aplikasi" (string baru) di atas tiap `SectionCard` — pola
  yang sama persis dipakai di `RecordsUi`/`SegmentsUi`/`Laps` (T18.1/T18.2), konsisten lintas app.
- **Tidak menambah `IconTile` per baris** (mockup punya ikon kategori) — butuh pemetaan ikon per
  17 `SettingsSection` dan verifikasi tiap drawable ada/cocok; dengan sisa waktu sesi, ini
  diprioritaskan sebagai follow-up terpisah (resiko: pilih ikon asal-asalan lebih buruk daripada
  tanpa ikon). Dicatat eksplisit, bukan dilewatkan diam-diam.
- `WarningCard` di atas (battery help) dan footer teks tidak diubah (sudah sesuai pola kartu/card
  system existing).

## 3. Komponen baru
Tidak ada — reuse `SectionHeader` existing.

## 4. Verifikasi (tahap ③)
`ktlintCheck detekt lint test koverVerify assembleDebug`, cek visual layar Setelan di device
(label "Ride"/"Aplikasi" muncul, tidak merusak layout `WarningCard`/footer).
