# Status Fase 2 — Sensor BLE, keselamatan & backup (MVP-b)

Rencana: [PHASE-PLAN.md](PHASE-PLAN.md) · Indeks: [../../MEMORY.md](../../MEMORY.md) · Aturan: [../../core/](../../core)

Format: `- [x]` done · `- [ ]` pending · `- [⏸]` blocked/ditunda. "done (no report)" = tidak ada Feature Report sendiri.

- [x] T2.1 Layar Sensor: scan (filter service), pairing, simpan, lupakan, baterai sensor. · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.2 Parser HR, CSC, CP + unit test lengkap (`04-INTEGRATIONS.md` §A.6). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.3 Sensor manager: auto-connect, reconnect backoff, status per sensor. · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.4 Integrasi ke SampleMerger (prioritas sumber speed/cadence/power). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.5 Metrik: HR avg/max/zona, cadence avg, power 3s/10s/avg/max/NP, W/kg. · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.6 Estimated power (label EST, tidak ke FIT). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.7 Kalori (urutan prioritas `05-DATA-MODEL.md` §3.10). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.8 Editor halaman data (pilih jumlah field & metrik). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.9 Peringatan sensor putus/kembali/baterai rendah. · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.10 FIT: tambah HR, cadence, power di record/lap/session + device_info sensor. · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.11 Grafik HR/cadence/power di detail aktivitas. · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.12 Kontrol tombol volume (opsional, setting). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.13 Profil aktivitas Road/Gravel/MTB/Indoor/Commute (§4), termasuk mode Indoor tanpa GPS; pemilih profil di Pre-ride. · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.14 Layar Keselamatan: kontak darurat (contact picker), nama pengendara, izin SMS, SMS uji (§5.1). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.15 `IncidentDetector` di `:core` + `AccelerometerSource` (§5.2) dengan unit test dari data rekaman/sintetis (jatuh, lubang, HP jatuh saat diam, rem mendadak). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.16 Alur insiden: hitung mundur layar penuh, SMS + update lokasi, retry, "Saya aman", SOS manual (§5.3). · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)
- [x] T2.17 Backup & restore (§12): arsip `.rcbackup` streaming, opsi kata sandi (**ajukan pilihan library/parameter kripto**), pengingat backup saat app dibuka, restore atomik dengan backup darurat, validasi zip-slip/ukuran/checksum/versi skema. · Status: done · [Report](T2.1-T2.17-sensors-safety-backup/REPORT.md)

**Laporan keamanan/pengukuran**
- [phase2-osv-scan.txt](../../reports/security/phase2-osv-scan.txt)
