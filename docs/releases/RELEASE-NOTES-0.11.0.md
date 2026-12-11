# RideComp 0.11.0 (beta)

**Tanggal:** 2026-12-11 · Android 8.0+ · pasang langsung dari file APK

## Cara memperbarui / How to update
Ketuk **Unduh** di kartu pembaruan di Beranda, atau buka Setelan → Pembaruan aplikasi. Pasang APK baru **di atas versi lama**, jangan uninstall dulu. Ride, sepeda, dan pengaturan tetap ada.
Tap **Download** on the update card on Home, then install the APK **over the old version**. Don't uninstall first; your data stays.

Tidak yakin file mana? Pilih **arm64-v8a**. Untuk HP lama 32-bit, pilih **armeabi-v7a**.

## Perubahan / Changes

- **Redesign tampilan (Riwayat, Latihan, Rute, Setelan).** Kartu baru dengan peta tile asli (bukan placeholder), badge status/PR/segmen, dan komponen dialog/bottom sheet yang konsisten di seluruh app. Layar Latihan dapat perombakan paling banyak: rencana latihan jadi timeline per hari.
- **Layar Ride dirombak.** Kartu data field lebih flat, tombol REC/JEDA jadi pil, tombol LAP tonal. Ikon tab tengah "Ride" di bottom navigation diganti ikon Play.
- **Halaman peta detail interaktif (baru).** Tap kartu rute/riwayat untuk membuka peta hidup: zoom, recenter, ganti mode 2D/3D dengan bangunan 3D, dan garis gradient kecepatan sepanjang rute. Tanpa dependency baru.
- **Notifikasi rekaman ride tampil baru.** Progress bar bergaya `NotificationCompat.ProgressStyle` dengan ikon sepeda yang mengikuti posisi progres (efek penuh terlihat di Android 16+; fungsi lama seperti pause/resume, incident, dan channel tidak berubah).
- **Perbaikan kecil:** nilai panjang di baris Setelan tidak lagi memecah judul menjadi per huruf di layar sempit (360dp).

## Catatan / Notes
- Tidak ada perubahan skema data, jadi pembaruan dari 0.10.x aman.
- Build ini murni perubahan tampilan dan fitur baru (peta detail); logika rekaman/akurasi tidak diubah pada rilis ini.
