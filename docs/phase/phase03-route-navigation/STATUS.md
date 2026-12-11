# Status Fase 3 — Navigasi rute

Rencana: [PHASE-PLAN.md](PHASE-PLAN.md) · Indeks: [../../MEMORY.md](../../MEMORY.md) · Aturan: [../../core/](../../core)

Format: `- [x]` done · `- [ ]` pending · `- [⏸]` blocked/ditunda. "done (no report)" = tidak ada Feature Report sendiri.

- [x] T3.1 Import GPX (file picker + intent "Buka dengan"), parsing aman (SEC-IN-01..04: tanpa DOCTYPE/entity, batas ukuran & titik, validasi nilai), simplifikasi, simpan ke DB. · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.2 Daftar & detail rute (statistik, profil elevasi), "balik arah". · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.3 **Ajukan pilihan sumber tile offline** (`04-INTEGRATIONS.md` §D) ke pemilik → implementasi MapLibre + atribusi. (Dipilih: MapLibre + PMTiles, D-64.) · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.4 Manajer peta offline (unduh/impor area, hapus, ukuran). (Impor file `.pmtiles` saja; app tanpa izin internet, D-64.) · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.5 Halaman peta di layar ride: rute, posisi, jejak, north-up, follow mode. · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.6 Route tracker: proyeksi ke rute, jarak tersisa, ETA, sisa tanjakan. · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.7 Off-route & back-on-route alert (getar + suara + banner). · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.8 Mode breadcrumb tanpa tile. · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.9 Profil elevasi dengan penanda posisi di halaman tanjakan. · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.10 Unit test: proyeksi titik ke polyline, rute bersilangan/berputar, off-route timing. · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.11 `ClimbDetector` saat import + daftar tanjakan + halaman tanjakan ala ClimbPro + peringatan 500 m (§6). · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.12 `TurnDetector` saat import + peringatan belokan 150/30 m + field "Belokan berikutnya" (§7). · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)
- [x] T3.13 Unit test tanjakan & belokan dengan GPX referensi (belok 90°, hairpin, tikungan landai tanpa alert, noise GPS, rute tanpa elevasi). · Status: done · [Report](T3.1-T3.13-route-navigation/REPORT.md)

**Laporan keamanan/pengukuran**
- [phase3-osv-scan.txt](../../reports/security/phase3-osv-scan.txt)
