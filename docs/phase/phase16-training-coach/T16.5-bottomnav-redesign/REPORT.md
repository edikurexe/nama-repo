---
Phase: phase16-training-coach
Status: done
Depends on: T16.1–T16.4 (tidak langsung, urutan checklist saja)
Related: T16.6 (layar Latihan baru akan menggantikan isi tab "Latihan" yang sementara reuse `TrainingRoute`), BUGS.md (2 bug pre-existing ditemukan saat audit, di luar lingkup)
---

# Feature Report — T16.5: BottomNav redesign

**Tanggal:** 2026-12-10 (perbaikan tampilan FAB: 2026-12-10, branch `fix/T16.5-bottomnav-fab-alignment`)
**Branch:** `feature/T16.5-bottomnav-redesign`
**Status:** Menunggu review pemilik

## 1. Ringkasan
BottomNav diubah dari 5 tab rata jadi `[Riwayat] [Latihan]  ⬤RIDE  [Rute] [Setelan]`: tombol **Ride** sekarang FAB bulat warna accent yang naik di atas bar (bukan tab biasa), **Sensor** dikeluarkan permanen dari BottomNav (tetap ada fiturnya, diakses dari kartu Home dan dari layar persiapan ride/PreRide sebelum GPS waiting), dan tab baru **Latihan** ditambahkan (sementara reuse layar `TrainingRoute` yang sama dipakai sub-tab Riwayat, sampai T16.6 membuat layar barunya). SegmentedTabs Riwayat tetap punya tab "Latihan" untuk sementara (dihapus di T16.6 sesuai checklist fase).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | – | Tidak ada perubahan |
| Data (`:data`) | – | Tidak ada perubahan |
| Platform (`:platform`) | – | Tidak ada perubahan |
| Design system (`:ui-common`) | `Navigation.kt` (`RideCompBottomNav`, `BottomNavItem`) | 4 tab + 1 `centerItem` (FAB `NavFab`, naik `bottomNavFabRise` di atas bar, `RideCompDimens.bottomNavFabSize` = 64 dp) |
| Design system (`:ui-common`) | `RideCompDimens.kt` | `bottomNavFabSize`, `bottomNavFabRise` (konstanta baru) |
| Design system (`:ui-common`) | `drawable/ic_nav_training.xml` (baru) | Ikon tab Latihan, gaya sama dengan ikon nav lain |
| Presentation (`:app`) | `TopLevelDestination.kt` | `HOME` jadi FAB tengah (bukan tab); tambah `TRAINING`; `SENSORS` dihapus dari enum; `TABS` = 4 destinasi tab |
| Presentation (`:app`) | `RideCompApp.kt` (`RideCompBottomBar`) | Pecah jadi `items` (4 tab) + `centerItem`/`onCenterClick` (Home) |
| Presentation (`:app`) | `RideCompNavHost.kt` | `AppRoutes.SENSORS` (route biasa, bukan top-level lagi); route `training` baru → `ScreenScaffold` + `TrainingTab` (reuse); `onOpenSensors` di Home/ActivityDetail/PreRide pakai `navController.navigate` biasa (bukan `navigateToTopLevel`) |
| Presentation (`:feature-ride`) | `PreRideScreen.kt` (`PreRideRoute`, `PreRideScreen`, `Checklist`) | Parameter `onOpenSensors` baru + `LinkText` "Kelola sensor" di checklist (bukan di state GPS waiting) |
| Resource | `strings.xml`/`values-in` (`app`, `feature-ride`) | `nav_training` baru, `nav_sensors` dihapus (sudah tidak dipakai Kotlin manapun), `pre_ride_manage_sensors` baru |
| Test | `TopLevelDestinationTest.kt` | Disesuaikan: 5 destinasi total, 4 tab, `HOME` bukan anggota `TABS` |
| Alat | `scripts/screens/screens.txt` | Tambah baris `training training` untuk capture.sh |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource berat baru (navigasi UI murni). Sensor tetap diakuisisi/dilepas di `SensorsScreen`/`feature-sensors` seperti sebelumnya, tidak berubah.

## 5. Checklist kode
- Tanpa magic number: ukuran FAB & rise sebagai konstanta `RideCompDimens`.
- Tanpa `!!`; `when` tidak dipakai untuk kasus ini (percabangan lewat Compose biasa).
- Komponen reusable: `RideCompBottomNav`/`NavFab`/`NavTab` tetap satu tempat di `:ui-common`.
- Penamaan: `PascalCase` Composable, `camelCase` properti, sufiks jelas (`onSelect`, `onCenterClick`).

