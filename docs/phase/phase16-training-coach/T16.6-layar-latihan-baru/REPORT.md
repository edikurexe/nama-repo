---
Phase: phase16-training-coach
Status: done
Depends on: T16.1–T16.5
Related: BUGS.md (BUG-1, fixed), T16.7 (kartu Home akan reuse state goal/plan ini)
---

# Feature Report — T16.6: Layar Latihan baru

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.6-layar-latihan-baru`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Layar "Latihan" (tab BottomNav, T16.5) diganti total: kartu "Hari ini" (jenis hari + durasi + alasan singkat), kartu "Besok" (preview, label eksplisit "bisa berubah sesuai hasil hari ini"), kartu "Review" (plan vs aktual, hanya tampil setelah hari itu settled — ada ride tercatat atau rest day diambil sesuai rencana), dan pengaturan objektif (chip 4 pilihan + date picker untuk "Persiapan event") lewat `ModalBottomSheet`. State kosong (belum pilih objektif) menampilkan ajakan "Atur tujuan latihanmu". Kartu plan terstruktur (T7.4) dan grafik Fitness/Kelelahan/Form/zona (existing, tanpa perubahan rumus) tetap di bawahnya. Tab "Latihan" di SegmentedTabs Riwayat (§11 lama) dihapus — layar ini sekarang hanya diakses dari BottomNav.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `usecase/GetTrainingDashboardUseCase.kt` (baru) | Gabung today/tomorrow plan (`DailyPlanRepository`) + review (`ReviewTrainingDayUseCase`) untuk satu profil; review disembunyikan kalau `ReviewInsight.NO_RIDE_RECORDED` (hari belum settled) — keputusan implementer, lihat D-161. |
| Presentation (`:feature-training`) | `viewmodel/TrainingViewModel.kt` | State baru: `goal`, `activeProfileId`, `todayPlan`, `tomorrowPlan`, `review`. Event baru `TrainingUiEvent.SetGoal`. Use case coach digabung jadi `TrainingCoachUseCases` (data class) supaya constructor tidak melanggar `LongParameterList` detekt. Men-generate plan (`GenerateDailyPlanUseCase`) begitu goal profil aktif terbaca/berubah — perbaikan BUG-1 (lihat BUGS.md & D-162). |
| Presentation (`:feature-training`) | `ui/TrainingUi.kt` | `TodayCard`, `TomorrowCard`, `ReviewCard`, `GoalSheet` (ChoiceChips + `DatePickerDialog` Material3, `SelectableDates` membatasi tanggal lampau — D-163), mapping `PlanReason`/`ReviewInsight`/`ComplianceStatus`/`TrainingDayType` ke string resource. |
| Presentation (`:feature-history`) | `ui/HistoryScreen.kt` | Tab "Latihan" & parameter `trainingContent` dihapus dari `HistoryTab`/`HistoryScreen`/`HistoryRoute` (§11, §3 PHASE-PLAN). |
| `app` | `di/UseCaseModule.kt`, `navigation/RideCompNavHost.kt` | DI use case baru (`GetTrainingDashboardUseCase`, `GetTrainingGoalUseCase`, `ObserveTrainingGoalUseCase`, `SetTrainingGoalUseCase` — belum ter-wire sejak T16.2); hapus `trainingContent` dari pemanggilan `HistoryRoute`. |

## 3. Dependency baru
Tidak ada. `DatePickerDialog`/`DatePicker`/`SelectableDates` dari `androidx.compose.material3` yang sudah jadi dependency.

## 4. Resource & siklus hidup
Tidak ada resource berat baru (tidak ada GPS/BLE/wakelock/service). N/A untuk tabel §1 09-RELIABILITY-RULES.

## 5. Checklist kode
Lihat `10-FEATURE-CHECKLIST.md` §②. Poin relevan: ARCH (UseCase di `:core`, ViewModel UDF murni, feature tidak impor `:data`/`:platform`) ✅; penamaan (`*UseCase`, `*ViewModel`, `*UiState`/`*UiEvent`) ✅; tanpa `!!`/magic number (ambang & label `PlanReason`/`ReviewInsight` dari enum existing T16.3/T16.4) ✅; string dari resource (UI-05) ✅; tidak ada catch kosong/`GlobalScope`/`runBlocking` ✅; collect lifecycle-aware (`collectAsStateWithLifecycle`) ✅; tidak ada perubahan skema DB (N/A migrasi).

## 6. Hasil testing
- Unit test baru: `GetTrainingDashboardUseCaseTest` (3 test: dashboard kosong, today/tomorrow terisi tanpa review, review muncul setelah ride tercatat). `TrainingViewModelTest` +3 test (tanpa goal state null, set goal lewat event, **set goal langsung generate plan hari ini** — regresi BUG-1).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ semua lulus (termasuk setelah fix BUG-1 dan `ktlintMainSourceSetFormat` untuk urutan import).
- `scripts/check-docs-links.sh` & `scripts/check-status-sync.py`: exit 0.
- Coverage `:core`: lulus `koverVerify` (ambang project), tidak ada regresi.
- LeakCanary / StrictMode: tidak ada temuan (dicek via logcat saat uji perangkat, tidak ada warning StrictMode dari kode app maupun leak).
- Uji perangkat: device fisik Android (0C73C18I221016C7, layar 720×1600), build debug, 2 sesi (sebelum & sesudah fix BUG-1). Lihat §9 & §10.

## 7. Keamanan
- Checklist §D (11-SECURITY-RULES): tidak ada input eksternal baru selain tanggal event dari `DatePicker` platform (long epoch, divalidasi `TrainingGoal.init` — `eventDateEpochMs` wajib non-null hanya untuk `EVENT_PREP`, dan sekarang dibatasi ≥ hari ini oleh `SelectableDates` di UI). Tidak ada komponen baru, tidak ada permission baru, tidak ada log data lokasi/token, tidak ada secret.
- Android Lint Security: 0 temuan (`./gradlew lint` ✅).
- Secret scan: tidak relevan (tidak ada secret ditambahkan); hook pre-commit tetap aktif saat commit.
- Dependency baru: tidak ada.
- Komponen ter-export / izin baru: tidak ada.
- Risiko keamanan sisa: tidak ada yang teridentifikasi.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada penyimpangan dari PHASE-PLAN §5. Keputusan implementer baru (didelegasikan di §10 PHASE-PLAN, dicatat di `docs/reports/decisions/phase16-training-coach.md`):
- D-161: kartu Review disembunyikan untuk `ReviewInsight.NO_RIDE_RECORDED` (hari belum settled), ditampilkan untuk status lain termasuk `REST_TAKEN`.
- D-162: `GenerateDailyPlanUseCase` sekarang juga dipicu saat goal profil aktif terbaca/berubah di `TrainingViewModel`, bukan hanya trigger simpan/hapus ride T16.3 (perbaikan BUG-1 yang ditemukan uji perangkat).
- D-163: tanggal target "Persiapan event" dibatasi ke hari ini atau setelahnya (`SelectableDates`), supaya tidak membuat target yang sudah lewat.

## 9. Risiko & bug yang diketahui
BUG-1 (ditemukan & diperbaiki dalam task ini, lihat BUGS.md) — kartu Hari ini/Besok tidak muncul sebelum fix. Status: fixed, diverifikasi ulang di perangkat. Catatan non-bug (wording "Form lagi rendah" untuk profil tanpa histori, kartu `PlanCard` T7.4 yang terasa tumpang tindih secara visual dengan kartu goal baru) dicatat di BUGS.md sebagai observasi, bukan blocker.

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew installDebug`, buka app, masuk tab **Latihan** di BottomNav.
2. Dari state kosong, tap "Atur tujuan latihanmu" → pilih salah satu objektif (selain Persiapan event) → sheet tertutup, kartu "Hari ini"/"Besok" langsung muncul (tanpa perlu merekam ride).
3. Tap "Ganti tujuan" → pilih "Persiapan event" → coba pilih tanggal sebelum hari ini (harus disabled) → pilih tanggal valid → Simpan → kartu berubah sesuai taper/build.
4. Buka Riwayat — pastikan tab "Latihan" sudah tidak ada di SegmentedTabs (tinggal Aktivitas · Rekor · Segmen).
5. Rekam ride singkat hari itu → kembali ke tab Latihan → kartu "Review" muncul membandingkan rencana vs aktual.
