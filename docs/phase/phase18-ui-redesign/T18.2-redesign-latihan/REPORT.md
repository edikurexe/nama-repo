---
Phase: phase18-ui-redesign
Status: done
Depends on: T18.1 (Badge component)
Related: -
---

# Feature Report — T18.2: Redesign Latihan

**Tanggal:** 2026-12-10
**Branch:** `feature/T18.2-redesign-latihan`
**Status:** Diterima (2026-12-10)

## 1. Ringkasan
Restyle halaman Latihan, Rekor, dan Segmen. Layar utama Latihan (`TrainingUi.kt`) ternyata sudah
cukup modern dari redesign T16.11 sebelumnya (hero card per tipe hari, compact row besok/review) —
perubahan di sini terbatas pada penambahan `SectionHeader` "Analisis beban latihan" sebelum blok
Fitness/Trend/Minggu/Zona, dan bar distribusi zona kini pill (ujung membulat) alih-alih blok
rapat. Perubahan paling terlihat ada di **Rekor** (`RecordsUi.kt`) dan **Segmen** (`SegmentsUi.kt`):
nilai PR/waktu terbaik kini `Badge` oranye (komponen dari T18.1), menggantikan teks polos di kanan
baris.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain/Data/Platform | — | Tidak disentuh |
| Presentation (`:feature-training`) | `TrainingUi.kt` | `SectionHeader` baru, `ZonesCard` bar jadi pill |
| Presentation (`:feature-training`) | `RecordsUi.kt` | `RecordRow` value → `Badge` (trailing) |
| Presentation (`:feature-training`) | `SegmentsUi.kt` | `SegmentRow` value → `Badge` (trailing) |
| Presentation | `res/values(-in)/strings.xml` | String baru `training_analysis_section` |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak relevan (murni Compose UI).

## 5. Checklist kode
- [x] Tanpa magic number baru di luar token/`RideCompDimens` existing
- [x] Reuse komponen `Badge` dari T18.1, tidak membuat komponen duplikat
- [x] Tidak menyentuh ViewModel/use case/model
- [ ] Preview eksplisit untuk state baru (badge di `RecordRow`/`SegmentRow`) — preview existing
      (`RecordsPreview`, dll.) sudah merender lewat kode yang sama jadi otomatis ikut berubah,
      tidak ada preview baru ditambahkan secara eksplisit

## 6. Hasil testing
- Unit test baru: 0 (murni UI)
- `./gradlew ktlintCheck detekt lint test koverVerify`: ✅
- `./gradlew :app:assembleDebug`: ✅
- Uji perangkat (realme, Android 15, build debug):
  - Riwayat → Rekor: badge oranye tampil rapi untuk tiap PR (1 km tercepat, tercepat 30 dtk/1
    mnt/3 mnt/5 mnt, ride terjauh) ✅ (lihat screenshot sesi)
  - Riwayat → Segmen: **belum terverifikasi visual** — device test tidak punya segmen tersimpan
    (hanya lolos compile/lint/test, perubahan identik pola dengan `RecordRow` yang sudah terverifikasi)
  - Latihan (layar utama): **blok Analisis (SectionHeader baru + ZonesCard pill) belum
    terverifikasi visual** — akun test tidak punya `overview`/`hasLoad` (butuh riwayat training
    load yang terbentuk dari beberapa hari data, tidak ada di ride dummy sesi ini)

## 7. Keamanan
Tidak relevan — tidak ada input eksternal/komponen baru/izin baru.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- `PlansUi.kt` (563 baris, editor/daftar rencana latihan) **tidak direstyle** di task ini —
  rencana ① mengantisipasi "timeline kartu per hari" tapi dengan sisa waktu sesi diprioritaskan
  komponen yang paling sering dilihat (Rekor/Segmen/analisis). Dicatat sebagai follow-up, bukan
  dibatalkan — bisa jadi task kecil terpisah bila pemilik mau.

## 9. Risiko & bug yang diketahui
- Dua bagian (ZonesCard/SectionHeader analisis di Latihan, SegmentRow badge) belum diverifikasi
  visual di device nyata karena data test tidak mencukupi (lihat §6). Keduanya perubahan kecil
  dan mengikuti pola yang sudah terverifikasi di bagian lain (RecordRow, ZoneBars existing
  pattern) — risiko regresi rendah, tapi sebaiknya dicek pemilik di akun dengan data training load
  nyata sebelum rilis.

## 10. Cara menguji (untuk pemilik proyek)
1. `git checkout feature/T18.2-redesign-latihan`, install debug APK.
2. Riwayat → tab **Rekor**: cek badge oranye di tiap kartu PR.
3. Riwayat → tab **Segmen** (butuh ≥1 segmen tersimpan): cek badge waktu terbaik di list.
4. Tab **Latihan** (butuh beberapa hari training load/CTL-ATL terbentuk): cek label "Analisis
   beban latihan" di atas kartu Fitness/Fatigue/Form, dan bar zona HR berujung bulat (pill).

