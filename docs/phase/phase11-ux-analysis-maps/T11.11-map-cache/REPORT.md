---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.2a, T11.8, T11.9
Related: -
---

# Feature Report — T11.11: Cache peta otomatis

**Tanggal:** 2026-11-20
**Branch:** `feature/T11.11-map-cache`
**Status:** Selesai (opsi dipilih pemilik; uji HP lulus)

## 1. Ringkasan
Peta online yang pernah tampil kini dipakai lagi **tanpa internet**, dan juga saat "Peta online: Mati" karena tidak memakai kuota. Peta diambil dari cache tile MapLibre tanpa permintaan jaringan. Area yang belum pernah dimuat tampil sebagai latar polos dengan garis rute. HP yang belum pernah memuat peta online tetap memakai garis breadcrumb yang ringan. Setelan → Peta mendapat bagian **Cache peta**: batas 50/150/300 MB (default 150), ukuran terpakai, dan **Hapus cache peta** dengan konfirmasi. Ini bukan unduhan massal: hanya yang pernah dilihat yang tersimpan.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `MapCacheLimit`, `MapTiles.hasCache/usesOnlineTiles`, `MapCacheSource`, `RideSettings.mapCacheLimit`, `SettingsRepository.observe/setMapCacheFilled`, `ObserveMapTilesUseCase` (cache + penanda terisi), `GetMapCacheInfoUseCase`, `SetMapCacheLimitUseCase`, `ClearMapCacheUseCase` | MB desimal seperti tampilan Android |
| Data (`:data`) | `SettingsKeys.MAP_CACHE_LIMIT`, `MAP_CACHE_FILLED`, mapper & repository | Tanpa migrasi |
| Design system (`:ui-common`) | `MapTileCache` (ukuran, `resetDatabase`, `setMaximumAmbientCacheSize`), `MapSource`, `LocalMapCacheLimitBytes`, `RouteMap(isCached)`, `OfflineMapStyle.json(isCached)`; snapshot share tanpa cache | Batas diberikan saat peta pertama siap |
| Presentation | Detail ride, detail rute, peta ride (`RideMapView.isCached`), Setelan → Peta (`MapCacheSection`, dialog) | String en/id |
| App (`:app`) | `AndroidMapCacheSource`, DI, `MainActivity` menyediakan batas cache | |

## 3. Dependency baru
Tidak ada. MapLibre tetap hanya di `:ui-common` (D-128).

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| MapView/MapSnapshotter | Tidak berubah (09 §1) | Tidak berubah | LeakCanary 0 leak |
| Jaringan MapLibre | `setConnected(isOnline)`: offline/Mati = cache saja | — | Logcat: tanpa `Mbgl-HttpRequest` saat Mati |

## 5. Checklist kode
- [x] Logika pilihan peta & penanda di `:core`; batas sebagai enum; tanpa magic number (`BYTES_PER_MB`).
- [x] Library native disiapkan di IO; `getInstance` di main (pola T11.2a).
- [x] Hapus cache dengan konfirmasi; data ride, rute, dan file PMTiles tidak tersentuh.

## 6. Hasil testing
- Unit test: `MapUseCasesTest` (online menandai cache; offline → cache; belum pernah online → tanpa peta; Mati tetap cache tanpa mendengarkan jaringan; hapus → tanpa peta; info & batas), `OfflineMapsViewModelTest` (ukuran, batas tersimpan, hapus minta konfirmasi, tombol mati setelah hapus), `RideViewModelsTest` (peta ride tetap dari cache saat sinyal hilang), `AppModulesTest`.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL, exit 0.
- Uji perangkat (realme RMX3830, Wi‑Fi; subagent Sonnet + cek ulang):
  - Detail Gowes Pagi online: peta jalan + atribusi OpenFreeMap.
  - "Peta online: Mati": Gowes Pagi & Gowes Siang **tetap menampilkan peta dari cache**; logcat **tanpa permintaan HTTP** selama Mati.
  - Hapus cache (dialog konfirmasi) → terpakai 2,1 MB → 66 kB (database kosong MapLibre); detail kembali ke garis tanpa peta.
  - Kembali ke Wi‑Fi & data: peta online dimuat lagi.
  - Temuan uji diperbaiki: label chip 52/157/315 MB (MiB vs tampilan desimal Android) → kini **50/150/300 MB** (dicek ulang di HP); tombol hapus kini mengikuti penanda cache, bukan ukuran file.
  - Setelan pemilik dikembalikan: Wi‑Fi & data, 150 MB. Logcat: tanpa FATAL/leak.

## 7. Keamanan
- Checklist §D: tidak ada izin, komponen, atau endpoint baru; HTTPS ke OpenFreeMap tetap. Cache di internal storage (`filesDir`), tidak ikut backup aplikasi berbeda dari sebelumnya. Saat offline/Mati tidak ada lalu lintas jaringan (diverifikasi logcat). 13 poin: N/A atau tidak berubah.
- Android Lint Security: 0 temuan. Secret scan: hook pre-commit bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Rencana menyebut batas default 150 MB; atas pilihan pemilik batas bisa dipilih 50/150/300 MB.
- Perilaku D-90 diubah sesuai rencana T11.11 (D-128).

## 9. Risiko & bug yang diketahui
- Peta ride dan detail rute dari cache tidak diuji di HP (tidak ada rute; rekaman ride tidak diminta); jalurnya sama dengan detail ride dan dicakup unit test.
- Area yang belum pernah dimuat tampil polos (tanpa tanda "belum di-cache").
- Satu baris StrictMode tanpa stack saat peta online pertama dimuat (pola MapLibre jaringan yang sama dengan T11.8/T11.9), dicatat untuk task `fix/` terpisah.

## 10. Cara menguji (untuk pemilik proyek)
1. Buka detail ride dengan internet (peta tampil), lalu Setelan → Peta → Mati: buka lagi, peta tetap ada.
2. Setelan → Peta → Hapus cache peta → buka detail: kembali garis saja.
