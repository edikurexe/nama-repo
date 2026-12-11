# 06 — Roadmap & Task Breakdown

Kerjakan **berurutan**. **Setiap task** mengikuti alur di `10-FEATURE-CHECKLIST.md` (Rencana → persetujuan → implementasi + test → verifikasi → Feature Report). Fase selesai hanya setelah lolos Phase Gate (`10-FEATURE-CHECKLIST.md`) dan acceptance criteria di `07-TEST-PLAN.md`.

| Fase | Nama | Hasil | Status (selesai/total task) | Rencana & status |
|---|---|---|---|---|
| 0 | Fondasi | Proyek Kotlin multi-modul berjalan, tema, DB, lint & test | ✅ Selesai (13/13) | [plan](../phase/phase00-foundation/PHASE-PLAN.md) · [status](../phase/phase00-foundation/STATUS.md) |
| 1 | Perekam GPS (MVP-a) | Rekam ride GPS dengan andal, jeda/lanjut otomatis, pengingat, mode baterai kritis, simpan, export FIT | ✅ Selesai (19/20, 1 ditunda: T1.16) | [plan](../phase/phase01-gps-recorder/PHASE-PLAN.md) · [status](../phase/phase01-gps-recorder/STATUS.md) |
| 2 | Sensor BLE, keselamatan & backup (MVP-b) | HR, speed/cadence, power; profil aktivitas; deteksi insiden + SMS darurat; backup & restore | ✅ Selesai (17/17) | [plan](../phase/phase02-sensors-safety-backup/PHASE-PLAN.md) · [status](../phase/phase02-sensors-safety-backup/STATUS.md) |
| 3 | Navigasi rute | Import GPX, peta offline, off-route, info tanjakan (ClimbPro), peringatan belokan | ✅ Selesai (13/13) | [plan](../phase/phase03-route-navigation/PHASE-PLAN.md) · [status](../phase/phase03-route-navigation/STATUS.md) |
| 4 | Latihan & analisis | Personal record, segmen pribadi, beban latihan, kartu share | ✅ Selesai (9/9) | [plan](../phase/phase04-training-analysis/PHASE-PLAN.md) · [status](../phase/phase04-training-analysis/STATUS.md) · [4G](../phase/phase04g-user-guide/PHASE-PLAN.md) |
| 5 | Strava API (opsional) | Upload otomatis bila pengguna berlangganan Strava | ✅ Selesai (5/5) | [plan](../phase/phase05-strava/PHASE-PLAN.md) · [status](../phase/phase05-strava/STATUS.md) |
| 6 | iOS | Port & uji di iPhone | ⬜ Belum mulai (0/6) | [plan](../phase/phase06-ios/PHASE-PLAN.md) · [status](../phase/phase06-ios/STATUS.md) |
| 7, 9 | Fitur lanjutan, trainer & widget | Suara, kembali ke start, komponen sepeda, rencana latihan, smart trainer, widget | ✅ Selesai (7/7) | [F7 plan](../phase/phase07-advanced-features/PHASE-PLAN.md) · [F7 status](../phase/phase07-advanced-features/STATUS.md) · [F9 plan](../phase/phase09-trainer-widget/PHASE-PLAN.md) · [F9 status](../phase/phase09-trainer-widget/STATUS.md) |
| 10 | Rilis beta & masukan pengguna | Open source, rilis 0.9.0–0.9.3, galeri share, sepeda lipat, cek pembaruan, onboarding baru | ✅ Selesai (7/7) | [plan](../phase/phase10-beta-release/PHASE-PLAN.md) · [status](../phase/phase10-beta-release/STATUS.md) |
| 11 | Analisa ride, usaha terbaik, tema & peta offline | Halaman detail ala analisa (kecepatan, elevasi, HR, zona power), usaha terbaik, tema terang/gelap, peta tanpa internet (`phase/phase11-ux-analysis-maps/PHASE-PLAN.md`) | ✅ Selesai (15/15; rilis beta & MobSF digabung dengan Fase 12–13) | [plan](../phase/phase11-ux-analysis-maps/PHASE-PLAN.md) · [status](../phase/phase11-ux-analysis-maps/STATUS.md) |
| 12 | Detak jantung dari smartwatch | Jam tangan broadcast HR, pemindaian luas, panduan per merek, Wear OS (opsional), Aolon eksperimental (`phase/phase12-smartwatch-hr/PHASE-PLAN.md`) | ✅ Selesai (5/7; T12.4 & T12.5c ditunda, D-139; rilis beta & MobSF digabung dengan Fase 13) | [plan](../phase/phase12-smartwatch-hr/PHASE-PLAN.md) · [status](../phase/phase12-smartwatch-hr/STATUS.md) |
| 13 | Tampilan responsif layar kecil | Semua layar benar di 320 dp; 360 dp ke atas tidak berubah (bukti screenshot) (`phase/phase13-small-screen/PHASE-PLAN.md`) | ✅ Selesai (8/8; rilis gabungan 0.10.0, D-147) | [plan](../phase/phase13-small-screen/PHASE-PLAN.md) · [status](../phase/phase13-small-screen/STATUS.md) |
| 14 | Akurasi perhitungan fisik (power, kecepatan) | ρ udara dinamis + smoothing kecepatan adaptif, tanpa dependency baru (`phase/phase14-physics-accuracy/PHASE-PLAN.md`) | ✅ Selesai (2/2; verifikasi ride nyata dilewati atas permintaan pemilik, D-152, D-153) | [plan](../phase/phase14-physics-accuracy/PHASE-PLAN.md) · [status](../phase/phase14-physics-accuracy/STATUS.md) |
| 15 | Strava webhook & deauthorization | Endpoint webhook (syarat kenaikan kuota atlet) + deteksi revoke lebih cepat saat app dibuka, tanpa login/akun RideComp (`phase/phase15-strava-webhook/PHASE-PLAN.md`) | ✅ Selesai (2/2, D-154) | [plan](../phase/phase15-strava-webhook/PHASE-PLAN.md) · [status](../phase/phase15-strava-webhook/STATUS.md) |
| 16 | Latihan — rekomendasi & pengingat (coach) | BottomNav baru (RIDE tombol tengah, tab Latihan), rekomendasi harian berdasar objektif + CTL/ATL/TSB, pengingat lokal opt-in, review hasil vs rencana (`phase/phase16-training-coach/PHASE-PLAN.md`) | ✅ Selesai (9/9; ditutup tanpa screenshot layar baru, D-171) | [plan](../phase/phase16-training-coach/PHASE-PLAN.md) · [status](../phase/phase16-training-coach/STATUS.md) |
| 17 | Live Update Notification (rekaman ride) | Notifikasi rekaman gaya "Live Update" (progress bar + tahapan ride) via `NotificationCompat.ProgressStyle`, pertahankan semua fungsi lama (pause/resume, incident, mode layar mati) (`phase/phase17-live-update-notification/PHASE-PLAN.md`) | ✅ Ditutup (3/4; T17.3 di-skip total, D-176) | [plan](../phase/phase17-live-update-notification/PHASE-PLAN.md) · [status](../phase/phase17-live-update-notification/STATUS.md) |
| 18 | Redesign UI (Riwayat, Latihan, Rute, Setelan) | Modernisasi komponen & layout 4 halaman navigasi non-ride, palet warna tetap `RideCompColors` (`phase/phase18-ui-redesign/PHASE-PLAN.md`) | ✅ Selesai total (4/4 + revisi lanjutan) | [plan](../phase/phase18-ui-redesign/PHASE-PLAN.md) · [status](../phase/phase18-ui-redesign/STATUS.md) |
| 19 | Halaman peta detail interaktif | Klik peta kartu Rute/Riwayat → halaman full-screen MapLibre hidup: zoom, recenter, toggle 2D/3D, marker custom, garis rute gradient kecepatan (`phase/phase19-map-detail/PHASE-PLAN.md`) | ✅ Selesai (4/4; di `main`, regression check penuh lulus 2026-12-11) | [plan](../phase/phase19-map-detail/PHASE-PLAN.md) · [status](../phase/phase19-map-detail/STATUS.md) |
| 20 | Redesign layar ride & ikon Play tab Ride | Layar rekaman ride jadi kartu datar bergaya Fase 18 (tanpa bayangan/gradien/animasi), ikon tab Ride = Play (`phase/phase20-ride-screen-redesign/PHASE-PLAN.md`) | ✅ Selesai (2/2; di `main`, regression check penuh lulus 2026-12-11) | [plan](../phase/phase20-ride-screen-redesign/PHASE-PLAN.md) · [status](../phase/phase20-ride-screen-redesign/STATUS.md) |