## 11. Revisi lanjutan (2026-12-11) — branch `feature/T18.2-redesign-latihan-lanjutan`

Pemilik merasa layar Latihan masih membosankan setelah T18.2 awal; direstyle lagi lewat sesi
brainstorming dengan mockup browser (3 panel kasar, lalu 3 opsi kartu "Hari ini"), opsi **B**
(durasi sebagai angka besar) dipilih pemilik. Scope: semua layar di `:feature-training`
(`TrainingUi.kt`, `PlansUi.kt`), termasuk **`PlansUi.kt` yang ditunda di §8** — follow-up itu
sekarang dikerjakan di revisi ini.

### 11.1 Perubahan
| File | Perubahan |
|---|---|
| `TrainingUi.kt` | `TodayHeroCard` dirombak: durasi jadi angka besar (`statValue`) warna sesuai jenis hari, `IconTile` jenis hari (ikon existing: `ic_pause`/`ic_heart`/`ic_power`/`ic_warning`, tidak ada aset baru), label gabung "HARI INI · <jenis>". `MetricCard` (Fitness/Fatigue/Form): label jadi `Badge` (tone baru `TRACK` untuk Fitness) menggantikan teks polos. `ZonesCard`: pakai token `zoneBarHeight` yang memang untuk ini (sebelumnya salah pakai `storageBarHeight`). |
| `PlansUi.kt` | `PlanRow` (list rencana yang diikuti): progress dot "minggu x/N" menggantikan teks ukuran statis. `WeekCard`/`BuilderWeek`: dari `Row` teks rapat jadi `ListCard` timeline per hari (`PlanDayRow` baru, dipakai bersama) — dot warna per intensitas (hijau=easy, oranye=tempo, merah=threshold/VO2max, hijau juga untuk "hari ini"), `Badge` durasi, subtitle nama intensitas. |
| `ui-common/Badge.kt` | `BadgeTone` tambah `TRACK` (biru, reuse `colors.track`) — dipakai `MetricCard` Fitness, additive, tidak mengubah tone lain. |
| `feature-training/model/PlanText.kt` | `Intensity.badgeTone()` dan `Intensity.dotColor()` baru (easy/tempo/hard → ok/accent/danger). |
| `strings.xml` (en + id) | `training_today_minutes_unit`, `plan_progress` baru. |

### 11.2 Dependency baru
Tidak ada.

### 11.3 Checklist kode
- [x] Tanpa magic number baru di luar token `RideCompDimens` existing (`pageDotSize` dipakai ulang untuk dot progres & dot hari, `zoneBarHeight` diperbaiki)
- [x] Tidak menambah aset ikon baru — ikon hari pakai yang sudah ada di `ui-common` drawable
- [x] Tidak menyentuh ViewModel/use case/model domain
- [x] `@ThemePreviews` ditambahkan untuk `TrainingContent` (sebelumnya **tidak ada preview sama sekali** untuk layar ini — gap dari sebelum Fase 18, bukan ditambahkan Fase 18; ditutup di revisi ini) dan preview `PlansPreview`/`PlanBuilderPreview` existing otomatis ikut berubah karena memanggil kode yang sama

### 11.4 Hasil testing
- `./gradlew ktlintCheck detekt lint test koverVerify` (seluruh proyek): ✅
- `./gradlew :app:assembleDebug`: ✅
- `scripts/check-docs-links.sh` + `scripts/check-status-sync.py`: ✅
- Unit test baru: 0 (murni UI presentation layer)
- **Uji perangkat fisik (realme RMX3830, Android 15, build debug, via adb — bukan emulator):**
  ✅ dilakukan di sesi ini.
  - Tab **Latihan**: kartu "Hari ini" tampil durasi besar + ikon hati, tanpa crash. Data training
    load (Fitness/Fatigue/Form/zona) tidak muncul karena akun tes belum punya cukup riwayat —
    sama seperti kondisi di T18.2 awal, bukan regresi baru.
  - **Rencana latihan** (list, detail "Base Zona 2" & "Persiapan lomba", builder "Rencana baru"):
    timeline per hari tampil rapi — dot hijau (zona 2/pemulihan), badge merah (zona 4 ambang)
    kontras baik di kartu gelap; hari istirahat beda warna; dialog edit hari di builder masih
    berfungsi normal.
  - **Riwayat → Rekor**: tidak ada regresi — badge oranye masih seperti T18.2 awal, `BadgeTone.TRACK`
    baru tidak mengganggu tone lain.
  - `adb logcat` setelah seluruh sesi: tidak ada `FATAL`/`AndroidRuntime` dari
    `com.ridecomp.app.debug`.
  - **Belum dicek** di sesi ini: light theme, layar 320 dp, dan kondisi dengan training load/CTL-ATL
    terisi (Fitness/Fatigue/Form & bar zona belum tervisualisasi dengan data nyata) — akun tes tidak
    punya riwayat yang cukup.