## 6. Hasil testing
- Unit test baru/disesuaikan: `TopLevelDestinationTest` (3 test, termasuk assert 4 tab & HOME bukan tab).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL (exit 0).
- LeakCanary/StrictMode: tidak relevan (tidak ada resource baru); tidak ada temuan baru saat uji perangkat di bawah.
- Uji perangkat: HP fisik tersambung ADB (`0C73C18I221016C7`, 720×1600 px @320 dpi). Audit tap target di override **320 dp** lewat `scripts/screens/capture.sh` untuk layar `home`, `pre_ride`, `history`, `training`, `sensors`:
  - BottomNav 4 tab + FAB Ride tampil benar, tidak terpotong, FAB jelas naik di atas bar, label "Ride" & ikon kontras.
  - Tab "Latihan" baru navigasi ke layar (judul "Latihan", isi sama dengan sub-tab Riwayat) dan tersorot accent saat aktif.
  - Layar Sensor dan PreRide tetap bisa diakses (tanpa jadi tab) tanpa BottomNav tersorot salah (tidak ada tab yang highlight saat di Sensor, sesuai desain — Sensor bukan top-level lagi).
  - Riwayat: SegmentedTabs masih 4 tab termasuk "Latihan" (duplikasi sementara, disengaja — lihat §8).
  - **2 bug ditemukan, keduanya pre-existing (di luar lingkup, file terkait tidak disentuh task ini)** — dicatat di `BUGS.md`: teks berimpitan di layar Sensor dan di state GPS waiting PreRide pada 320 dp.

## 7. Keamanan
- §D 13 poin: tidak ada input luar, komponen baru, izin baru, atau dependency baru. Tidak relevan untuk perubahan navigasi UI murni.
- Android Lint Security: 0 temuan (bagian dari `lint` di atas).
- Secret scan: tidak ada perubahan yang menyentuh secret.
- Komponen ter-export / izin baru: tidak ada.
- Risiko keamanan sisa: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Tab "Latihan" baru untuk sementara **reuse** `TrainingRoute` (grafik lama), bukan layar baru §5 — disetujui pemilik sebelum implementasi (lihat percakapan rencana T16.5). SegmentedTabs Riwayat masih punya tab "Latihan" (duplikasi akses sampai T16.6 menghapusnya sesuai checklist §11). Bukan RULE-EXCEPTION terhadap aturan wajib — murni urutan scope antar-task yang sudah direncanakan di `PHASE-PLAN.md`.

## 9. Risiko & bug yang diketahui
- Dua bug pre-existing ditemukan saat audit (lihat `BUGS.md`), tidak diperbaiki di task ini (di luar lingkup BottomNav).
- Duplikasi akses ke `TrainingRoute` (tab BottomNav baru + sub-tab Riwayat) sampai T16.6 selesai.

### Perbaikan tampilan FAB (sesudah merge, feedback pemilik)
Pemilik menilai tampilan awal "kurang": lingkaran FAB numpang di garis divider (bukan di tengahnya) dan label
"Ride" nanggung di luar warna bar. Diperbaiki (`fix/T16.5-bottomnav-fab-alignment`):
- `NavFabCapsule` sekarang punya latar `surfaceAlt` sendiri (bukan transparan) yang naik bersama lingkaran,
  jadi label "Ride" selalu di atas warna bar, bukan `bg` hitam polos, dan divider tidak pernah memotong FAB
  (digambar di atas, Z-order terakhir).
- Posisi vertikal dihitung dari rumus yang sama dipakai tab biasa: setiap ikon tab berakhir di
  `spacingS + iconSize` (8 + 24 = 32 dp) dari divider; `bottomNavFabRise` = `bottomNavFabSize − 32 dp` = 32 dp,
  sehingga lingkaran FAB (64 dp) **tepat di tengah garis divider** (naik 32 dp, turun 32 dp) dan label "Ride"
  sejajar vertikal dengan label tab lain ("Riwayat", "Latihan", dst).
- Lebar capsule disamakan dengan lebar spacer tengah di `Row` (`bottomNavFabSize`, bukan konstanta lebar
  terpisah yang lebih lebar) — ditemukan saat audit ulang: lebar lebih besar membuat capsule menutupi huruf
  terakhir label "Latihan" ("Latihar"). Disatukan ke satu sumber kebenaran supaya tidak bisa tumpang tindih lagi.
- `TextOverflow.Ellipsis` ditambah di label tab & label FAB sebagai jaring pengaman kalau ada label lebih
  panjang di masa depan.
- Diverifikasi ulang: `ktlintCheck detekt lint test koverVerify assembleDebug` ✅; HP fisik di 320 dp & 412 dp
  (`scripts/screens/capture.sh`) — FAB di tengah divider, label "Ride" sejajar, "Latihan" utuh.

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew installDebug`, buka app.
2. Perhatikan BottomNav: `Riwayat · Latihan · ⬤Ride · Rute · Setelan` — tombol Ride FAB bulat naik di atas bar.
3. Tap "Latihan" → layar "Latihan" terbuka (isi sama seperti sub-tab Riwayat → Latihan untuk saat ini).
4. Dari Home, tap kartu/ikon status sensor → layar Sensor terbuka (tanpa tab BottomNub tersorot).
5. Tap "MULAI RIDE" dari Home → di layar persiapan ride (checklist, bukan GPS waiting), ada link "Kelola sensor" yang membuka layar Sensor.
6. (Opsional, HP uji) `SCREENS_ONLY=<(grep -E "^(home|pre_ride|history|training|sensors) " scripts/screens/screens.txt) bash scripts/screens/capture.sh <label> 320` untuk memeriksa ulang di 320 dp.
