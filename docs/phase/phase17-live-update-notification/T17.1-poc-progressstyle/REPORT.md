---
Phase: phase17-live-update-notification
Status: done
Depends on: -
Related: T17.2 (redesign RecordingNotification)
---

# Feature Report — T17.1: Riset & POC `NotificationCompat.ProgressStyle`

**Tanggal:** 2026-12-10
**Branch:** (tidak ada branch/commit — POC riset, kode percobaan ditulis lalu dihapus setelah diverifikasi; tidak ada perubahan source permanen)
**Status:** Menunggu review pemilik

## 1. Ringkasan
POC untuk memastikan `androidx.core.app.NotificationCompat.ProgressStyle` bisa dipakai menggantikan `RecordingNotification.kt` (T17.2), tanpa perlu menaikkan versi dependency. Notifikasi percobaan (progress bar + teks durasi/jarak/kecepatan) berhasil diposting dan dirender di device fisik Android 15. Ditemukan satu keterbatasan: dari 3 `Point` yang ditambahkan, hanya 2 yang muncul di extras sistem — perlu diperhitungkan di desain T17.2.

## 2. Perubahan per lapisan
Tidak ada perubahan permanen. Kode POC (`ProgressStyleNotificationPoc.kt` + tombol sementara di `DevTools.kt`, debug source set) ditulis, diuji di device, lalu **dihapus** setelah screenshot & temuan didokumentasikan — sesuai sifat task riset/POC.

## 3. Dependency baru
Tidak ada. `androidx.core:core` sudah terkunci di **1.19.1** (via `androidx-core-ktx`, `gradle/libs.versions.toml`), sedangkan `ProgressStyle` tersedia sejak **1.17.0** — dikonfirmasi langsung dengan `javap` atas `core-1.19.1.aar` di cache Gradle lokal (class `NotificationCompat$ProgressStyle`, `$Segment`, `$Point`, dan method `Builder.setProgress(int,int,boolean)`, `setShortCriticalText`, `setRequestPromotedOngoing` semua ada). **Tidak perlu bump versi, tidak perlu persetujuan DEP-02 terpisah.**

## 4. Resource & siklus hidup
Tidak ada resource baru (notifikasi test dibuat & dibersihkan via channel/ID debug-only `poc_progress_style` / `9001`, tidak dipakai di kode final).

## 5. Checklist kode
Task ini riset/POC, bukan implementasi fitur — sebagian besar item ② tidak berlaku (N/A):
- [x] Tidak ada dependency baru (DEP-02 N/A).
- [x] Tidak ada resource baru yang perlu dirilis (REL-01 N/A — notifikasi POC debug-only, dihapus setelah verifikasi).
- [x] Kode POC ditulis di `app/src/debug/` (SEC-BLD-04: tidak pernah masuk release) dan sudah dihapus — tidak ada kode mati tersisa di repo.
- [x] Tidak ada input luar baru, komponen manifest baru, atau data sensitif (checklist §D minimal, sesuai disclose di rencana).

## 6. Hasil testing
- Unit test baru: tidak ada (riset, bukan logika produksi).
- `./gradlew ktlintCheck detekt lint test`: ✅ (dijalankan setelah kode POC dihapus, status repo bersih).
- Coverage `:core`: tidak berubah (tidak menyentuh `:core`).
- LeakCanary/StrictMode: tidak relevan untuk POC debug-only ini (tidak ada resource App yang berumur panjang).
- `dumpsys notification --noredact`: dikonfirmasi `channel=poc_progress_style`, `flags=ONGOING_EVENT|ONLY_ALERT_ONCE`, `extras.android.progressPoints` berisi **2** `Bundle` (bukan 3 yang ditambahkan — lihat §9).
- Uji perangkat: **realme RMX3830, Android 15 (API 35)**, build debug. Notifikasi tampil di status bar (progress bar hitam/abu, collapsed) dan saat di-expand menampilkan teks "00:12:34 · 4.2 km · 18.0 km/h" + progress bar. Screenshot: `poc-progressstyle-android15-rmx3830.png` (folder task ini).
- **Tidak diuji** di Android 16+ (API 36) — tidak ada device/emulator tersedia di sesi ini, jadi promosi otomatis ke "Live Update" (status bar chip, lock screen besar) belum terverifikasi. Dicatat sebagai item lanjutan di T17.3.

## 7. Keamanan
- Checklist §D: tidak relevan (tidak ada input luar, komponen manifest, data sensitif, jaringan, atau izin baru).
- Android Lint Security / secret scan: tidak berubah (tidak ada kode permanen ditambahkan).
- Dependency baru: tidak ada.
- Komponen ter-export / izin baru: tidak ada.
- Risiko keamanan sisa: tidak ada.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada.

## 9. Risiko & bug yang diketahui
- **Temuan POC:** dari 3 `ProgressStyle.Point` yang ditambahkan (awal segmen, titik jeda di tengah, akhir), sistem notifikasi Android 15 hanya menyimpan **2** di `extras.android.progressPoints`. Kemungkinan titik di posisi 0 (awal) atau yang bertumpuk dengan batas segmen di-dedupe oleh platform. **Perlu diselidiki ulang di T17.2** saat tahapan ride (`mulai → merekam → jeda/auto-jeda → selesai`) dipetakan ke `Segment`/`Point` sebenarnya — mungkin titik "mulai" (posisi 0) memang tidak perlu ditandai eksplisit karena progress bar sendiri sudah dimulai dari 0.
- Promosi ke Live Update (Android 16+) belum terverifikasi karena tidak ada device/emulator API 36 di sesi ini — risiko ditunda ke T17.3 (sesuai rencana fase, bukan blocker untuk lanjut ke T17.2 karena `ProgressStyle` sendiri sudah terkonfirmasi berfungsi & terdegradasi dengan baik di Android lama/menengah).

## 10. Cara menguji (untuk pemilik proyek)
POC ini sudah dihapus dari kode (sesuai sifat task riset). Untuk melihat hasilnya, cukup lihat screenshot di `docs/phase/phase17-live-update-notification/T17.1-poc-progressstyle/poc-progressstyle-android15-rmx3830.png`. Verifikasi fungsional sesungguhnya akan terjadi di T17.2 saat `RecordingNotification.kt` benar-benar diredesain dengan `ProgressStyle`.