### 11.5 Keamanan
Tidak relevan — tidak ada input eksternal/komponen baru/izin baru.

### 11.6 Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada penyimpangan baru. Follow-up `PlansUi.kt` dari §8 (revisi awal T18.2) **selesai di
revisi ini**, bukan lagi ditunda.

### 11.7 Status
Diuji di perangkat fisik (§11.4), tidak ada crash/regresi pada bagian yang bisa dicek dengan data
akun tes saat ini. Lanjut ke revisi kedua, §12, sebelum diterima — lihat status final di §12.6.

## 12. Revisi kedua (2026-12-11) — dialog/bottom sheet reusable + kartu netral

Pemilik lihat hasil §11 di device dan kasih 2 feedback: (1) kartu "Hari ini" masih terlalu "loud"
(full tone hijau/oranye penuh) dibanding mockup yang disetujui (netral + ikon berwarna), (2)
dialog & bottom sheet di seluruh Latihan/Rencana masih pakai `AlertDialog`/`ModalBottomSheet`
bawaan Material (abu-abu generik, tidak senada) — diminta bikin komponen reusable sendiri.

### 12.1 Perubahan
| File | Perubahan |
|---|---|
| `TrainingUi.kt` | `TodayHeroCard` balik ke `RideCompCard` tanpa `tone` (plain, netral) — fungsi `toneForDayType` (sudah tidak dipakai) dihapus. Hanya angka durasi & `IconTile` yang tetap berwarna sesuai jenis hari. `ReminderTimePickerDialog` & `GoalSheet` kini pakai `RideCompDialog`/`RideCompBottomSheet` baru, bukan `AlertDialog`/`ModalBottomSheet` langsung. |
| `PlansUi.kt` | `DayDialog` (pilih zona + durasi di builder) pakai `RideCompDialog`, isi `ChoiceChips` tidak diubah (sudah komponen RideComp sendiri, bukan Material default — hanya *shell* dialognya yang diganti). |
| `ui-common/Dialogs.kt` **(baru)** | `RideCompDialog` (shell `AlertDialog` direskin: `shape`=`cornerRadiusCard`, `containerColor`=`colors.surface`, title+subtitle slot, tombol konfirmasi warna `accent`/`danger`) dan `RideCompBottomSheet` (shell `ModalBottomSheet` direskin: sudut atas `cornerRadiusHero`, `containerColor`=`colors.surface`, drag handle warna `divider`, judul opsional via `SectionHeader`). |
| `ui-common/FormComponents.kt` | `ConfirmDialog` (dipakai hapus rencana di `PlanDetailScreen`) kini memanggil `RideCompDialog` di dalamnya — API publik tidak berubah, pemanggil lain tidak perlu diubah. |

### 12.2 Keputusan scope (dicatat, bukan RULE-EXCEPTION)
- `RideCompDialog`/`RideCompBottomSheet` **membungkus** `AlertDialog`/`ModalBottomSheet` Material3
  (pakai parameter `shape`/`containerColor`/`dragHandle` yang sudah disediakan), bukan menulis
  ulang dari nol dengan `Dialog`/gesture handling sendiri — paling kecil risikonya (aksesibilitas,
  swipe-to-dismiss, back-handling Material tetap dipakai), tapi tampilannya sudah sesuai mockup
  yang disetujui pemilik (bukan abu-abu generik lagi).
- `TimePicker` (jam pengingat) dan `DatePicker` (tanggal event) **widget bawaannya sendiri tidak
  diubah** — hanya shell dialog di sekelilingnya yang diganti (`DatePickerDialog` Material malah
  belum disentuh sama sekali karena API `colors`-nya beda dari `AlertDialog`, akan butuh sesi
  terpisah kalau pemilik mau itu juga direskin; dampaknya kecil karena cuma dipakai untuk goal
  "Persiapan event").
- Grid zona dengan dot warna (seperti di mockup) **tidak dibuat** — `DayDialog` tetap pakai
  `ChoiceChips` existing (2 kolom) di dalam shell baru, karena keluhan utama pemilik soal "bawaan
  jelek" ada di kerangka dialognya, bukan `ChoiceChips` (yang memang sudah komponen RideComp
  sendiri). Kalau pemilik tetap mau grid+dot, itu task kecil terpisah.
- `PickerDialog` (ui-common, dipakai fitur lain di luar Latihan) **tidak disentuh** — di luar
  scope halaman Latihan yang diminta sesi ini.

### 12.3 Dependency baru
Tidak ada.

### 12.4 Checklist kode
- [x] `./gradlew ktlintCheck detekt lint test koverVerify` (seluruh proyek): ✅
- [x] `./gradlew :app:assembleDebug`: ✅
- [x] Tidak menyentuh ViewModel/use case/model domain
- [ ] Preview eksplisit untuk `RideCompDialog`/`RideCompBottomSheet` di `ui-common` — **belum
      ditambahkan**; komponennya sederhana (reskin parameter Material yang sudah ada), diverifikasi
      langsung di perangkat (§12.5) alih-alih preview statis

