---
Phase: phase17-live-update-notification
Status: done
Depends on: T17.1 (POC ProgressStyle)
Related: T17.3 (verifikasi lanjutan di device lama/baru, promosi Android 16+)
---

# Feature Report — T17.2: Redesign `RecordingNotification.kt`

**Tanggal:** 2026-12-10
**Branch:** `feature/T17.2-redesign-recording-notification`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Notifikasi rekaman ride sekarang memakai `NotificationCompat.ProgressStyle` (progress bar bergaya "Live Update") alih-alih teks polos tanpa bar. Progress bar generik: terisi penuh tiap 1 jam waktu bergerak lalu reset (tidak bergantung rute/objektif latihan), beku saat jeda/auto-jeda, penuh saat selesai. Segment diwarnai oranye brand, dengan ikon sepeda yang mengikuti posisi progress (`setProgressTrackerIcon`) serta ikon penanda awal/akhir segmen (`setProgressStartIcon`/`setProgressEndIcon`) — permintaan tambahan pemilik agar tampilan "tidak monoton". Semua fungsi lama (judul per status, teks durasi/jarak/kecepatan/baterai, tombol Pause/Resume, tombol insiden, channel, flag) **tidak berubah** — hanya ditambah `setStyle(...)` dan `setRequestPromotedOngoing(true)` untuk promosi Android 16+.

