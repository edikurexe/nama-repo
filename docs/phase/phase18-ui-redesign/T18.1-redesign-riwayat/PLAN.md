---
task: T18.1
nama: "Redesign Riwayat"
fase: 18
status: rencana (tahap ①) — menunggu persetujuan
dibuat: 2026-12-10
branch: feature/T18.1-redesign-riwayat
mockup: docs/design/RideComp-Fase18-Mockups.figcraft (frame "1 — Riwayat")
---

# T18.1 — Redesign Riwayat (tahap ①: rencana)

## 1. Lingkup

File yang disentuh (presentation layer saja, `feature-history`):
- `ui/HistoryScreen.kt` — tab Aktivitas (list ride) + `MonthCard`, `ActivityCard`, `EmptyHistory`.
- `ui/ActivityDetailScreen.kt` — detail satu ride (1112 baris: ringkasan, grafik, lap, tombol).

**Tidak disentuh:** `HistoryViewModel`, `HistoryUiState`, `HistoryUiEvent`, use case, repository.
Kalau ternyata butuh state UI baru (mis. expand/collapse kartu), ditambahkan di `HistoryUiState`
lewat `UdfViewModel` yang sudah ada — dicatat eksplisit di laporan, bukan logika baru di Composable.

## 2. Perubahan per bagian

### 2.1 `MonthCard` → tetap `RideCompCard`, isi diperkuat
- Sekarang: 3 kolom rata (Bulan ini / Ride / Tanjakan) dalam satu `Row` datar.
- Baru: judul kecil "RINGKASAN BULAN INI" di atas (konsisten dengan pola label kapital yang
  sudah dipakai `MonthStat`), lalu 3 blok dengan hierarki nilai lebih besar (pakai
  `RideCompTheme.typography.statValue` yang sudah ada, ukuran dinaikkan lewat `RideCompDimens`
  token baru `statValueLarge` kalau diperlukan — didaftarkan terpusat, bukan hardcode sp).
- Tidak menambah warna baru; cuma re-layout + spacing (`RideCompDimens.blockGap` antar baris).

### 2.2 `ActivityCard` → rombak dari list-row polos jadi kartu modern
Sesuai mockup, ditambahkan:
1. **Mini track sketch** di dalam kartu, di atas baris stats — pakai `TrackSketch.kt` yang
   **sudah ada** di `ui-common` (dipakai di tempat lain?, cek saat implementasi; kalau belum ada
   varian ukuran kecil, tambah parameter `height` pada composable yang ada, bukan file baru).
   Perlu data polyline ride — ambil dari `ride` kalau sudah tersedia di model `Activity`/state;
   kalau belum ada di `HistoryUiState.rides`, **item baru dicatat sebagai pertanyaan** di §4,
   bukan ditambah sendiri ke ViewModel tanpa diskusi (karena itu menyentuh use case/query, di luar
   lingkup "UI-only").
2. **Badge status** di pojok kanan atas kartu menggantikan teks kecil "Diupload ke Strava": badge
   bentuk pill warna `ok` (konsisten token), hanya styling berubah dari `Text` polos jadi
   komponen `Badge` baru di `ui-common` (reusable untuk T18.2 badge PR, T18.3 badge jarak/elevasi).
3. Spacing dalam kartu dirapikan: judul+badge sejajar atas, waktu relatif di bawahnya, sketch,
   baris stat — pakai `Arrangement.spacedBy(RideCompDimens.cardGap)` konsisten.
4. Radius & elevasi kartu: pastikan konsisten dengan token card existing (`RideCompCard` sudah
   punya radius bawaan — **tidak** membuat ulang, hanya pastikan dipakai di mana-mana).

### 2.3 `EmptyHistory` — restyle ringan
Tetap struktur yang sama (ilustrasi + judul + body + tombol + link restore); perbarui spacing &
ukuran ilustrasi mengikuti arah baru (lebih "lega", bukan padat), tanpa mengganti aset ilustrasi
(SVG `ic_empty_bike` yang ada tetap dipakai sesuai keputusan §4 poin ikon).

### 2.4 Tab segmented (`SegmentedTabs`)
Komponen sudah ada dan dipakai. Opsi: perhalus visual chip (radius, padding) di `ui-common`
`SegmentedTabs` — perubahan ini otomatis ikut dipakai Rekor/Segmen juga (positif, konsisten).

### 2.5 `ActivityDetailScreen.kt`
File besar (1112 baris) — di rencana ① ini baru level tinggi, detail ditulis ulang begini saat
mulai coding (biar tidak basi kalau ada perubahan kecil):
- Header ringkasan ride: kartu hero (nama, tanggal, badge ekspor) menggantikan teks polos.
- Grid statistik (jarak, waktu, avg/max speed, HR, power, dll.): tetap `DataGrid`/`DataField`
  existing, styling card-wrap diperbarui.
- Grafik (speed/HR/cadence/power/elevasi vs jarak): tetap `LineChart.kt`, dibungkus kartu dengan
  judul & legend yang lebih jelas.
- Lap table: dibuat jadi daftar kartu lap ringkas, bukan tabel padat (match arah card-based).
- Tombol aksi (export/hapus): tetap `BigButton`/ikon existing, cuma grouping visual diperjelas
  (mis. dipisah dalam satu kartu "Aksi").

## 3. Komponen `ui-common` baru (reusable untuk T18.2–T18.4)

| Komponen | Fungsi | File |
|---|---|---|
| `Badge` | Pill kecil (teks + warna token), dipakai utk status ekspor, PR, jarak/elevasi | `ui-common/.../Badge.kt` (baru) |
| `SectionLabel` | Label kapital kecil "RINGKASAN BULAN INI" dsb, dipakai di banyak kartu | bisa gabung ke `Cards.kt` atau file baru `SectionLabel.kt` |

Tidak menambah dependency apa pun — murni Composable dari `RideCompTheme` + foundation layout.

## 4. Pertanyaan terbuka (perlu dijawab sebelum ②)

1. **Mini track sketch butuh data polyline per ride di list** — apakah `HistoryUiState.rides`
   (tipe `Activity`) sudah membawa titik GPS/polyline, atau perlu query tambahan (menyentuh
   ViewModel/use case, di luar "UI-only")? Kalau belum ada, dua opsi: (a) skip sketch di versi
   T18.1 ini, tambahkan placeholder visual netral; (b) buka scope kecil non-UI untuk menambahkan
   field polyline ringkas ke state (butuh persetujuan tambahan karena menyentuh lapisan lain).
2. Animasi expand/collapse di detail (kalau ada bagian yang di-collapse) — perlu state baru di
   `HistoryUiState` atau cukup state lokal `remember` di Composable (tidak persist)? Default:
   lokal `remember` (tidak expose ke ViewModel) kecuali ada kebutuhan persist antar navigasi.
3. Preview (`@ThemePreviews`) wajib menutupi: kosong, 1 ride, banyak ride (list panjang + load
   more), ride dengan/tanpa badge ekspor, ride dengan nama sangat panjang (truncation) — disetujui
   cakupan ini?

## 5. Verifikasi (tahap ③, dicatat di sini agar tidak lupa)

- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`
- `ThemeContrastTest` tetap hijau (kontras tidak boleh turun meski layout berubah)
- Preview semua state di atas, gelap & terang
- Uji perangkat low-end: scroll list panjang (≥ 50 ride) tetap mulus, tidak ada jank baru dari
  `TrackSketch`/`Badge` tambahan (profiling ringan, bandingkan sebelum/sesudah)
- Screenshot sebelum/sesudah untuk `T18.1/REPORT.md`
