---
Phase: phase10-beta-release
Status: done
Depends on: -
Related: -
---

# Feature Report — T10.6: Galeri share ala referensi

**Tanggal:** 2026-11-18
**Branch:** `feature/T10.6-share-gallery`
**Status:** Diuji di perangkat, di-merge ke `main`

## 1. Ringkasan
Layar **Bagikan** kini berupa **galeri grid 2 kolom** sesuai referensi pemilik (9 screenshot layar "Bagikan Aktivitas" Strava di `~/Downloads/RideComp-Referensi`). Isinya 21 desain dengan data ride asli:
- **Peta**: rute di atas peta terang, nama ride, 3 statistik.
- **Tiket tanggal**: tiket bergerigi berisi hari dan tanggal.
- **14 stiker transparan**: rute + statistik vertikal di sisi, statistik vertikal, daftar bertitik, rute + daftar, tumpuk tengah, tumpuk di atas rute, pil, baris, kisi, rute + angka, rute + baris, angka besar, rute + logo, angka + rute kecil.
- **Peta berbingkai**: kartu gelap dengan pita oranye dan "Direkam dengan RideComp".
- **4 gaya lama**: Poster, Foto, Stiker, Klasik.

Tombol **Instagram/WhatsApp** muncul hanya bila app-nya terpasang. Statistik bisa sampai 6 (ditambah kalori). Logo di semua kartu adalah **RideComp**, bukan merek pihak lain. Flyover 3D dilewati atas pilihan pemilik. Judul otomatis (Gowes Pagi/Siang/Sore/Malam) dan fitur ganti nama ternyata sudah ada.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `engine/share/ShareCards.kt` | `ShareBackdrop`, `ShareTemplate` +17 entri, `ShareTarget`, `ShareStat.CALORIES`, `MAX_STATS` 6 (`GRID_STATS` 4, `ROW_STATS` 3), `ShareCardLine.trimmed` (koordinat bagian yang dipotong, hanya untuk kartu peta) |
| Domain (`:core`) | `usecase/ShareCardUseCases.kt` | `ShareCardFiles.share(…, target)` + `installedTargets()`, `GetShareTargetsUseCase` |
| Platform | `AndroidShareCardFiles`, `ExportPaths`, manifest `<queries>` | `ACTION_SEND` + `setPackage` untuk app langsung; cek terpasang |
| UI (`:ui-common`) | `map/RouteSnapshot.kt`, `drawable/ic_ridecomp_mark.xml`, `RideCompDimens.selectedBadgeSize` | `MapSnapshotter` di luar layar (dibatalkan di `onDispose`); logo RideComp |
| Fitur (`:feature-training`) | `ui/ShareLayouts.kt` (baru), `ui/ShareCardUi.kt` (galeri), `ui/ShareCardTemplates.kt`, `viewmodel/ShareCardViewModel.kt`, strings en/id | Galeri, 17 tata letak, tombol target, peta |
| App | `di/UseCaseModule.kt`, `TrainingFeatureModule.kt` | Wiring use case |

## 3. Dependency baru
Tidak ada. Peta memakai MapLibre yang sudah ada (`MapSnapshotter`), share memakai intent Android.

## 4. Resource & siklus hidup
`MapSnapshotter` ditambahkan ke tabel 09 §1. Pemiliknya `rememberRouteSnapshot`: dibuat saat layar Bagikan terbuka dan ada peta + garis, lalu `cancel()` saat keluar layar atau saat input berubah. Gambar peta hanya dipegang state layar. Grid lazy hanya merender tile yang terlihat.

## 5. Checklist kode
- [x] Tanpa magic number: ukuran kartu dalam unit grid 360, token dimens/warna.
- [x] Tidak ada `!!`; `when` exhaustive untuk `ShareTemplate`.
- [x] Dua `@Suppress("CyclomaticComplexMethod")` beralasan: pemetaan satu cabang per gaya.
- [x] String en/id; nama app (Instagram/WhatsApp) `translatable="false"`.
- [x] Atribusi peta (OpenFreeMap/OpenMapTiles/OSM) tercetak di kartu peta.

## 6. Hasil testing
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ (exit 0).
- **Test baru/diubah:**
  - Urutan dan batas 6 statistik.
  - Galeri memuat semua desain; kartu peta hanya ada bila ada peta.
  - Hanya app terpasang yang mendapat tombol, dan kartu dikirim ke target yang dipilih.
  - Stiker baru transparan, kartu peta tidak.
  - `trimmed` memotong 500 m.
- **Uji perangkat** (subagent Sonnet, realme RMX3830, debug, ride simulasi 1,5 km):
  - Onboarding lalu ride.
  - Galeri tampil, dan stiker transparan berlatar kotak-kotak.
  - Kedua kartu peta langsung memuat peta dengan rute oranye.
  - Catatan privasi peta, swatch Poster, tombol Foto (membuka Photo Picker; batal), Sesuaikan, share sheet (batal) berfungsi.
  - Tiga PNG tersimpan: stiker 1080×1920 transparan, Peta, Peta berbingkai.
  - Tidak ada crash. LeakCanary: **0 application leak**. Satu library leak bawaan ColorOS (`UniGestureDetector`) yang menahan `LeakActivity` milik LeakCanary sendiri, bukan kode RideComp.
- **Perbaikan setelah uji:**
  - Rute pada "Rute & sisi" diberi jarak dari teks vertikal.
  - Tiket tanggal diperbesar.
  - Label "Statistik (maks N)" mengikuti konstanta.
  - Ketiganya diperiksa ulang di HP.
- **Belum diuji di perangkat:** tombol Instagram/WhatsApp (kedua app tidak terpasang di HP uji), dan format Kotak untuk kartu peta.

## 7. Keamanan
- Threat model 11 §E bertambah baris kartu peta dan tombol app.
- `<queries>` hanya untuk 2 paket, tanpa `QUERY_ALL_PACKAGES`.
- FileProvider dengan grant sementara seperti sebelumnya.
- Kartu peta memperlihatkan lokasi; itu sebabnya kartu ini opsional, ada catatan privasi, potongan 500 m tetap berlaku, dan tile diambil hanya bila Setelan mengizinkan.

## 8. Penyimpangan
- Tombol Instagram membuka layar share Instagram, bukan langsung ke Story. Integrasi Story langsung (`ADD_TO_STORY`) mewajibkan Facebook App ID (D-100). Stiker transparan yang dikirim lewat tombol ini mungkin tampil di latar hitam; untuk stiker, cara terbaik tetap Simpan lalu tempel di Story.

## 9. Risiko & bug yang diketahui
- Area grid sekitar 2 baris di HP 6,5"; tombol bawah memakan ruang.
- Pada ride pendek (< 1,5 km), potongan 500 m membuat rute pendek.
- Snapshot peta 1080×1920 memakai sekitar 8 MB memori selama layar Bagikan terbuka.