### 12.5 Hasil testing
- Diuji ulang di perangkat fisik yang sama (realme RMX3830, via adb):
  - Kartu "Hari ini": sekarang netral (`surface` polos), cuma angka durasi hijau + `IconTile` hati
    yang berwarna — sesuai mockup.
  - Bottom sheet "Ganti tujuan": rounded top + drag handle + judul "GANTI TUJUAN" dari `ChoiceChips`
    sendiri (tidak dobel dengan judul sheet, karena `title` sheet dibiarkan `null` di sini).
  - Dialog pilih zona (builder "Rencana baru" → Hari 2): kartu gelap senada radius sama dengan kartu
    lain, tombol "Batal"/"OK" oranye — bukan lagi abu-abu generik.
  - Dialog jam pengingat: shell sama (judul "Pengingat harian", tombol oranye), widget jam analog
    bawaan Android tetap seperti biasa (sesuai §12.2).
  - `adb logcat` setelah seluruh sesi: tidak ada `FATAL`/`AndroidRuntime`.
- Lanjutan uji (sesi sama, setelah §12.5): dibuat rencana custom "Tes Hapus" lewat builder khusus
  untuk memicu `ConfirmDialog`, lalu dicek **light theme**:
  - **`ConfirmDialog` (hapus rencana):** "Hapus rencana ini?" tampil dengan shell `RideCompDialog`
    yang sama, tombol "Hapus rencana" merah (`isConfirmDestructive = true`), "Batal" oranye;
    dikonfirmasi beneran menghapus, tidak ada crash.
  - **Light theme** (Setelan → Tampilan → Terang): kartu & badge kontras baik (badge hijau jadi
    hijau tua di atas abu-abu terang), dialog zona jadi putih dengan tombol merah-oranye —
    terbaca jelas, tidak ada elemen yang hilang/pudar.
  - Dibalik lagi ke tema Gelap setelah pengujian.
  - **Masih belum dicek:** layar 320 dp (perlu device/emulator terpisah) dan kondisi training load
    terisi (perlu beberapa hari data ride, tidak ada di akun tes).

### 12.6 Status
Diuji lengkap di perangkat fisik (dark + light theme, semua dialog/sheet termasuk `ConfirmDialog`),
tidak ada crash di seluruh sesi. Lanjut ke §13 (scope app-wide) sebelum status final — lihat §13.5.

## 13. Perluasan scope (2026-12-11, permintaan pemilik mid-sesi): semua dialog/sheet di seluruh app

Pemilik minta **semua** `AlertDialog`/`ModalBottomSheet`/`DatePickerDialog` bawaan di seluruh
aplikasi (bukan cuma Latihan) diganti pakai `RideCompDialog`/`RideCompBottomSheet`. Disurvei dulu
(`grep` seluruh modul) sebelum eksekusi — ternyata cuma ada **4 titik lagi** di luar yang sudah
dikerjakan di §12, jadi langsung dikerjakan di branch yang sama (bukan task terpisah).

### 13.1 Titik yang diganti
| File | Komponen | Keterangan |
|---|---|---|
| `feature-ride/DataPagesEditorScreen.kt` | `MetricSheet` | `ModalBottomSheet` → `RideCompBottomSheet` dengan `title` (judul manual `Text` dihapus, dobel padding horizontal yang sebelumnya tidak sengaja ada di `Column` dalamnya ikut dirapikan) dan `containerColor` tetap `surfaceRaised` (dipertahankan — chip belum terpilih perlu kontras terhadap `surface`, lihat komentar existing). |
| `feature-training/ShareCardUi.kt` | `CustomizeSheet` | `ModalBottomSheet` → `RideCompBottomSheet`, `containerColor` tetap `colors.bg` (dipertahankan sesuai kode asli). |
| `feature-training/TrainingUi.kt` | `DatePickerDialog` (tanggal event "Persiapan event") | **Widget kalender Material tidak diganti** (beda API dari `AlertDialog`, lihat §12.2), tapi `shape`+`colors` (via `DatePickerDefaults.colors(containerColor=...)`) diterapkan, dan tombol "Simpan" diwarnai `accent` + ditambah tombol "Batal" yang sebelumnya tidak ada (gap kecil dari kode asli, ikut diperbaiki). |
| `ui-common/FormComponents.kt` | `PickerDialog` | **Tidak dipakai di mana pun saat ini** (grep seluruh app: 0 pemanggil) — tetap direskin (`shape`+judul `cardTitle`) untuk konsistensi kalau dipakai nanti, tidak lewat `RideCompDialog` karena pola interaksinya beda (list yang memilih sendiri, tanpa tombol konfirmasi terpisah). |

