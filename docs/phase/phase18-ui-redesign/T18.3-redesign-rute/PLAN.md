---
task: T18.3
nama: "Redesign Rute"
fase: 18
status: rencana (tahap ①) — menunggu persetujuan
dibuat: 2026-12-10
branch: feature/T18.3-redesign-rute
mockup: docs/design/RideComp-Fase18-Mockups.figcraft (frame "3 — Rute")
---

# T18.3 — Redesign Rute (tahap ①: rencana)

## 1. Lingkup
- `feature-routes/ui/RoutesScreen.kt` (175 baris) — **target utama**: list pakai `ListRow` polos,
  tanpa card, tanpa spacing antar item, tanpa divider. Ini layar paling "monoton" dari ke-4 yang
  diminta pemilik.
- `feature-routes/ui/RouteDetailScreen.kt` (282 baris) — sudah punya peta (`RouteMap`), tombol
  besar, grid info; **restyle minimal** (konsistensi spacing/label section saja).

## 2. Perubahan

### 2.1 `RouteRow` → `RouteCard` (RideCompCard)
Ganti `ListRow` jadi `RideCompCard(onClick=...)` berisi:
- Nama rute (title, bold)
- **Placeholder thumbnail peta** (kotak netral `surfaceAlt`, tinggi ~120dp) — sama alasannya
  seperti track-sketch di T18.1: render peta statis per baris list itu mahal (tile load per-item,
  boros baterai & kuota) dan **di luar lingkup UI-only**; placeholder dulu, peta nyata jadi
  follow-up kalau pemilik mau (butuh keputusan performa: cache thumbnail, dsb).
- Baris `Badge` (komponen T18.1): jarak + elevasi, menggantikan subtitle teks polos.
- `LazyColumn` dapat `contentPadding` + `verticalArrangement = spacedBy(cardGap)` (sekarang tidak
  ada spacing sama sekali antar row — bug kecil kena rapikan sekalian).

### 2.2 `RouteDetailScreen.kt`
Dicek detail saat ②; dari screenshot sesi sebelumnya sudah lumayan baik (peta, tombol "Ride rute
ini", grid Jarak/Tanjakan/File, grafik elevasi). Restyle terbatas: pastikan grid info dibungkus
kartu konsisten dengan pola `StatGrid`/`RideCompCard` yang dipakai di layar lain (cek apakah sudah
begitu; kalau sudah, tidak ada perubahan berarti selain spacing).

## 3. Komponen baru
Tidak ada — reuse `RideCompCard`, `Badge`, `RideCompDimens.cardTrackPlaceholderHeight` (dari T18.1,
nama token generik "track placeholder" dipakai ulang untuk thumbnail peta juga, cukup relevan).

## 4. Pertanyaan terbuka
1. Placeholder thumbnail peta (bukan peta nyata) — disetujui sama seperti keputusan track-sketch
   T18.1 (UI-only, performa)?

## 5. Verifikasi (tahap ③)
`ktlintCheck detekt lint test koverVerify assembleDebug`, cek visual list Rute (3 rute test yang
sudah ada di device dari sesi sebelumnya), cek detail rute tidak regresi.
