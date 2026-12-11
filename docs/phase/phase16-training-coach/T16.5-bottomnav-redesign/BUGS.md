# BUGS — T16.5

## BUG-sensors-screen-text-clip — Teks berimpitan di layar Sensor (§4 kartu "Hanya sensor Bluetooth…")
Status: open (pre-existing, di luar lingkup T16.5)
Ditemukan di: audit tap target 320 dp T16.5, saat memotret `sensors` dengan `scripts/screens/capture.sh` di HP uji (density override 320 dp).
Catatan: `SensorsScreen.kt` tidak disentuh task ini (`git diff --stat` dikonfirmasi kosong untuk file itu); direproduksi dua kali di capture yang sama, jadi bukan artefak alat tangkap layar. Perlu task perbaikan terpisah (bukan bagian BottomNav redesign).

## BUG-pre-ride-gps-waiting-text-overlap — Teks "Mencari sinyal GPS" berimpitan dengan lingkaran di 320 dp
Status: open (pre-existing, di luar lingkup T16.5)
Ditemukan di: audit yang sama, layar `pre_ride` saat GPS `Searching` di 320 dp.
Catatan: `GpsWaiting()` di `PreRideScreen.kt` tidak diubah task ini (diff hanya menambah parameter `onOpenSensors` + satu `LinkText` di `Checklist()`, bagian berbeda dari komposabel ini).

## BUG-fab-content-overlap — Konten paling bawah ketutup FAB Ride di semua layar BottomNav
Status: superseded oleh REDESIGN-fab-flat di bawah (D-168) — akar masalahnya (FAB naik di atas bar) sudah tidak ada lagi.
Ditemukan di: uji manual sebagai user awam (sesi 2026-12-10), setelah T16.5 merge — Home, Latihan (T16.6), dan Setelan semua kena; item/teks paling bawah list tertutup separuh oleh kapsul FAB "Ride" dan tidak bisa discroll lepas karena memang item terakhir.
Akar masalah: `NavFabCapsule` di `RideCompBottomNav` (`ui-common/component/Navigation.kt`) dinaikkan dengan `Modifier.offset(y = -bottomNavFabRise)` — `offset()` menggeser posisi gambar tanpa menambah ukuran layout yang dilaporkan, jadi `Scaffold.innerPadding` di `RideCompApp.kt` tidak pernah menghitung bagian kapsul yang menonjol di atas bar.
Perbaikan awal: `RideCompApp.kt` menambah padding bawah ekstra sebesar `RideCompDimens.bottomNavFabRise` pada konten `NavHost` saat BottomNav tampil. Diverifikasi di perangkat fisik (gelap & terang): baris/kartu terakhir tampil penuh. Padding ekstra ini kemudian **dihapus lagi** setelah redesign di bawah (FAB tidak lagi naik di atas bar, jadi tidak perlu dikompensasi).

## BUG-fab-capsule-grey-block — Kapsul `surfaceAlt` di belakang FAB Ride terlihat sebagai blok abu-abu
Status: superseded oleh REDESIGN-fab-flat di bawah (D-168) — bukan lagi relevan setelah FAB rata di dalam bar.
Ditemukan di: review visual pemilik setelah perbaikan BUG-fab-content-overlap di atas (sesi 2026-12-10), gelap & terang.
Catatan: perbaikan awal (D-167) menghapus background kapsul tapi mempertahankan FAB naik di atas bar; pemilik lalu merasa hasilnya "kurang bagus dan natural" dan minta desain diubah total (lihat redesign di bawah).

## REDESIGN-fab-flat — FAB Ride diubah dari "naik di atas bar" jadi rata di dalam bar
Status: done (T16.10, D-168)
Konteks: setelah BUG-fab-content-overlap & BUG-fab-capsule-grey-block di atas diperbaiki, pemilik melihat hasilnya di device dan merasa kurang natural; memberi referensi tombol "+" TikTok (rata di dalam bar, kotak membulat, tanpa label) dan minta diterapkan gaya serupa.
Perubahan: `RideCompBottomNav`/`NavFabCapsule` (`ui-common/component/Navigation.kt`) diganti total — tombol Ride sekarang `NavFabButton`, rounded-square `touchTargetMin` (56dp) di dalam `Row` yang sama seperti `NavTab` lain (bukan `Box` terpisah dengan `offset()`), tanpa label (pakai `contentDescription` untuk TalkBack). `RideCompDimens.bottomNavFabSize`/`bottomNavFabRise` dihapus (tidak dipakai lagi). Perbaikan padding ekstra di `RideCompApp.kt` (BUG-fab-content-overlap) juga dihapus karena sudah tidak diperlukan.
Dampak spek: PHASE-PLAN §3 diperbarui (desain awal "FAB-style, naik di atas bar" diganti deskripsi baru).