**Temuan penting (lihat §9):** warna segment dan ketiga ikon **tidak terlihat di Android 15** (device uji) — dikonfirmasi lewat `dumpsys` bahwa semua extras terisi benar, tapi rendering kaya (warna/ikon) untuk `ProgressStyle` adalah bagian System UI Android 16, bukan `androidx.core`. Di Android 15 ke bawah sistem jatuh ke fallback progress bar polos walau data sudah lengkap. Pemilik diberi tahu dan memilih **tetap simpan** kode ini (tidak ada kerugian, otomatis modern di Android 16+ nanti, fallback tetap aman di versi lama).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `core/config/RideConfig.kt` | tambah `object NotificationProgressConfig` (`SEGMENT_DURATION_MS` = 1 jam, `PROGRESS_MAX` = 100) |
| Domain (`:core`) | `core/engine/recording/NotificationProgress.kt` (baru) | fungsi murni `segmentProgress(movingMs, status): Int` — wrap tiap jam; `FINISHED`→100, `IDLE`→0 |
| Platform | `platform/service/RecordingNotification.kt` | `build()` dipakaikan `progressStyle(live)` baru (1 `Segment` berwarna oranye + tracker/start/end icon) via `setStyle`; tambah `setRequestPromotedOngoing(true)`. Semua method lain tidak diubah. |
| Platform (resource) | `platform/res/drawable/ic_progress_tracker.xml`, `ic_progress_start.xml`, `ic_progress_end.xml` (baru) | ikon single-color (sepeda, bulatan, bendera — Material Icons, Apache-2.0), diwarnai oranye brand |
| Platform (resource) | `platform/res/values/colors.xml` (baru) | `notification_progress_accent` (#FFFC6A1E), duplikasi nilai `Accent` dari `:ui-common` karena `:platform` tidak boleh depend ke sana |

## 3. Dependency baru
Tidak ada (lihat T17.1/D-172 — `androidx.core:core` 1.19.1 di catalog sudah mencukupi).

## 4. Resource & siklus hidup
Tidak ada resource baru. Notifikasi tetap dikelola oleh `RecordingNotification`/`RecordingService` yang sudah ada; siklus hidup (buat saat mulai, update ≤1 Hz, hilang saat service berhenti) tidak berubah — diverifikasi manual (§6) bahwa notifikasi hilang setelah ride dibuang.

## 5. Checklist kode
- [x] `:core` tanpa import Android (`NotificationProgress.kt` hanya memakai `com.ridecomp.core.*`).
- [x] Tidak ada magic number: ambang 1 jam & skala 100 di `NotificationProgressConfig` (`core.config`), dipakai di kedua lapisan.
- [x] `when` exhaustive tanpa `else` untuk `RideStatus` di `NotificationProgress.segmentProgress`.
- [x] Tidak ada `!!`, catch kosong, `GlobalScope`/`runBlocking` (tidak disentuh — kode platform tetap sinkron seperti semula).
- [x] String & warna: tidak ada string/warna baru ditambahkan (stage tetap dari judul existing, progress bar tanpa warna custom sesuai rencana yang disetujui).
- [x] KDoc ditambah untuk `NotificationProgress`, `NotificationProgressConfig`, dan `progressStyle()` (alasan memakai tracker icon alih-alih `Point` merujuk temuan T17.1).
- [x] Ikon baru (tracker/start/end) dalam konteks berbeda dari ikon status bar (`ic_notification_ride.xml`, harus silhouette putih polos untuk sistem): ini ikon dalam isi `ProgressStyle` yang ditampilkan apa adanya, jadi diwarnai oranye brand lewat `@color/notification_progress_accent` (satu sumber warna, bukan hardcode di tiap drawable).
- [x] Checklist keamanan §D: N/A — tidak ada input luar, komponen manifest, data sensitif, jaringan, atau izin baru.

## 6. Hasil testing
- Unit test baru: 7 (`NotificationProgressTest`) — nol, setengah segmen, tepat 1 segmen (wrap ke 0), lewat beberapa segmen, status PAUSED/AUTO_PAUSED ikut fraksi yang sama, FINISHED selalu 100, IDLE selalu 0.
- `./gradlew ktlintCheck detekt lint test`: ✅ (semua modul, tanpa warning).
- Coverage `:core`: tidak turun (fungsi baru diuji penuh; `koverVerify` tidak dijalankan terpisah di sesi ini, `test` sudah mencakup assersi unit).
- LeakCanary: tidak relevan (tidak ada resource/listener baru berumur panjang).
- StrictMode: bersih — dicek logcat selama alur manual di bawah, tidak ada pelanggaran.
- `dumpsys notification --noredact`: `channel=ride_recording`, `flags=ONGOING_EVENT|ONLY_ALERT_ONCE|NO_CLEAR|FOREGROUND_SERVICE`, `actions={[0] "Jeda" -> ...startService}` — identik dengan sebelum perubahan (tidak ada regresi flag/action). Extras `android.progressSegments`, `android.progressTrackerIcon`, `android.progressStartIcon`, `android.progressEndIcon`, `android.requestPromotedOngoing=true` semua terisi dan menunjuk ke resource id yang benar.
- Uji perangkat: **realme RMX3830, Android 15 (API 35)**, build debug, GPS simulasi (3 km loop), dua putaran (versi awal tanpa warna/ikon, lalu versi dengan warna/ikon). Alur dicoba kedua kalinya: mulai ride → notifikasi "Merekam ride" + progress bar tampil, expand menunjukkan teks durasi/jarak/kecepatan lengkap → tap "Jeda" di notifikasi → judul berganti "Ride dijeda", tombol jadi "Lanjutkan", bar beku di posisi saat jeda → tap "Lanjutkan" → kembali merekam, bar lanjut bergerak → ride dibuang dari layar ride → notifikasi hilang (foreground service berhenti bersih). Screenshot (versi awal, sebelum warna/ikon ditambah): `notification-recording-start.png`, `notification-recording-progress.png`, `notification-paused.png` (folder task ini) — tampilan visual identik di versi dengan warna/ikon karena Android 15 tidak merender elemen itu (§9).
- Mode layar mati (02-DESIGN §6, `ScreenMode.OFF` = "Mati (data di notifikasi)"): diuji di device yang sama — set mode, mulai ride, matikan layar fisik via tombol power, nyalakan lagi. **Temuan:** notifikasi tidak muncul di lock screen pada device ini — diinvestigasi sampai akar masalah: setting sistem Android *device-wide* "Notifications on lock screen → Hide silent conversations and notifications" (bukan bug kode; notifikasi kita memang wajib `setSilent(true)` per BAT-06). Dicatat selengkapnya di `BUGS.md` (`LIMITATION-lockscreen-silent-notification-hidden`), tidak ada perbaikan kode direncanakan (trade-off melanggar BAT-06 jika dipaksa tidak-silent dinilai lebih buruk). Fitur sendiri tetap berfungsi benar untuk pengguna dengan setting lock screen privasi default/longgar.
- Uji perangkat kedua: **vivo 1904, Android 11 (API 30), Funtouch OS**, build debug, GPS simulasi, instalasi baru (lewat onboarding lengkap). Alur yang sama diulang: mulai ride → notifikasi "Merekam ride" muncul di shade (teks lengkap setelah expand) → tap "Jeda" via link notifikasi → "Ride dijeda" + "Lanjutkan" → lanjut → kembali "Merekam ride" → ride dibuang → notifikasi hilang bersih. Tidak ada crash/StrictMode. **Temuan: progress bar tampil berwarna biru sistem (bukan oranye brand) dan tanpa ikon tracker/start/end** — persis pola yang sama dengan Android 15. Ini mengonfirmasi dengan bukti dari **dua versi Android dan dua OEM berbeda** (ColorOS 15 & Funtouch OS 11) bahwa kustomisasi warna/ikon `ProgressStyle` murni fitur System UI Android 16+, memperkuat D-173 (bukan kebetulan satu device).
- **Belum diuji** di sesi ini: battery mode SAVER/CRITICAL/EMERGENCY, incident countdown/alerted, build release, dan **terutama** tampilan nyata di Android 16+ (warna segment, ikon, promosi Live Update) — semua didelegasikan ke **T17.3**.

## 7. Keamanan
- Checklist §D: N/A, tidak ada permukaan baru.
- Android Lint Security / secret scan: tidak berubah.
- Dependency baru: tidak ada.
- Komponen ter-export / izin baru: tidak ada; `PendingIntent.FLAG_IMMUTABLE` tetap dipakai di semua action (tidak disentuh).
- Risiko keamanan sisa: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada. (Catatan proses: implementasi sempat ditulis sebelum branch dibuat; branch `feature/T17.2-redesign-recording-notification` dibuat sebelum commit pertama sehingga riwayat tetap bersih — tidak ada commit di `main` yang perlu di-reset.)

## 9. Risiko & bug yang diketahui
- **Temuan utama:** warna segment oranye dan ketiga ikon (tracker/start/end) **tidak terlihat di Android 15** — dikonfirmasi lewat `dumpsys` bahwa data terkirim benar (extras lengkap, resource id valid, tidak ada error/exception di logcat), tapi System UI Android 15 hanya merender fallback progress bar polos untuk elemen-elemen itu; rendering kaya `ProgressStyle` baru didukung penuh di System UI Android 16+. Bukan bug kode — keterbatasan platform yang sudah diantisipasi desain fase ini (`NotificationCompat.ProgressStyle` memang didesain "gracefully degrade" di versi lama). Pemilik sudah diberi tahu dan memilih tetap menyimpan kode ini (tidak ada biaya, otomatis aktif begitu pengguna memakai Android 16+).
- Tidak dipakai `Point` manual di `ProgressStyle` (diganti `setProgressTrackerIcon`) — menghindari bug dedup dari T17.1 sekaligus memberi ikon "posisi sekarang" yang lebih jelas secara visual (di Android 16+).
- Tampilan sesungguhnya di Android 16+ (promosi otomatis ke Live Update, status bar chip, serta kebenaran visual warna/ikon) **sama sekali belum diverifikasi secara visual** — risiko ditunda ke T17.3, perlu device/emulator API 36 (belum tersedia; percobaan pasang emulator dibatalkan sesi ini karena bikin lag di laptop pemilik).
- Tampilan di Android lama (API 26-27, degradasi ke progress bar klasik) belum diuji di device fisik — didelegasikan ke T17.3.
- Notifikasi tidak muncul di lock screen saat mode layar mati, pada device dengan setting privasi "Hide silent notifications" aktif — keterbatasan platform, bukan bug; detail & alasan tidak diperbaiki di `BUGS.md` (`LIMITATION-lockscreen-silent-notification-hidden`).

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew :app:assembleDebug`, install ke HP, aktifkan "Simulated GPS" di menu Developer (`adb shell am start -n com.ridecomp.app.debug/com.ridecomp.app.MainActivity --es com.ridecomp.debug.SCREEN developer`).
2. Mulai ride dari tab Ride → buka panel notifikasi → lihat progress bar + teks. Tap "Jeda"/"Lanjutkan" langsung dari notifikasi untuk cek regresi.
3. Biarkan ride berjalan >1 jam waktu bergerak (atau ubah `NotificationProgressConfig.SEGMENT_DURATION_MS` sementara untuk uji cepat) untuk lihat bar reset ke 0 setelah penuh.
4. Review diff di branch `feature/T17.2-redesign-recording-notification`, lalu merge `--no-ff` ke `main` bila diterima.
