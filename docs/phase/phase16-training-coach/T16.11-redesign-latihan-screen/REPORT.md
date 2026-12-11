---
Phase: phase16-training-coach
Status: done
Depends on: T16.6 (Layar Latihan baru)
Related: D-169
---

# Feature Report — T16.11: Redesign layar Latihan

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.11-redesign-latihan-screen`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Pemilik menilai layar Latihan (T16.6) terasa membosankan: semua kartu (Hari ini, Besok, Review, Pengingat, Rencana latihan) berformat sama persis, flat, tanpa hierarki visual. Brainstorming menghasilkan 3 opsi; pemilik memilih **approach B ("hero + ringkas")**: kartu "Hari ini" jadi fokus utama (hero, warna sesuai jenis hari), "Besok"/"Review" diringkas jadi baris compact, "Ganti tujuan"+"Pengingat harian" dikelompokkan sebagai satu seksi "Pengaturan" terpisah dari rekomendasi. Plus nada tulisan (`PlanReason`/`ReviewInsight`) ditulis ulang jadi lebih hangat/coach-like.

Tambahan (D-170, setelah review pemilik di device): notice "Belum ada beban latihan..." sebelumnya pakai `EmptyState` (besar, bold, center, dirancang untuk layar kosong penuh) — terasa mengganggu di tengah-tengah konten lain yang sudah terisi. Diganti kartu kecil rata kiri + ikon info (`TrainingLoadEmptyNotice`), konsisten dengan card lain.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Presentation (`:feature-training`) | `ui/TrainingUi.kt` | `TodayCard`→`TodayHeroCard` (tambah `tone = toneForDayType(dayType)`: REST→NORMAL, EASY→OK, TEMPO→ACCENT, INTERVAL→WARNING). `TomorrowCard`/`ReviewCard` (full `RideCompCard`) → `TomorrowRow`/`ReviewRow` (`ListCardRow` di dalam satu `ListCard`, `value`/`valueTone` untuk status ringkas). `ReminderCard` dibongkar jadi `ReminderRows` (`SwitchRow` + `ListCardRow` jam), digabung dengan `ListCardRow` "Ganti tujuan" di bawah `SectionHeader("Pengaturan")` — semua dalam satu `ListCard`. Tidak ada komponen/ikon baru — semua dari `:ui-common` yang sudah ada (`CardTone`, `ListCard`, `ListCardRow`, `SectionHeader`). |
| Presentation (`:feature-training`, resource) | `res/values/strings.xml`, `res/values-in/strings.xml` | 8 string `training_reason_*` + 6 string `training_review_insight_*` ditulis ulang (ID & EN) ke nada coach lebih hangat (contoh: "Form lagi rendah, hari ini easy ride." → "Form masih rendah, santai dulu dengan easy ride hari ini."). Tambah `training_settings_section` ("Pengaturan"/"Settings"). |
| Presentation (`:feature-training`) | `ui/TrainingUi.kt` (`TrainingLoadEmptyNotice`, D-170) | Ganti `EmptyState(message = training_empty)` jadi kartu kecil rata kiri (`RideCompCard` + `IconTile(ic_info)` + `Text` biasa), bukan komponen full-screen. |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
N/A — murni perubahan tampilan & string, tidak ada resource berat.

## 5. Checklist kode
- Arsitektur: perubahan di `:feature-training` (presentation), tidak menyentuh domain/data/logic (`DailyPlanEngine`/`ReviewTrainingDayUseCase` tidak diubah). ✅
- Penamaan: fungsi composable baru (`TodayHeroCard`, `TomorrowRow`, `ReviewRow`, `ReminderRows`) mengikuti pola existing. ✅
- Tidak ada magic number/string baru: semua lewat `RideCompDimens`/`stringResource`. ✅
- String UI-05: semua teks dari resource, tidak ada literal Indonesia/Inggris di kode. ✅
- `when` exhaustive tanpa `else` untuk `toneForDayType`/`toneForCompliance` (sealed enum). ✅

## 6. Hasil testing
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ semua lulus.
- `scripts/check-docs-links.sh` & `scripts/check-status-sync.py`: exit 0.
- Uji perangkat fisik (device Android 15, 720×1600 320dpi), gelap & terang:
  - Kartu "Hari ini" tampil hijau (`CardTone.OK`) untuk Easy ride, lebih menonjol dari sebelumnya.
  - "Besok" tampil sebagai baris ringkas (judul+subtitle+value), bukan card penuh terpisah.
  - Seksi "Pengaturan" (Ganti tujuan + Pengingat harian) terpisah jelas dari kartu rekomendasi, dikelompokkan dalam satu card dengan divider — konsisten gaya Setelan.
  - Tidak ada konten yang ketutup FAB (lanjutan verifikasi T16.10).
  - Copy baru ("Form masih rendah, santai dulu dengan easy ride hari ini.") tampil benar di device.
  - Notice "Belum ada beban latihan..." (D-170) kini kartu kecil rata kiri dengan ikon info, tidak lagi mendominasi layar — diverifikasi gelap & terang.
- LeakCanary: 0 Distinct Leaks (baseline awal sesi, tidak ada perubahan resource berat di task ini).
- Catatan: hanya sempat verifikasi tone EASY (hijau) di perangkat karena profil uji TSB-nya selalu rendah (default); tone TEMPO/INTERVAL/REST tidak sempat dipicu langsung di device (butuh histori/TSB berbeda), tapi mapping `toneForDayType`/`toneForCompliance` murni `when` exhaustive sederhana, konsisten dengan `dayTypeRes`/`complianceRes` yang sudah ada & teruji sejak T16.6.

## 7. Keamanan
Tidak relevan — perubahan tampilan & string UI murni, tidak menyentuh input luar/izin/komponen export.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada — redesign visual, tidak mengubah spesifikasi fungsional §5 PHASE-PLAN Fase 16 (kartu Hari ini/Besok/Review/pengaturan objektif tetap ada, cuma tata letak & warna berubah).

## 9. Risiko & bug yang diketahui
Tidak ada risiko baru diketahui. Tone TEMPO/INTERVAL/REST belum diverifikasi visual langsung di device (lihat §6) — kandidat dicek ulang pemilik saat objektif/histori ride menghasilkan hari tempo/interval nyata.

## 10. Cara menguji (untuk pemilik proyek)
1. Buka tab Latihan — pastikan kartu "Hari ini" berwarna sesuai jenis hari (hijau=easy, oranye=tempo, kuning=interval, netral=rest).
2. Scroll — pastikan "Besok" & "Review" (kalau ada) tampil ringkas satu baris, bukan card besar terpisah.
3. Pastikan ada seksi "Pengaturan" terpisah berisi "Ganti tujuan" dan "Pengingat harian".
4. Baca ulang teks alasan rekomendasi — pastikan nadanya terasa lebih hangat/personal dibanding sebelumnya.
5. Ulangi di mode terang.
