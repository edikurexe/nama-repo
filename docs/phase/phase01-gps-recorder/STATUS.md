# Status Fase 1 — Perekam GPS (MVP-a)

Rencana: [PHASE-PLAN.md](PHASE-PLAN.md) · Indeks: [../../MEMORY.md](../../MEMORY.md) · Aturan: [../../core/](../../core)

Format: `- [x]` done · `- [ ]` pending · `- [⏸]` blocked/ditunda. "done (no report)" = tidak ada Feature Report sendiri.

- [x] T1.1 Onboarding izin (lokasi, notifikasi, optimasi baterai) + panduan per merek HP. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.2 Profil (berat, sepeda, keliling roda, HR max, FTP, umur, jenis kelamin opsional). · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.3 Foreground service + RideEngine state machine (start/pause/resume/stop/discard). · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.4 Stream GPS 1 Hz + filter akurasi + jarak + speed. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.4b Jeda & lanjut otomatis lengkap (`12-FEATURE-SPECS.md` §1): setting ambang & durasi, tahan GPS drift, indikator "JEDA OTOMATIS", prompt diam lama, event FIT. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.5 SampleMerger 1 record/detik + DbWriter batch 5 detik + checkpoint. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.6 Recovery setelah crash/kill (banner di Home). · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.7 Elevasi (GPS/barometer), total tanjakan, grade. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.8 Layar ride: halaman data (konfigurasi default), status bar, kontrol pause/lap, layar pause. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.9 Lap manual + auto-lap jarak. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.10 Notifikasi foreground menampilkan waktu, jarak, speed (update ≤ 1 Hz) + aksi Pause. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.11 Mode layar: selalu nyala / redup otomatis / mati. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.12 Ringkasan setelah ride + simpan. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.13 Riwayat + detail (grafik speed & elevasi, downsampled). · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.14 FIT writer + export (share / simpan) + GPX export. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.15 Layar bantuan "Upload ke Strava manual". · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [ ] T1.16 Baseline Profile untuk cold start. *(Ditunda: butuh perangkat/emulator + dependency macrobenchmark — D-23.)* · Status: pending · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.17 Unit test: haversine, filter GPS, auto-pause (termasuk GPS drift & tanjakan pelan), elevasi histeresis, FIT writer. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.18 Pengingat minum & makan (§2). · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)
- [x] T1.19 Mode baterai kritis otomatis 20/10/5% + FIT darurat (§3), dengan `BatteryLevelSource` fake untuk test. · Status: done · [Report](T1.1-T1.19-gps-recorder/REPORT.md)

**Laporan keamanan/pengukuran**
- [phase1-osv-scan.txt](../../reports/security/phase1-osv-scan.txt)
