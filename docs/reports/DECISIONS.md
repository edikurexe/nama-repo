# Log Keputusan (Decision Log) — indeks

> Catatan: entri baru sebaiknya menyebut referensi `Fase: phaseXX, Task: T<id>` (folder fase di `docs/`) bila relevan. Entri lama tidak diubah.

Keputusan yang diambil selama implementasi. Yang bertanda **(agent)** diambil oleh Claude Code atas delegasi pemilik proyek (2026-11-12): "kalau butuh keputusan, ambil keputusan terbaik". Semua bisa ditinjau dan dibalik.

Dipecah per fase (164 keputusan, D-01–D-164) agar tiap file tetap ringkas. **Tambah keputusan baru di file fasenya** (buat file baru bila fase belum ada di bawah), bukan di sini — file ini hanya daftar isi.

| Fase | File | Rentang D- |
|---|---|---|
| 0 — Fondasi | [decisions/phase00-foundation.md](decisions/phase00-foundation.md) | D-01–D-19 |
| 1 — Perekam GPS (MVP-a) | [decisions/phase01-gps-recorder.md](decisions/phase01-gps-recorder.md) | D-20–D-23 |
| 2 — Sensor BLE, keselamatan & backup | [decisions/phase02-sensors-safety-backup.md](decisions/phase02-sensors-safety-backup.md) | D-24–D-53 |
| 3 — Navigasi rute | [decisions/phase03-route-navigation.md](decisions/phase03-route-navigation.md) | D-43–D-64 |
| 4 — Latihan & analisis | [decisions/phase04-training-analysis.md](decisions/phase04-training-analysis.md) | D-65–D-78 |
| 4G — Panduan pengguna | [decisions/phase04g-user-guide.md](decisions/phase04g-user-guide.md) | D-74 |
| 5 — Strava API | [decisions/phase05-strava.md](decisions/phase05-strava.md) | D-79–D-85 |
| 7 — Fitur lanjutan | [decisions/phase07-advanced-features.md](decisions/phase07-advanced-features.md) | D-91–D-94 |
| 9 — Trainer & widget | [decisions/phase09-trainer-widget.md](decisions/phase09-trainer-widget.md) | D-95–D-96 |
| 10 — Rilis beta & masukan pengguna (termasuk Fase 8) | [decisions/phase10-beta-release.md](decisions/phase10-beta-release.md) | D-97–D-108 |
| 11 — Analisa ride, usaha terbaik, tema & peta offline | [decisions/phase11-ux-analysis-maps.md](decisions/phase11-ux-analysis-maps.md) | D-109–D-133 |
| 12 — Detak jantung dari smartwatch | [decisions/phase12-smartwatch-hr.md](decisions/phase12-smartwatch-hr.md) | D-114–D-139 |
| 13 — Tampilan responsif layar kecil | [decisions/phase13-small-screen.md](decisions/phase13-small-screen.md) | D-124–D-147 |
| 14 — Akurasi perhitungan fisik | [decisions/phase14-physics-accuracy.md](decisions/phase14-physics-accuracy.md) | D-152–D-153 |
| 15 — Strava webhook & deauthorization | [decisions/phase15-strava-webhook.md](decisions/phase15-strava-webhook.md) | D-154 |
| 16 — Latihan: rekomendasi & pengingat (coach) | [decisions/phase16-training-coach.md](decisions/phase16-training-coach.md) | D-155–D-170 |
| 17 — Live Update Notification | [decisions/phase17-live-update-notification.md](decisions/phase17-live-update-notification.md) | D-172–D-174, D-176 |
| 18 — Redesign UI (Riwayat, Latihan, Rute, Setelan) | [decisions/phase18-ui-redesign.md](decisions/phase18-ui-redesign.md) | D-175, D-181 |
| 19 — Halaman peta detail interaktif | [decisions/phase19-map-detail.md](decisions/phase19-map-detail.md) | D-177–D-179 |
| 20 — Redesign layar ride & ikon tab Ride | [decisions/phase20-ride-screen-redesign.md](decisions/phase20-ride-screen-redesign.md) | D-180 |
| Lintas-fase & lainnya | [decisions/cross-cutting.md](decisions/cross-cutting.md) | U0–U3a, TB/TL/TM/TU.*, bugfix lintas-fase, dll. |

Rentang D- di atas **tumpang tindih antar fase** (fix/keputusan belakangan kadang menyebut task fase sebelumnya) — cari nomor spesifik dengan `grep -rn "D-NNN" docs/reports/decisions/` bila tidak yakin filenya.