`RideCompBottomSheet` ditambah parameter `containerColor` (default `colors.surface`, bisa di-override) supaya dua kasus di atas yang sengaja pakai warna beda tetap bisa.

### 13.2 Checklist kode
- [x] `./gradlew ktlintCheck detekt lint test koverVerify` (seluruh proyek): ✅
- [x] `./gradlew :app:assembleDebug`: ✅
- [x] Tidak ada dialog/bottom sheet Material bawaan lagi di `:feature-ride`/`:feature-training` selain widget kalender/jam bawaan Android yang memang di luar scope (lihat §12.2)

### 13.3 Dependency baru
Tidak ada.

### 13.4 Hasil testing (perangkat fisik, realme RMX3830)
- **Halaman data → ganti metrik** (`Setelan → Profil aktivitas → Road → Halaman data → tap kotak`):
  sheet tampil dengan judul "GANTI METRIK KOTAK 1", tidak ada padding dobel, chip & list metrik
  normal.
- **Bagikan → Kustomisasi** (`Riwayat → aktivitas → Bagikan sebagai gambar → ikon kustomisasi`):
  sheet tampil dengan `containerColor` gelap polos seperti sebelumnya, semua switch/chip jalan.
- **Tanggal event** (`Latihan → Ganti tujuan → Persiapan event`): kalender gelap senada, tombol
  "Batal"/"Simpan" oranye.
- `adb logcat` di seluruh sesi pengujian §12–13: tidak ada `FATAL`/`AndroidRuntime`.
- **Belum dicek:** `PickerDialog` (tidak ada pemanggil di app saat ini, tidak bisa dipicu dari UI).

### 13.5 Status
Semua dialog/bottom sheet aplikasi yang benar-benar terpakai sudah diganti dan diuji di perangkat
fisik (dark + light theme), tanpa crash. Lanjut ke §14 (feedback isi sheet "Ganti tujuan") sebelum
status final.

## 14. Revisi isi "Ganti tujuan" (2026-12-11) — feedback: "masih jelek"

Shell sheet-nya (§12) sudah benar, tapi isinya cuma `ChoiceChips` polos (4 kotak teks rapat tanpa
ikon/deskripsi) — balik ke arah mockup awal (icon tile + judul + subjudul per opsi, baris disorot
oranye saat terpilih) yang sebelumnya belum sempat diimplementasikan untuk bagian ini (diterapkan
untuk `PlanDayRow`, tapi lupa untuk `GoalSheet`).

### 14.1 Perubahan
- `TrainingUi.kt`: `GoalSheet` tidak lagi memanggil `ChoiceChips` — baris baru `GoalOptionRow` per
  tujuan (`IconTile` + judul `bodyStrong` + subjudul `caption`, baris terpilih dapat background
  `accentTint` + border `accent`, pakai `Modifier.selectable` untuk aksesibilitas radio group).
  Ikon dipakai ulang dari `ui-common` (tidak ada aset baru): `ic_heart` (ketahanan), `ic_power`
  (performa), `ic_tune` (turun berat badan — tidak ada ikon timbangan di set existing, ini
  pilihan terdekat, dicatat sebagai keputusan saya), `ic_flag` (persiapan event).
- `strings.xml` (en+id): 4 string subjudul baru (`training_goal_*_hint`), satu baris penjelasan
  singkat per tujuan.

### 14.2 Checklist kode
- [x] Tanpa aset ikon baru (reuse existing)
- [x] `./gradlew ktlintCheck detekt lint test koverVerify :app:assembleDebug`: ✅
- [x] Tidak menyentuh ViewModel/use case

### 14.3 Hasil testing
Diuji di perangkat fisik (realme RMX3830): sheet "Ganti tujuan" sekarang tampil 4 baris dengan ikon
+ judul + subjudul, baris "Naikin performa" (lagi dipilih) disorot border oranye. Pilih "Persiapan
event" membuka date picker seperti biasa, tanpa crash. `adb logcat`: tidak ada `FATAL`/
`AndroidRuntime`.

### 14.4 Status
Diterapkan dan diuji di perangkat. Lanjut ke §15 (follow-up track-sketch Riwayat) sebelum status
final.

## 15. Follow-up Fase 18 dikerjakan: track-sketch asli di kartu Riwayat (2026-12-11)

