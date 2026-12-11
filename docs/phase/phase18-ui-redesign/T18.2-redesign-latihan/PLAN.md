---
task: T18.2
nama: "Redesign Latihan"
fase: 18
status: rencana (tahap ①) — menunggu persetujuan
dibuat: 2026-12-10
branch: feature/T18.2-redesign-latihan
mockup: docs/design/RideComp-Fase18-Mockups.figcraft (frame "2 — Latihan")
---

# T18.2 — Redesign Latihan (tahap ①: rencana)

## 1. Lingkup

File (`feature-training`, presentation layer saja):
- `ui/TrainingUi.kt` (607 baris) — layar utama: hero rencana hari ini, `FitnessCards`,
  `TrendCard`, `WeekCard`, `ZonesCard`, reminder, goal sheet.
- `ui/RecordsUi.kt` (218 baris) — kartu PR per kategori.
- `ui/PlansUi.kt` (563 baris) — editor/daftar rencana latihan.
- `ui/SegmentsUi.kt` (336 baris) — daftar segmen + PR.

**Tidak disentuh:** ViewModel, use case (`TrainingUseCases`), model (`TrainingOverview`, dll).

## 2. Perubahan per bagian

### 2.1 `TodayHeroCard` + `FitnessCards`/`TrendCard`
Sudah berupa kartu (`RideCompCard`/`CardTone`) — bukan dari nol seperti dugaan rencana Fase 18
awal. Restyle terbatas pada:
- Konsistensi spacing dengan pola baru T18.1 (`RideCompDimens.cardGap` antar elemen dalam kartu).
- `MetricCard` (Fitness/Fatigue/Form): tambah label section "FORM MINGGU INI" di atas baris 3
  metrik (pola sama seperti `MonthCard` di T18.1), tanpa mengubah warna (`color` param tetap dari
  caller berdasarkan token zona/ok/warn yang sudah ada).
- `TrendCard`: pastikan dibungkus kartu radius konsisten; tidak mengganti isi chart
  (`TrendChart.kt` existing, bukan lingkup T18.2 untuk rewrite logic chart).

### 2.2 `ZonesCard`
Styling bar distribusi zona (`ZoneBar`/`ZoneBars` existing component) dirapikan: radius antar
segmen, gap kecil antar warna (sesuai mockup "pita" bukan blok rapat) — **perubahan di
`ui-common/ZoneBars.kt`** kalau butuh prop radius/gap baru (dampak ke `ActivityDetailScreen`
power/HR zones juga — positif, konsisten, tapi perlu dicek visual di sana juga saat verifikasi).

### 2.3 `PlansUi.kt` — rencana latihan
Ide mockup: daftar 7 hari jadi kartu timeline harian (hari + ringkasan workout). Perlu dicek
struktur state (`DailyPlan` list?) saat mulai coding — kalau sudah berupa list per hari, murni
restyle row → `RideCompCard` kecil per hari dengan divider antar card (bukan satu `ListCard` besar
list style), supaya "hari ini" bisa di-highlight (`CardTone.ACCENT`) tanpa komponen baru.

### 2.4 `RecordsUi.kt` — kartu PR
Styling kartu PR per kategori: tambah `Badge` (komponen T18.1) untuk kategori/jenis PR bila
relevan (mis. "1 km", "30 dtk"), menggantikan teks biasa jika itu pola yang dipakai saat ini —
dicek konkret saat baca file utuh di tahap ②.

### 2.5 `SegmentsUi.kt`
Pola sama seperti Riwayat T18.1: daftar segmen jadi kartu (kalau belum), PR effort ditonjolkan
dengan `Badge`.

## 3. Komponen `ui-common`
Tidak ada komponen baru yang diantisipasi — pakai `Badge` (dari T18.1), `RideCompCard`, `ZoneBars`
existing. Kalau saat coding ternyata perlu (mis. "kartu hari" khusus untuk `PlansUi`), didaftarkan
di sini dulu sebelum dipakai, dicatat di report.

## 4. Pertanyaan terbuka
1. `ZoneBars.kt` dipakai juga di `ActivityDetailScreen` (HR/power zones) — perubahan radius/gap di
   situ ikut berubah. Disetujui sebagai efek positif (konsistensi), bukan regresi?
2. Perlu lihat isi `PlansUi.kt`/`RecordsUi.kt`/`SegmentsUi.kt` detail dulu sebelum janji bentuk
   akhir persis — rencana ini level tinggi, detail final ditentukan saat ② (dicatat di report jika
   berbeda dari sini).

## 5. Verifikasi (tahap ③)
Sama seperti T18.1: `ktlintCheck detekt lint test koverVerify assembleDebug`, cek visual device
(layar Latihan + Rekor + Segmen, tab di Riwayat), cek `ActivityDetailScreen` HR/power zones tidak
regresi akibat perubahan `ZoneBars`.
