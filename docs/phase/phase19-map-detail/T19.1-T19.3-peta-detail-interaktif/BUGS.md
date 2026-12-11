# BUGS — T19.1–T19.3 (Fase 19)

## BUG-listcardrow-long-value — Judul baris terpecah satu huruf per baris (Setelan "Peta")
Status: fixed
Ditemukan di: uji 320/360 dp Fase 19 (RMX3830, 2026-12-11); komponen berasal dari T18.4
Diperbaiki di: branch `feature/T19.1-T19.3-map-detail`, commit `fix(ui-common): ...`

### Penyebab
Di `ListCardRow` (`:ui-common`, `Cards.kt`) kolom judul memakai `weight(1f)`, sedangkan `value` adalah `Text` tanpa batas
lebar. Di `Row`, anak tanpa weight diukur lebih dulu dengan seluruh lebar tersisa, jadi `value` panjang
("Online: Wi-Fi & data · 1 area · 21 MB") memakan hampir semua lebar dan judul ("Peta") hanya kebagian sisa beberapa dp,
sehingga terpecah per huruf.

### Perbaikan
`value` diberi `widthIn(max = lebar jendela * 0,4)` (`LocalWindowInfo`) (konstanta `VALUE_MAX_WIDTH_FRACTION`) dan `TextAlign.End`: nilai panjang
membungkus ke baris berikutnya, judul tetap mendapat sisa lebar. Nilai pendek tidak berubah.

### Verifikasi
Perangkat RMX3830, tema gelap, lebar 360 dp: "Peta" satu baris dengan nilai membungkus 2 baris; baris lain di Setelan
(Tampilan, Bahasa, Backup, Strava, Lainnya) tampil sama seperti sebelumnya. `ktlintCheck detekt lint test koverVerify assembleDebug` lulus.

## BUG-tilt-fit-clipped — Recenter dalam mode 3D / landscape memotong ujung rute
Status: fixed
Ditemukan di: regression check penuh `main` 47ea29d (RMX3830, 2026-12-11)
Diperbaiki di: commit `fix(T19.4)` pada `main` (lihat REPORT §12)

### Gejala
Di mode 3D (kamera miring) tombol "tampilkan seluruh rute" menaruh marker Mulai/Selesai di tepi layar (perspektif mengecilkan sisi jauh dan membesarkan sisi dekat). Di landscape, ruang peta pendek sehingga margin tetap membuat rute sangat kecil atau marker tertutup baris tombol.

### Perbaikan
`fitTo` memakai margin 2x saat miring (`TILTED_PADDING_FACTOR`), margin kecil (`SHORT_PADDING_PX`) plus ruang bawah untuk baris tombol di landscape (`FitInsets.isShort`). Diverifikasi di 360 dp portrait (gelap/terang) dan landscape.
