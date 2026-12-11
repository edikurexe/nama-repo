# Status Fase 11 — Analisa ride, usaha terbaik, tema & peta offline

Rencana: [PHASE-PLAN.md](PHASE-PLAN.md) · Indeks: [../../MEMORY.md](../../MEMORY.md) · Aturan: [../../core/](../../core)

Format: `- [x]` done · `- [ ]` pending · `- [⏸]` blocked/ditunda. "done (no report)" = tidak ada Feature Report sendiri.


**11A — Fondasi**
- [x] T11.1 Komponen grafik `RideChart` di `:ui-common` (angka sumbu, garis bantu, lapisan latar, sentuh-geser; tanpa library) (K3). · Status: done · [Report](T11.1-ride-chart/REPORT.md)
- [x] T11.2 Halaman detail menjadi bagian vertikal: Ringkasan → Hasil → Kecepatan → Elevasi → Detak jantung → Zona power → Lap → Ekspor. · Status: done · [Report](T11.2-detail-sections/REPORT.md)
- [x] T11.2a Perbaikan: library & opsi peta MapLibre dimuat di luar thread utama (StrictMode, temuan uji T11.2). · Status: done · [Report](T11.2a-map-strictmode/REPORT.md)
- [x] T11.2b Perbaikan: peta tidak tampil saat detail dibuka dari aplikasi dingin (regresi T11.2a). · Status: done · [Report](T11.2b-map-cold-start/REPORT.md)

**11B — Analisa**
- [x] T11.3 Analisa kecepatan: grafik + elevasi latar; Kec. rata-rata, Kec. maks, Waktu bergerak, Waktu total. · Status: done · [Report](T11.3-speed-analysis/REPORT.md)
- [x] T11.4 Rombak elevasi: grafik dengan angka bantu; Kenaikan elevasi, Elevasi maks. · Status: done · [Report](T11.4-elevation/REPORT.md)
- [x] T11.5 Analisa detak jantung (bila ada sensor HR): grafik, rata-rata/maks, waktu di zona Z1–Z5; kartu ajakan bila tanpa HR. · Status: done · [Report](T11.5-heart-rate/REPORT.md)
- [x] T11.5a Perbaikan: tautan perkiraan HR max di Profil hanya tampil bila tahun lahir terisi (temuan uji T11.5). · Status: done · [Report](T11.5a-hr-max-estimate-link/REPORT.md)
- [x] T11.6 Perkiraan zona power Z1–Z7: % waktu & rentang watt; power meter atau estimasi (berlabel "Perkiraan"), FTP profil atau perkiraan. · Status: done · [Report](T11.6-power-zones/REPORT.md)

**11C — Usaha terbaik**
- [x] T11.7 Bagian "Hasil" di detail: jumlah usaha terbaik & segmen, daftar segmen dengan PR, rekor baru. · Status: done · [Report](T11.7-results/REPORT.md)
- [x] T11.8 Usaha terbaik otomatis (K1): rekor durasi kecepatan/power dan "Simpan sebagai segmen" dari baris rekor (D-125). · Status: done · [Report](T11.8-duration-efforts/REPORT.md)

**11D — Tema**
- [x] T11.9 Setelan → Tema: Gelap · Terang · Ikuti HP, default Gelap (K2). (D-126) · Status: done · [Report](T11.9-theme-choice/REPORT.md)
- [x] T11.10 Audit & uji tampilan terang di semua layar (ride di bawah matahari, peta, grafik, share, widget). (D-127) · Status: done · [Report](T11.10-light-audit/REPORT.md)

**11E — Peta offline**
- [x] T11.11 Cache peta otomatis (yang pernah dilihat) dipakai saat sinyal hilang; Setelan ukuran & hapus cache. (D-128) · Status: done · [Report](T11.11-map-cache/REPORT.md)
- [x] T11.13 Paket peta per provinsi dari data Protomaps/OSM, di-hosting di GitHub Release proyek (skrip pemilik) (K4). (D-129; skrip + DI Yogyakarta di `maps-2026-11`, 37 provinsi oleh pemilik) · Status: done · [Report](T11.13-region-packs/REPORT.md)
- [x] T11.12 Peta wilayah otomatis: deteksi wilayah dari lokasi terakhir, tawaran unduh lewat Wi‑Fi, verifikasi, dipakai otomatis saat offline (K5). (D-130) · Status: done · [Report](T11.12-region-maps/REPORT.md)
- [x] T11.14 Batas penyimpanan, keamanan unduhan, atribusi. (D-131) · Status: done · [Report](T11.14-map-storage/REPORT.md)
- [x] T11.15 Redesign halaman Segmen baru: 3 langkah, peta, pintasan, −/+ 50 m, statistik bagian terpilih (permintaan pemilik, D-133). · Status: done · [Report](T11.15-segment-editor/REPORT.md)

Bug Fase 11: [BUGS.md](BUGS.md)

**Laporan keamanan/pengukuran**
- [phase11-osv-scan.txt](../../reports/security/phase11-osv-scan.txt)
- [phase11-field-sim.md](../../reports/security/phase11-field-sim.md)
- [phase11-release-measure.md](../../reports/security/phase11-release-measure.md)

## Urutan Fase 11 (dipindah dari STATUS.md lama)
1. **11A** T11.1 grafik → T11.2 tata letak halaman detail (wajib duluan).
2. **11B** T11.3 kecepatan · T11.4 elevasi · T11.5 detak jantung · T11.6 zona power Z1–Z7.
3. **11C** T11.7 bagian "Hasil" · T11.8 usaha terbaik otomatis (rekor durasi + tandai sprint).
4. **11D** T11.9 pilihan tema · T11.10 audit tema terang.
5. **11E** T11.11 cache peta → T11.13 paket peta per provinsi (skrip pemilik) → T11.12 peta wilayah otomatis → T11.14.

Bekerja berdua: setelah 11A selesai, 11B/11C (halaman detail) bisa paralel dengan 11D (tema) atau 11E (peta).
Setiap task wajib lolos **anggaran performa** (14-PHASE11-PLAN §8) dengan build rilis.