Spesifikasi detail fitur tambahan: `12-FEATURE-SPECS.md`.

**Status fase:** ✅ selesai · 🟡 berjalan · ⬜ belum mulai (angka = task selesai/total; perbarui saat mencentang).

**Status task:** `- [x]` selesai · `- [ ]` belum dikerjakan · `- [ ] … *(Ditunda: alasan)*` ditunda. Task baru selalu ditulis sebagai `- [ ]` **sebelum** dikerjakan, dan dicentang di `STATUS.md` fasenya, di `PHASE-PLAN.md` fase bila rencana berubah, dan di `docs/MEMORY.md` saat task selesai (`10-FEATURE-CHECKLIST.md`).


---

Daftar task per fase ada di `STATUS.md` tiap folder `docs/phaseXX-…/` (dipindah dari file ini pada restrukturisasi docs). Fase 4G (panduan pengguna): [plan](../phase/phase04g-user-guide/PHASE-PLAN.md) · [status](../phase/phase04g-user-guide/STATUS.md).

## Ide lanjutan (bank ide, belum dijadwalkan)
Ide yang sudah terwujud dicentang beserta task-nya; sisanya dipindah ke fase bila dipilih pemilik.
- [x] Target zona dengan alert (T7.4b).
- [x] Pengumuman suara / TTS (T7.1).
- [x] Kembali ke titik start (T7.2).
- [x] Pelacakan komponen sepeda (T7.3).
- [x] Backup ke file (T2, backup terenkripsi).
- [x] Export file untuk platform lain (FIT/GPX, T1/T3).
- [ ] Workout/interval terstruktur langkah demi langkah (pemanasan → interval → pendinginan).
- [ ] Ghost / virtual partner (lawan ride terbaik sendiri di rute/segmen).
- [ ] Backup otomatis ke Google Drive.
- [ ] Radar belakang BLE.
- [ ] Unggah langsung ke intervals.icu dan platform lain.
