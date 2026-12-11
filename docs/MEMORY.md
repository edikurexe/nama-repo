# MEMORY — status proyek (mulai di sini)

**Diperbarui:** 2026-12-11 (Fase 19 4/4 dan Fase 20 2/2 selesai di `main`; regression check penuh lulus) · Perbarui file ini setiap task selesai ([core/10-FEATURE-CHECKLIST.md](core/10-FEATURE-CHECKLIST.md)).

## Cara baca docs ini
1. Baca file ini dulu.
2. Cek **fase aktif** (di bawah).
3. Buka HANYA [`core/`](core) (aturan wajib dan spesifikasi lintas fase) + folder `docs/phase/phaseXX-aktif/` (fase yang sedang berjalan: `PHASE-PLAN.md`, `STATUS.md`, folder task).
4. JANGAN buka folder fase lain kecuali ada link eksplisit dari dalam fase aktif atau dari file ini (misal `Depends on` ke task fase sebelumnya).
Peta lengkap: [INDEX.md](INDEX.md).

## Posisi saat ini
- **Rilis terakhir:** **0.10.2** (beta), 2026-11-22 · [GitHub Releases](https://github.com/wahyurama-creator/Ridecomp/releases). Skema DB **v11** (belum dirilis; v10 masih yang terakhir dirilis publik).
- **Fase selesai:** 0–5, 7, 9, 10 (rilis beta & masukan pengguna, termasuk Fase 8), 11, 12 (5/7, sisanya ditunda), 13, 14 (device verification dilewati, D-153), **16** (coach latihan — ditutup tanpa screenshot layar baru, D-171), **17** (Live Update Notification, 3/4, T17.3 di-skip total D-176), dan **18** (redesign UI, 4/4 + revisi lanjutan, lihat di bawah). Ringkasan: [core/06-ROADMAP.md](core/06-ROADMAP.md).
- **Fase 18 — Redesign UI (Riwayat, Latihan, Rute, Setelan) SELESAI TOTAL, di-merge ke `main` 2026-12-11.** Dikerjakan 2026-12-10—11 mendahului Fase 17 atas permintaan pemilik. Palet warna tidak berubah
  (`RideCompColors` tetap), murni restyle komponen & layout. Komponen baru reusable: `Badge`,
  `RideCompDialog`/`RideCompBottomSheet` (ui-common). Ringkasan tiap task:
  - T18.1 Riwayat: kartu ride + track-sketch/peta tile asli + Badge status ekspor; Lap jadi kartu per-lap; kartu "Ringkasan bulan ini" pakai `StatGrid`.
  - T18.2 Latihan: Badge pada PR/segmen, section header analisis, bar zona pill; kartu "Hari ini" netral; `PlansUi.kt` jadi timeline per-hari; semua dialog/sheet bawaan di app (termasuk editor halaman data `:feature-ride`, share card, date picker event) diganti komponen reusable; bottom sheet "Ganti tujuan" diperbaiki isinya.
  - T18.3 Rute: list `ListRow` polos → kartu dengan peta tile asli (bukan placeholder) + Badge jarak/elevasi.
  - T18.4 Setelan: 6 iterasi berdasar feedback langsung pemilik (label grup → icon rainbow "norak" →
    grup fungsional + hero → hero "kurang eye-catch" → hero solid-accent "masih slop" → **hero &
    warning card dihapus total**, semua jadi `ListCardRow` konsisten dalam 5 grup fungsional).
  - **D-175** (RULE-EXCEPTION): kartu Rute & Riwayat pakai `rememberRouteSnapshot` (bitmap statis
    off-screen `MapSnapshotter`, bukan `MapView` live) + garis rute, fallback `TrackSketch` kalau
    offline tanpa tile, fallback placeholder netral kalau titik < 2. Risiko performa (satu snapshot
    render per kartu di list) sudah diberi tahu, pemilik tetap pilih ini.
  - Detail lengkap tiap putaran revisi: [REPORT T18.2 §11–17](phase/phase18-ui-redesign/T18.2-redesign-latihan/REPORT.md).
  - Semua `ktlintCheck detekt lint test koverVerify assembleDebug` ✅, diuji berkali-kali di HP
    fisik (realme RMX3830) via adb, tanpa crash di logcat sepanjang sesi.
  - **Belum dicek (gap diketahui):** light theme untuk perubahan §13–15, layar 320 dp, kondisi
    training load terisi, ride indoor/tanpa GPS (fallback track-sketch), unit test untuk
    `ActivityRoutePreviewRepositoryImpl` (gap, lihat REPORT §15.3), performa dengan riwayat ride
    yang jauh lebih panjang/banyak.
  - [PHASE-PLAN](phase/phase18-ui-redesign/PHASE-PLAN.md) · [STATUS](phase/phase18-ui-redesign/STATUS.md)
    · Mockup acuan: `docs/design/RideComp-Fase18-Mockups.figcraft`.
- **Fase 17 — Live Update Notification (rekaman ride) DITUTUP (3/4; T17.3 di-skip total, D-176),
  2026-12-11.** T17.1 & T17.2 di-merge ke `main`. `build()` memakai `NotificationCompat.ProgressStyle`
  (1 `Segment` berwarna oranye brand, ikon sepeda yang mengikuti posisi progress, ikon awal/akhir
  segmen; progress generik wrap tiap 1 jam waktu bergerak via `NotificationProgress.segmentProgress`
  baru di `:core`/`NotificationProgressConfig`), plus `setRequestPromotedOngoing(true)` untuk
  promosi Android 16+. Semua fungsi lama (judul per status, data, Pause/Resume, incident, channel)
  **tidak berubah**. **D-173:** warna & ikon dikonfirmasi *tidak terlihat* di Android 15 (realme
  RMX3830) **maupun** Android 11 (vivo 1904, Funtouch OS) — rendering kaya `ProgressStyle` baru
  didukung System UI Android 16+; bukan bug, dikonfirmasi di 2 versi/OEM berbeda. Pemilik pilih
  tetap simpan kode ini (tanpa biaya, otomatis aktif di Android 16+). **D-174 (lihat `BUGS.md`):**
  mode layar mati tidak tampil di lock screen kalau setting sistem "Hide silent notifications on
  lock screen" aktif — akar masalah setting privasi device-wide, tidak diperbaiki karena
  satu-satunya fix melanggar BAT-06. **D-176:** T17.3 (verifikasi & uji perangkat) **di-skip total**
  atas keputusan pemilik — butuh emulator Android 16 yang dilarang install (laptop lag), dan
  sub-cek lain (battery mode/incident/layar mati) dinilai risiko regresinya rendah karena T17.2
  cuma ganti gaya tampilan `build()`, bukan fungsi. Fase ditutup di 3/4 tanpa uji perangkat
  tambahan. 7 unit test baru (`NotificationProgressTest`), semua lint/detekt/test lulus.
  [Report](phase/phase17-live-update-notification/T17.2-redesign-recording-notification/REPORT.md).
  [PHASE-PLAN](phase/phase17-live-update-notification/PHASE-PLAN.md) ·
  [STATUS](phase/phase17-live-update-notification/STATUS.md).
- **Fase 20 — Redesign layar ride & ikon Play tab Ride (2/2, di `main`, regression check penuh lulus 2026-12-11, D-180).** Layar ride: kartu datar bulat per data field, pil REC/JEDA, tombol LAP tonal; tab tengah "Ride" memakai ikon Play. Palet & logika tidak berubah, diuji merekam ride di RMX3830 (simulator GPS), gelap/terang. [PLAN](phase/phase20-ride-screen-redesign/PHASE-PLAN.md) · [STATUS](phase/phase20-ride-screen-redesign/STATUS.md).
- **Fase 19 — Halaman peta detail interaktif (4/4, di `main`, regression check penuh di perangkat lulus 2026-12-11).** Tap peta kartu
  Rute/Riwayat membuka `RouteMapDetailScreen` (MapView hidup: zoom, recenter, 2D/3D dengan bangunan 3D dari tile yang sama,
  marker Mulai/Selesai, garis gradient kecepatan di Riwayat). Tanpa dependency baru (D-177–D-179). Diuji di RMX3830 (debug dan
  release R8): gelap/terang, 320 dp, landscape, offline (cache + region), ride simulasi dan ride asli (REPORT §11). Fix bug
  `ListCardRow` (judul Setelan "Peta" terpecah) ikut masuk. [PHASE-PLAN](phase/phase19-map-detail/PHASE-PLAN.md) ·
  [STATUS](phase/phase19-map-detail/STATUS.md) · [Report](phase/phase19-map-detail/T19.1-T19.3-peta-detail-interaktif/REPORT.md).
- **Task terakhir:** fix bug `BUG-snapshotter-incorrect-context` (StrictMode `IncorrectContextUse` dari `MapSnapshotter`, D-181), 2026-12-11. Akar: bug internal MapLibre 13.7.1, bukan kode kita; difilter di `DevTools.report()` (`app/src/debug/.../DevTools.kt`), pola sama dengan D-132/D-87. `ktlintCheck detekt lint test koverVerify` lulus. Detail: [BUGS T18.2](phase/phase18-ui-redesign/T18.2-redesign-latihan/BUGS.md).
- **Fase aktif:** tidak ada; Fase 19 dan 20 selesai; belum ada uji langsung oleh pemilik (baru regression check agent di perangkat).
- **Task berikutnya:** belum ditentukan.
- Catatan analytics (sesi 2026-12-09): Firebase/SDK analytics pihak ketiga **tetap dilarang** (DEP-03/SUP-09) — pakai logging lokal + tombol kirim laporan bug manual, dan GitHub Release download count sebagai proxy jumlah unduhan (belum diimplementasi, bukan task terjadwal).
- Kandidat fase lain (belum dijadwalkan): koreksi tanjakan dengan peta ketinggian (DEM) offline per provinsi (D-148, perlu rencana); MobSF atas APK 0.10.x; audit 320 dp layar yang belum dicakup; ride nyata untuk mengecek efek Fase 14. Ditunda: T12.5c, T12.4 Wear OS.

## Status semua fase
| Fase | Nama | Status | Detail |
|---|---|---|---|
| 0 | Fondasi | Selesai (13/13) | [STATUS](phase/phase00-foundation/STATUS.md) |
| 1 | Perekam GPS (MVP-a) | Selesai (19/20, T1.16 ditunda) | [STATUS](phase/phase01-gps-recorder/STATUS.md) |
| 2 | Sensor BLE, keselamatan & backup | Selesai (17/17) | [STATUS](phase/phase02-sensors-safety-backup/STATUS.md) |
| 3 | Navigasi rute | Selesai (13/13) | [STATUS](phase/phase03-route-navigation/STATUS.md) |
| 4 | Latihan & analisis | Selesai (9/9) | [STATUS](phase/phase04-training-analysis/STATUS.md) |
| 4G | Panduan pengguna | Selesai (3/3) | [STATUS](phase/phase04g-user-guide/STATUS.md) |
| 5 | Strava API | Selesai (5/5) | [STATUS](phase/phase05-strava/STATUS.md) |
| 6 | iOS | Belum mulai (0/6) | [STATUS](phase/phase06-ios/STATUS.md) |
| 7 | Fitur lanjutan | Selesai | [STATUS](phase/phase07-advanced-features/STATUS.md) |
| 9 | Trainer & widget | Selesai | [STATUS](phase/phase09-trainer-widget/STATUS.md) |
| 10 | Rilis beta & masukan pengguna (termasuk Fase 8) | Selesai | [STATUS](phase/phase10-beta-release/STATUS.md) |
| 11 | Analisa ride, usaha terbaik, tema & peta offline | Selesai (15/15) | [STATUS](phase/phase11-ux-analysis-maps/STATUS.md) |
| 12 | Detak jantung dari smartwatch | Ditutup (5/7; T12.4 & T12.5c ditunda) | [STATUS](phase/phase12-smartwatch-hr/STATUS.md) |
| 13 | Tampilan responsif layar kecil | Selesai (8/8; rilis gabungan 0.10.0, D-147) | [STATUS](phase/phase13-small-screen/STATUS.md) |
| 14 | Akurasi perhitungan fisik (power, kecepatan) | Selesai (2/2; verifikasi ride nyata dilewati, D-152, D-153) | [STATUS](phase/phase14-physics-accuracy/STATUS.md) |
| 15 | Strava webhook & deauthorization | Selesai (2/2) | [STATUS](phase/phase15-strava-webhook/STATUS.md) |
| 16 | Latihan — rekomendasi & pengingat (coach) | Selesai (9/9; ditutup tanpa screenshot, D-171) | [PHASE-PLAN](phase/phase16-training-coach/PHASE-PLAN.md) |
| 17 | Live Update Notification (rekaman ride) | Ditutup (3/4; T17.3 di-skip total, D-176) | [PHASE-PLAN](phase/phase17-live-update-notification/PHASE-PLAN.md) |
| 18 | Redesign UI (Riwayat, Latihan, Rute, Setelan) | Selesai total (4/4 + revisi lanjutan) | [PHASE-PLAN](phase/phase18-ui-redesign/PHASE-PLAN.md) |
| 19 | Halaman peta detail interaktif | Selesai (4/4, di `main`, regression check lulus) | [PHASE-PLAN](phase/phase19-map-detail/PHASE-PLAN.md) · [STATUS](phase/phase19-map-detail/STATUS.md) |
| 20 | Redesign layar ride & ikon Play tab Ride | Selesai (2/2, di `main`, regression check lulus) | [PHASE-PLAN](phase/phase20-ride-screen-redesign/PHASE-PLAN.md) · [STATUS](phase/phase20-ride-screen-redesign/STATUS.md) |

## Setup di device baru
1. `git clone https://github.com/wahyurama-creator/Ridecomp.git` (atau `git pull`).
2. JDK **21** + Android SDK (API 37). `./gradlew assembleDebug` harus berhasil.
3. `git config core.hooksPath scripts/git-hooks` (cek secret sebelum commit).
4. Baca berurutan: [`../CLAUDE.md`](../CLAUDE.md) → file ini → [`core/`](core) (aturan wajib) → folder fase aktif.
5. Dengan Claude Code: *"Baca CLAUDE.md dan docs/MEMORY.md, lalu kerjakan task berikutnya. Tampilkan rencananya dulu."*

## Alur setiap task (ringkas)
Branch `feature/<TaskID>-<slug>` → rencana disetujui pemilik → kode + test → `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` → uji perangkat (HP low-end, build rilis untuk performa) → `T<id>/REPORT.md` di folder fasenya → keputusan baru di `reports/DECISIONS.md` → perbarui `phaseXX/STATUS.md` dan file ini → `scripts/check-docs-links.sh` + `scripts/check-status-sync.py` → merge `--no-ff` ke `main`.

## Hanya di laptop pemilik (tidak ada di repo)
- **Kunci rilis** `~/.ridecomp/ridecomp-release.jks` + `keystore.properties`: hanya pemegangnya yang bisa membuat APK rilis yang menimpa versi pengguna. Simpan cadangan di dua tempat; jangan pernah di-commit. Kolaborator cukup build debug.
- Login `gh` untuk membuat GitHub Release; secret token server Strava (Cloudflare Worker).

## Membuat rilis
Naikkan `versionCode`/`versionName` di `app/build.gradle.kts` → catatan rilis `releases/RELEASE-NOTES-x.y.z.md` → `./gradlew … assembleRelease` → cek sertifikat sama (`apksigner`, SHA-256 `F4:E9:68:90…:09:41`) → `SHA256SUMS.txt` → tag `vX.Y.Z` → `gh release create … --prerelease` dengan APK per ABI, checksum, `releases/PRIVACY.md`. Pengguna 0.9.1+ otomatis melihat kartu "Versi … tersedia".

## Catatan terbuka
- Data uji di HP: ride simulasi "Gowes Siang" (tanpa HR) ditambahkan atas izin pemilik saat uji T11.5.
- Anggaran performa Fase 11 (§8 di [phase/phase11-ux-analysis-maps/PHASE-PLAN.md](phase/phase11-ux-analysis-maps/PHASE-PLAN.md)): T11.1–T11.2 baru diukur dengan build debug (indikasi); pengukuran build rilis + pembanding sebelum Fase 11 di akhir fase.
- Strava: kapasitas atlet 10 (self-service); pengajuan kenaikan menunggu 10 slot penuh (formulir sudah diisi, belum dikirim).
- Uji lapangan nyata (bukan simulasi) untuk smart trainer dan ride panjang belum dilakukan ([testing/field-tests.md](testing/field-tests.md)).