Di luar scope awal T18.2 (ini folder Riwayat/`:feature-history`, bukan Latihan), tapi pemilik minta
dikerjakan di branch yang sama. Follow-up lama dari T18.1 ("Riwayat/Rute: track-sketch/peta nyata,
bukan placeholder" — `docs/MEMORY.md`) — bagian Riwayat diselesaikan di sini; **Rute masih
placeholder** (tidak diminta, tetap follow-up terbuka).

### 15.1 Kenapa bukan sekadar "pasang `TrackSketch`"
`TrackSketch` sudah ada sejak Fase 11 (dipakai di detail ride & segment editor), tapi jalur
detail-nya (`LoadActivityAnalysisUseCase` → `LoadRideChartUseCase`) membaca **semua** sample ride
dari DB lalu men-downsample di app (bucket-averaging di memori) — cocok untuk satu layar detail,
tapi kalau dipakai per-kartu di list Riwayat yang discroll, tiap kartu akan baca seluruh track
ride-nya sendiri (bisa ribuan baris untuk ride berjam-jam) → melanggar DATA-04/anggaran performa HP
low-end. Jadi dibuat jalur baru yang murah: agregasi dilakukan **di database** (SQL `GROUP BY`
dengan bucket waktu + `AVG(lat)`/`AVG(lon)`), bukan di Kotlin.

### 15.2 Perubahan (Clean Architecture, semua layer)
| Layer | File | Perubahan |
|---|---|---|
| `:core` (domain) | `repository/ActivityRepository.kt` | Interface baru `ActivityRoutePreviewRepository` (dipisah dari `ActivityRepository` yang sudah pas di limit 20 fungsi/`TooManyFunctions`, pola sama seperti `ActivityDayRepository` existing) + model `RoutePoint(latDeg, lonDeg)`. |
| `:core` (domain) | `usecase/LoadRoutePreviewUseCase.kt` (baru) | Use case tipis, panggil repository, default `maxPoints = ActivityConfig.ROUTE_PREVIEW_MAX_POINTS`. |
| `:core` (config) | `config/RideConfig.kt` | Konstanta baru `ROUTE_PREVIEW_MAX_POINTS = 40` (jauh lebih kecil dari `CHART_MAX_POINTS = 300` milik layar detail — kartu cuma setinggi beberapa cm). |
| `:data` | `db/dao/TrackPointDao.kt` | Query baru `getRoutePreview(activityId, bucketMs)`: `AVG(lat)`/`AVG(lon)` di-`GROUP BY (t / bucketMs)` — satu scan agregat, bukan baca semua baris ke Kotlin. Divalidasi Room KSP saat compile (sintaks SQL benar). |
| `:data` | `repository/ActivityRoutePreviewRepositoryImpl.kt` (baru) | Hitung `bucketMs` dari `count(activityId)` (perkiraan durasi, ~1 sample/detik) lalu panggil DAO. |
| `app/di` | `DataModule.kt`, `UseCaseModule.kt` | Daftarkan `ActivityRoutePreviewRepositoryImpl`/`LoadRoutePreviewUseCase` (pola sama dengan binding existing). |
| `:feature-history` | `viewmodel/RoutePreviewViewModel.kt` (baru) | ViewModel kecil per-kartu (pola sama `RideResultsViewModel`/`NewRecordsViewModel` di `:feature-training`): load sekali per `activityId`, tidak observe/flow karena data ride yang sudah selesai tidak berubah. |
| `:feature-history` | `di/HistoryFeatureModule.kt` | Daftarkan `RoutePreviewViewModel` dengan `parametersOf(activityId)`. |
| `:feature-history` | `ui/HistoryScreen.kt` | `ActivityCard`: `Box` placeholder statis → `RideTrackPreview(activityId)` — composable baru yang me-load `RoutePreviewViewModel` per kartu (key `"routePreview$activityId"`, sama pola `koinViewModel` per-row yang sudah ada di app), render `TrackSketch` kalau `points.size >= 2`, **tetap pakai placeholder abu-abu netral** untuk ride indoor/tanpa fix GPS (bukan dihapus, tetap fallback). |
| `strings.xml` (en+id) | `history_track_description` baru (content description aksesibilitas untuk `TrackSketch`). |

### 15.3 Checklist kode
- [x] Clean Architecture dijaga: `:core` tidak bergantung ke `:data`/Android; `RoutePoint` adalah tipe
      `:core` murni (bukan `MapPoint` dari `ui-common` — konversi ke `MapPoint` terjadi di
      `RoutePreviewViewModel`, lapisan presentation, sama seperti `toRoute()` existing di
      `ActivityDetailViewModel`)
- [x] Tanpa magic number baru di luar token/konstanta (`ROUTE_PREVIEW_MAX_POINTS` satu tempat di
      `ActivityConfig`)
- [x] Tidak ada migrasi skema DB (tidak ada kolom/tabel baru — murni query baca dari `track_points`
      yang sudah ada)
- [x] `TooManyFunctions` (detekt) diatasi dengan pola existing (`ActivityDayRepository`), bukan
      menaikkan threshold
- [x] `./gradlew ktlintCheck detekt lint test koverVerify :app:assembleDebug` (seluruh proyek): ✅
- [ ] **Belum ada unit test baru** untuk `ActivityRoutePreviewRepositoryImpl`/query SQL-nya — proyek
      belum punya pola test Room ber-DB-in-memory untuk repository lain yang bisa ditiru cepat;
      Room KSP memvalidasi sintaks query saat compile, dan hasilnya diverifikasi manual di
      perangkat fisik (§15.4), tapi ini **gap**, dicatat sebagai follow-up kalau pemilik mau
      ditambah unit test repository.

### 15.4 Hasil testing (perangkat fisik, realme RMX3830)
- Tab **Riwayat**: 3+ kartu ride discroll, semua menampilkan garis jalur asli (bukan placeholder
  abu-abu) sesuai data GPS ride masing-masing.
- `adb logcat` di seluruh sesi: tidak ada `FATAL`/`AndroidRuntime`.
- **Belum dicek:** ride indoor/tanpa GPS (fallback placeholder) — tidak ada ride indoor di akun tes
  sesi ini; secara kode jalurnya jelas (`points.size < 2` → placeholder tetap tampil, sama logikanya
  dengan cek yang sudah ada di `TrackSketch`/`RouteSketch` detail screen yang sudah terverifikasi
  sebelumnya).
- Performa scroll: tidak terasa jank di device nyata untuk history 3 ride pendek (2–9 menit); **belum
  diuji dengan ride berjam-jam atau riwayat puluhan ride** sekaligus discroll cepat — risiko utama
  query ini (`COUNT(*)` + agregasi) ada di ride yang sangat panjang, meski desainnya sudah
  mengaggregasi di DB bukan di app memory.

### 15.5 Keamanan
Tidak relevan — tidak ada input eksternal baru, query dibatasi `activityId` milik ride yang sudah
tersimpan di perangkat sendiri.

### 15.6 Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada. Follow-up Fase 18 untuk kartu **Rute** (`:feature-routes`) sengaja **tidak** ikut
dikerjakan — pemilik hanya minta bagian Riwayat; dicatat tetap terbuka di `docs/MEMORY.md`.

### 15.7 Status
Diimplementasi dan diuji di perangkat fisik, tidak ada crash. Lanjut ke §16 — pemilik eksplisit
minta kartu Rute (dan setelah itu Riwayat) pakai peta tile beneran, bukan `TrackSketch`, meski sudah
diingatkan soal risiko performa.

## 16. Peta tile beneran di kartu Rute & Riwayat (2026-12-11) — keputusan pemilik eksplisit

Pemilik ditanya eksplisit: `TrackSketch` ringan (konsisten, aman performa) vs peta tile beneran
(`MapLibre` snapshot, lebih berat per kartu, risiko lag di list yang discroll di HP low-end).
**Pemilik pilih peta tile beneran untuk Rute**, lalu minta hal yang sama juga diterapkan ke kartu
Riwayat. Dicatat di sini sebagai keputusan pemilik yang disengaja dengan risiko yang sudah
disampaikan (bukan rekomendasi saya), per `docs/reports/DECISIONS.md` seharusnya dicatat juga.

### 16.1 Kenapa bukan `RouteMap` interaktif per kartu
`RouteMap`/`MapView` live (interaktif, dipakai di layar detail) terlalu berat untuk dipasang
berkali-kali dalam satu `LazyColumn` — tiap instance punya siklus hidup MapLibre sendiri. Dipakai
`rememberRouteSnapshot` (sudah ada sejak Fase 11 untuk share card): render sekali jadi bitmap statis
off-screen, bukan widget peta hidup. Komponen ini sudah didesain untuk dibatalkan saat composable-nya
keluar dari komposisi (kartu discroll keluar layar) — jadi tidak ada snapshotter yang terus jalan
untuk baris yang tidak terlihat.

### 16.2 Perubahan
| Fitur | File | Perubahan |
|---|---|---|
| `:feature-routes` | `viewmodel/RouteSnapshotPointsViewModel.kt` (baru) | Load titik rute sekali per kartu (`GetRoutePointsUseCase` — titik rute sudah disederhanakan `RouteConfig.SIMPLIFY_TOLERANCE_M` saat impor GPX, jadi beda dengan track ride: baca semua titik per kartu di sini **aman**, tidak seperti ride). |
| `:feature-routes` | `viewmodel/RoutesViewModels.kt` | `RoutesViewModel` tambah `observeMapTiles: ObserveMapTilesUseCase` → expose `mapSource: StateFlow<MapSource>` (pola sama `ActivityDetailViewModel`). |
| `:feature-routes` | `ui/RoutesScreen.kt` | `RouteCard` → `RouteCardMap` baru: `rememberRouteSnapshot` + gambar `snapshot.line` di atas gambar peta pakai `Canvas` (awalnya kelupaan, baru ditambah setelah ditinjau — tanpa ini kartu cuma nampilin peta polos tanpa jalur). Fallback ke `TrackSketch` kalau `!mapSource.hasTiles` (offline tanpa cache/region), fallback ke placeholder netral kalau titik < 2. |
| `:feature-history` | `viewmodel/HistoryViewModel.kt` | Tambah `observeMapTiles: ObserveMapTilesUseCase` → `mapSource: StateFlow<MapSource>`, pola identik. `@Suppress("LongParameterList")` (7 use case independen, tidak ada pengelompokan alami — detekt `LongParameterList` threshold 7). |
| `:feature-history` | `ui/HistoryScreen.kt` | `RideTrackPreview`: dari `TrackSketch` selalu → sekarang pola sama persis dengan `RouteCardMap` (snapshot + garis + fallback bertingkat sama). |

### 16.3 Checklist kode
- [x] `./gradlew ktlintCheck detekt lint test koverVerify :app:assembleDebug` (seluruh proyek): ✅
- [x] Test unit `RoutesViewModelsTest`/`HistoryViewModelsTest` diperbarui (constructor baru)
- [x] Tidak ada migrasi skema DB baru
- [ ] Belum ada pengukuran performa scroll yang presisi (profiler) — hanya diverifikasi "tidak ada
      crash" + pengamatan visual di device fisik, bukan systrace/macrobenchmark

### 16.4 Hasil testing (perangkat fisik, realme RMX3830)
- **Rute**: 3 kartu (online tiles) menampilkan peta jalan + garis rute oranye, snapshot muncul
  bertahap (render async, beberapa kartu butuh ~1–3 detik baru muncul, sebelumnya placeholder
  netral polos selama itu — tidak ada flicker/crash).
- Layar **detail Rute** (live `RouteMap` interaktif) tetap normal — tidak ada regresi.
- **Riwayat → Aktivitas**: kartu ride menampilkan peta + garis oranye, sama seperti Rute.
- `adb logcat` sepanjang pengujian: tidak ada `FATAL`/`AndroidRuntime`.
- **Belum diuji:** mode offline (fallback `TrackSketch`, logikanya sama dengan yang sudah
  diverifikasi di layar detail ride existing, tapi belum dipicu manual di sesi ini), scroll cepat di
  riwayat/rute dengan puluhan+ item sekaligus (indikasi jank hanya dari pengamatan 3 kartu, bukan
  stress test), dan efek baterai/sinyal data dari snapshot tile berulang.

### 16.5 Keamanan
Tidak relevan.

### 16.6 Penyimpangan dari spesifikasi / RULE-EXCEPTION
**RULE-EXCEPTION:** `docs/phase/phase18-ui-redesign/T18.3-redesign-rute/PLAN.md §2.1` dan komentar
kode asli `RoutesScreen.kt` eksplisit bilang peta tile per kartu "costly on battery/data — out of
scope". Diubah atas keputusan pemilik eksplisit setelah risikonya disampaikan (§16 pembuka) — dicatat
sebagai **D-175** di
[`docs/reports/decisions/phase18-ui-redesign.md`](../../../reports/decisions/phase18-ui-redesign.md).

### 16.7 Status
Diimplementasikan dan diuji di perangkat fisik, tidak ada crash. Lanjut ke §17 (kartu ringkasan
bulan ini) sebelum status final.

## 17. Redesign kartu "Ringkasan bulan ini" (2026-12-11)

Kartu `MonthCard` (`HistoryScreen.kt`) sebelumnya `RideCompCard` + `Row` tiga `MonthStat` ad hoc
(label+value manual, unit disambung string manual — ini sumber celah pembungkusan teks di layar
sempit, dicatat di audit T13.1 #2). Diganti pakai **`StatGrid`** (`ui-common`, komponen yang sama
dipakai di Latihan "MINGGU INI"): grid 3 kolom dengan divider tipis, `StatItem.unit` menampilkan
satuan kecil di samping angka alih-alih disambung manual ke teks — otomatis lebih konsisten dan
menutup celah pembungkusan itu tanpa logika tambahan. `MonthStat` (fungsi lokal) dihapus karena
sudah tidak dipakai.

### 17.1 Checklist kode
- [x] Reuse komponen existing (`StatGrid`/`StatItem`), tidak bikin komponen baru
- [x] `./gradlew ktlintCheck detekt lint test koverVerify :app:assembleDebug`: ✅
- [x] Tidak menyentuh ViewModel/model

### 17.2 Hasil testing
Diuji di perangkat fisik (realme RMX3830): kartu tampil dengan label uppercase "RINGKASAN BULAN
INI" + grid 3 kolom (jarak/ride/tanjakan) dengan divider, satuan kecil di sebelah angka. Tidak ada
crash di `adb logcat`. **Belum dicek:** layar 320 dp (celah T13.1 #2 yang jadi alasan perubahan ini
seharusnya membaik, tapi belum diverifikasi visual langsung di lebar itu).

### 17.3 Status
Diimplementasikan dan diuji di perangkat fisik, tidak ada crash. **Menunggu konfirmasi final
pemilik** sebelum merge ke `main` — sisa item lama yang belum dicek: layar 320 dp (termasuk kartu
ini), kondisi training load terisi, ride indoor, unit test repository
`ActivityRoutePreviewRepositoryImpl`, performa dengan riwayat/rute yang jauh lebih banyak.
