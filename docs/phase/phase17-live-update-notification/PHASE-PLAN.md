# Rencana Fase 17: Live Update Notification (Notifikasi Rekaman Ride)

**Status:** rencana disetujui pemilik (2026-12-10). Fase 16 sudah ditutup (D-171) — Fase 17 aktif, belum ada kode ditulis.
**Acuan:** referensi visual `Downloads/live-update-notification.JPG` (Alfagift — notifikasi tracking pengiriman bergaya "Live Update" Android); `platform/src/main/kotlin/com/ridecomp/platform/service/RecordingNotification.kt` (implementasi existing yang diganti); `docs/core/02-DESIGN.md` §6 (mode layar mati); `docs/core/09-RELIABILITY-RULES.md` (notifikasi foreground service).

---

## 1. Latar belakang & tujuan

Pemilik ingin notifikasi perekaman ride tampil lebih modern bergaya "Live Update" (progress bar + ikon tahapan), seperti notifikasi tracking pengiriman Alfagift, agar lebih enak dilihat saat ride dan — di Android 16+ — mendapat perlakuan sistem sebagai *Promoted/Live Update notification* (tampil ringkas di status bar/lock screen).

## 2. Keputusan yang sudah diambil (sesi perencanaan 2026-12-10)

1. **Mengganti total** `RecordingNotification.kt` existing, bukan menambah varian baru/toggle terpisah — semua fungsi lama (pause/resume, incident actions, battery mode, data untuk mode layar mati) wajib tetap ada.
2. **Progress bar generik ride** (bukan progress rute terencana maupun target latihan Fase 16) — dipilih karena harus selalu berlaku apa pun kondisi ride (tanpa rute aktif, tanpa objektif latihan aktif), tidak bergantung fitur lain:
   - Tahapan ride sebagai titik di progress bar: `mulai → merekam → jeda/auto-jeda → selesai`.
   - Nilai progress: durasi berjalan sesi relatif terhadap ambang waktu rolling (misal per 1 jam dianggap satu "segmen" progress, reset visual setiap ambang terlampaui) — konstanta ambang didokumentasikan di `core.config`, bukan magic number.
3. **Kompatibilitas lintas versi Android** (minSdk 26, targetSdk/compileSdk 37): pakai `NotificationCompat.ProgressStyle` dari androidx.core — API ini sendiri yang menangani degradasi tampilan di Android lama (progress bar biasa) vs promosi otomatis jadi Live Update di Android 16+. **Tidak ada branch kode manual per versi Android** kecuali POC (T17.1) menemukan kebutuhan lain.
4. Kalau `ProgressStyle` mengharuskan bump versi `androidx.core` di version catalog, itu **perlu persetujuan eksplisit terpisah** sebelum dilakukan (DEP-02) — dicatat sebagai keputusan baru di `reports/DECISIONS.md` saat terjadi.

## 3. Yang wajib dipertahankan dari implementasi lama

- Tombol aksi: Pause/Resume (`RideAction`) dan incident actions (`CANCEL`/`SEND_NOW`/`SAFE`, 12-FEATURE-SPECS §5.3).
- `setOnlyAlertOnce`, `setSilent`, channel `IMPORTANCE_LOW`, update dipanggil maks 1×/detik dan hanya saat teks berubah (BAT-06, lihat `update()` existing).
- Notifikasi ini adalah sumber data tampilan mode layar mati (02-DESIGN §6) — isi data (durasi, jarak, kecepatan, battery mode) tidak berubah, hanya gaya penyajiannya.
- `PendingIntent.FLAG_IMMUTABLE`, komponen tidak ter-export, tanpa dependency baru di luar yang sudah ada di catalog (kecuali poin 2.4 di atas, dan hanya dengan persetujuan).

## 4. Task breakdown (draft — bisa direvisi saat breakdown resmi via `writing-plans`)

- [ ] **T17.1** — Riset & POC `NotificationCompat.ProgressStyle`: cek versi androidx.core yang dibutuhkan vs yang terkunci di catalog, uji render di device Android lama (low-end, API 26-an) dan device/emulator Android 16 kalau tersedia, cek dampak ukuran APK.
- [ ] **T17.2** — Redesign `RecordingNotification.kt`: terapkan `ProgressStyle` dengan tahapan + progress generik (§2.2), pertahankan semua action & data (§3). Test unit untuk perhitungan progress (tanpa magic number, reuse `UnitFormatter`/`Clock` yang diinjeksi).
- [ ] **T17.3** — Verifikasi & uji perangkat: low-end Android lama, device/emulator baru, battery mode (SAVER/CRITICAL/EMERGENCY), incident flow (countdown/alerted), mode layar mati, LeakCanary/StrictMode, `dumpsys notification` untuk cek channel & flag.
- [ ] **T17.4** — Penutup fase: `docs/brand/` screenshot before/after, `dependencyCheckAggregate` bila `androidx.core` berubah, update STATUS/ROADMAP/MEMORY, Feature Report gabungan atau per task sesuai `10-FEATURE-CHECKLIST.md`.

## 5. Acceptance criteria (ringkas — detail di `core/07-TEST-PLAN.md` saat eksekusi)

- Notifikasi tampil benar (progress bar + tahapan + aksi) di Android 8 (API 26) dan Android 16+ (API 36+) kalau device/emulator tersedia saat T17.3.
- Tidak ada regresi: pause/resume, incident countdown/alerted/safe, battery mode, mode layar mati, update ≤1 Hz silent, semua masih berfungsi seperti sebelumnya.
- Tidak ada dependency baru ditambah tanpa persetujuan tercatat di `reports/DECISIONS.md`.
- `ktlintCheck detekt lint test koverVerify assembleDebug` + `check-docs-links.sh`/`check-status-sync.py` lulus.

## 6. Dampak data & dokumen

- Tidak ada perubahan skema DB.
- `docs/core/02-DESIGN.md` §6 perlu disebut ulang (notifikasi sumber mode layar mati) kalau format data representasi berubah bentuk saat implementasi.
- Catatan keputusan baru (versi androidx.core, pilihan progress generik) masuk `reports/DECISIONS.md` saat terjadi.
