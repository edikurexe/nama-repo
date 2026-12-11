# Rencana Fase 2 — Sensor BLE, keselamatan & backup (MVP-b)

Status & checklist: [STATUS.md](STATUS.md) · Indeks: [../../MEMORY.md](../../MEMORY.md)

**Judul di roadmap:** Fase 2 — Sensor BLE (MVP-b)

**Hasil/tujuan:** HR, speed/cadence, power; profil aktivitas; deteksi insiden + SMS darurat; backup & restore
**Status saat dokumen ini dibuat:** ✅ Selesai (17/17)

## Daftar task (disalin dari roadmap)
- [x] T2.1 Layar Sensor: scan (filter service), pairing, simpan, lupakan, baterai sensor.
- [x] T2.2 Parser HR, CSC, CP + unit test lengkap (`04-INTEGRATIONS.md` §A.6).
- [x] T2.3 Sensor manager: auto-connect, reconnect backoff, status per sensor.
- [x] T2.4 Integrasi ke SampleMerger (prioritas sumber speed/cadence/power).
- [x] T2.5 Metrik: HR avg/max/zona, cadence avg, power 3s/10s/avg/max/NP, W/kg.
- [x] T2.6 Estimated power (label EST, tidak ke FIT).
- [x] T2.7 Kalori (urutan prioritas `05-DATA-MODEL.md` §3.10).
- [x] T2.8 Editor halaman data (pilih jumlah field & metrik).
- [x] T2.9 Peringatan sensor putus/kembali/baterai rendah.
- [x] T2.10 FIT: tambah HR, cadence, power di record/lap/session + device_info sensor.
- [x] T2.11 Grafik HR/cadence/power di detail aktivitas.
- [x] T2.12 Kontrol tombol volume (opsional, setting).
- [x] T2.13 Profil aktivitas Road/Gravel/MTB/Indoor/Commute (§4), termasuk mode Indoor tanpa GPS; pemilih profil di Pre-ride.
- [x] T2.14 Layar Keselamatan: kontak darurat (contact picker), nama pengendara, izin SMS, SMS uji (§5.1).
- [x] T2.15 `IncidentDetector` di `:core` + `AccelerometerSource` (§5.2) dengan unit test dari data rekaman/sintetis (jatuh, lubang, HP jatuh saat diam, rem mendadak).
- [x] T2.16 Alur insiden: hitung mundur layar penuh, SMS + update lokasi, retry, "Saya aman", SOS manual (§5.3).
- [x] T2.17 Backup & restore (§12): arsip `.rcbackup` streaming, opsi kata sandi (**ajukan pilihan library/parameter kripto**), pengingat backup saat app dibuka, restore atomik dengan backup darurat, validasi zip-slip/ukuran/checksum/versi skema.

## DoD
**DoD:** ride uji dengan HR strap + sensor cadence (dan power meter bila ada); data muncul benar di Strava; sensor dicabut-pasang di tengah ride tanpa merusak rekaman; uji insiden (simulasi & uji fisik aman, mis. menjatuhkan HP di atas kasur sambil bergerak) memicu hitung mundur, pembatalan berfungsi, SMS uji diterima; backup dari HP A berhasil di-restore di HP B (atau setelah uninstall-install ulang) dengan data identik.
