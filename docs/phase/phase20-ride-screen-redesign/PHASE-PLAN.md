---
phase: 20
nama: "Redesign layar ride + ikon Play pada tab Ride"
status: selesai
dibuat: 2026-12-11
---

# Fase 20 — Redesign layar ride & ikon tab Ride

## 1. Latar belakang
Fase 18 sengaja mengecualikan layar ride (aturan 02-DESIGN §1: tanpa animasi dekoratif, blur, bayangan, gradien; update ≤ 1 Hz). Pemilik kini meminta layar ride dibuat lebih menarik dengan gaya yang sama (palet `RideCompColors` tidak berubah, komponen reusable) serta ikon tab "Ride" di bottom nav diganti ikon Play. Keputusan struktur: D-180 (fase baru kecil, bukan membuka kembali Fase 18).

## 2. Batasan
- Murni restyle presentation: tanpa perubahan logika, ViewModel, use case, atau state.
- Tetap datar: kartu berwarna `surface` dengan sudut membulat, tanpa bayangan/blur/gradien/animasi. Tidak menambah recomposition (satu data field = satu sumber state tetap).
- Tanpa dependency baru. Kontras tema terang/gelap dijaga (ThemeContrastTest).

## 3. Task
- [x] **T20.1** — Redesign layar ride: `DataGrid` jadi kartu bulat dengan jarak (bukan garis pemisah), `DataField` tanpa latar sendiri dan label mengalah pada tag, indikator REC/JEDA jadi pil solid, tombol LAP tonal.
- [x] **T20.2** — Ikon Play pada tab tengah "Ride" di bottom navigation (`ic_play`).

## 4. Acceptance
Layar ride terlihat lebih modern di gelap & terang tanpa regresi performa/crash selama rekaman; `ktlintCheck detekt lint test koverVerify assembleDebug assembleRelease` lulus; uji rekaman nyata di perangkat.
