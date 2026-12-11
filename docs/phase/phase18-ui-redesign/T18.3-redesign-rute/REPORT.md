---
Phase: phase18-ui-redesign
Status: done
Depends on: T18.1 (Badge component)
Related: -
---

# Feature Report — T18.3: Redesign Rute

**Tanggal:** 2026-12-10
**Branch:** `feature/T18.3-redesign-rute`
**Status:** Diterima (2026-12-10)

## 1. Ringkasan
`RoutesScreen.kt` adalah layar paling monoton dari ke-4 yang diminta: list pakai `ListRow` polos
tanpa card, tanpa spacing/divider antar item. Diganti jadi `RouteCard` (`RideCompCard`) berisi
nama rute, placeholder thumbnail peta netral, dan `Badge` jarak/elevasi menggantikan subtitle teks.
`LazyColumn` sekarang punya `contentPadding` dan jarak antar kartu (sebelumnya nol). Verifikasi
visual di device: 3 rute test tampil rapi sebagai kartu terpisah.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain/Data/Platform | — | Tidak disentuh |
| Presentation (`:feature-routes`) | `ui/RoutesScreen.kt` | `RouteRow`→`RouteCard`, `LazyColumn` dapat padding+spacing |
| Presentation | `res/values(-in)/strings.xml` | `routes_stats` dihapus (tidak dipakai lagi) |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak relevan.

## 5. Checklist kode
- [x] Reuse `RideCompCard`, `Badge` (dari T18.1), `RideCompDimens.cardTrackPlaceholderHeight`
- [x] Tidak ada logika/ViewModel baru
- [x] String tak terpakai (`routes_stats`) dibersihkan
- [ ] Preview eksplisit baru — tidak ditambah; `RoutesScreenPreview` existing sudah merender lewat
      kode yang sama (1 rute), jadi otomatis memvalidasi struktur kartu baru

## 6. Hasil testing
- Unit test baru: 0 (murni UI)
- `./gradlew ktlintCheck detekt lint test koverVerify`: ✅
- `./gradlew :app:assembleDebug`: ✅
- Uji perangkat (realme, Android 15, build debug): list Rute dengan 3 rute test (short/climbing/
  long) tampil sebagai kartu terpisah dengan placeholder peta + badge jarak/elevasi ✅; detail rute
  dibuka, tidak ada regresi (peta, tombol, grid info tetap seperti sebelumnya) ✅

## 7. Keamanan
Tidak relevan — tidak ada input eksternal/komponen baru/izin baru yang disentuh.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Thumbnail peta per kartu **placeholder netral**, bukan peta statis nyata — rendering peta/tile
  per item list dinilai mahal untuk baterai/kuota dan di luar lingkup UI-only (disetujui di PLAN.md
  §4). Peta nyata di kartu list bisa jadi follow-up terpisah dengan keputusan performa (cache
  thumbnail, dsb.) bila pemilik mau.
- `RouteDetailScreen.kt` tidak direstyle — sudah memakai peta nyata, tombol besar, dan grid info
  yang dinilai tidak monoton; perubahan dibatasi ke layar list sesuai target utama rencana.

## 9. Risiko & bug yang diketahui
Tidak ada yang diketahui; semua state (list ada rute, kosong via `EmptyState` existing) tercakup.

## 10. Cara menguji (untuk pemilik proyek)
1. `git checkout feature/T18.3-redesign-rute`, install debug APK.
2. Buka tab **Rute** → cek tiap rute tersimpan tampil sebagai kartu dengan placeholder peta abu +
   badge jarak & elevasi, dengan jarak antar kartu yang jelas.
3. Buka salah satu rute → pastikan detail (peta, tombol "Ride rute ini", info jarak/tanjakan) tetap
   seperti sebelumnya.
