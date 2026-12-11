# INDEX — daftar isi docs/

Mulai dari [MEMORY.md](MEMORY.md) (status & cara baca). Nomor file (`08-CODING-RULES` dst.) tetap dipakai sebagai rujukan singkat.

## core/ (lintas fase, wajib dibaca)
- [01-PRD](core/01-PRD.md) — tujuan & fitur
- [02-DESIGN](core/02-DESIGN.md) — UI/UX & aturan tampilan
- [03-ARCHITECTURE](core/03-ARCHITECTURE.md) — modul & alur data
- [04-INTEGRATIONS](core/04-INTEGRATIONS.md) — BLE, FIT/GPX, Strava
- [05-DATA-MODEL](core/05-DATA-MODEL.md) — skema DB & rumus
- [06-ROADMAP](core/06-ROADMAP.md) — ringkasan fase
- [07-TEST-PLAN](core/07-TEST-PLAN.md) — strategi uji & acceptance
- [08-CODING-RULES](core/08-CODING-RULES.md) — aturan kode (wajib)
- [09-RELIABILITY-RULES](core/09-RELIABILITY-RULES.md) — aturan reliabilitas (wajib)
- [10-FEATURE-CHECKLIST](core/10-FEATURE-CHECKLIST.md) — alur tiap task (wajib)
- [11-SECURITY-RULES](core/11-SECURITY-RULES.md) — aturan keamanan (wajib)
- [12-FEATURE-SPECS](core/12-FEATURE-SPECS.md) — spesifikasi fitur tambahan
- [13-UI-SCREENS](core/13-UI-SCREENS.md) — desain tiap layar

## Fase
| Fase | Rencana | Status |
|---|---|---|
| phase/phase00-foundation | [PHASE-PLAN](phase/phase00-foundation/PHASE-PLAN.md) | [STATUS](phase/phase00-foundation/STATUS.md) |
| phase/phase01-gps-recorder | [PHASE-PLAN](phase/phase01-gps-recorder/PHASE-PLAN.md) | [STATUS](phase/phase01-gps-recorder/STATUS.md) |
| phase/phase02-sensors-safety-backup | [PHASE-PLAN](phase/phase02-sensors-safety-backup/PHASE-PLAN.md) | [STATUS](phase/phase02-sensors-safety-backup/STATUS.md) |
| phase/phase03-route-navigation | [PHASE-PLAN](phase/phase03-route-navigation/PHASE-PLAN.md) | [STATUS](phase/phase03-route-navigation/STATUS.md) |
| phase/phase04-training-analysis | [PHASE-PLAN](phase/phase04-training-analysis/PHASE-PLAN.md) | [STATUS](phase/phase04-training-analysis/STATUS.md) |
| phase/phase04g-user-guide | [PHASE-PLAN](phase/phase04g-user-guide/PHASE-PLAN.md) | [STATUS](phase/phase04g-user-guide/STATUS.md) |
| phase/phase05-strava | [PHASE-PLAN](phase/phase05-strava/PHASE-PLAN.md) | [STATUS](phase/phase05-strava/STATUS.md) |
| phase/phase06-ios | [PHASE-PLAN](phase/phase06-ios/PHASE-PLAN.md) | [STATUS](phase/phase06-ios/STATUS.md) |
| phase/phase07-advanced-features | [PHASE-PLAN](phase/phase07-advanced-features/PHASE-PLAN.md) | [STATUS](phase/phase07-advanced-features/STATUS.md) |
| phase/phase09-trainer-widget | [PHASE-PLAN](phase/phase09-trainer-widget/PHASE-PLAN.md) | [STATUS](phase/phase09-trainer-widget/STATUS.md) |
| phase/phase10-beta-release | [PHASE-PLAN](phase/phase10-beta-release/PHASE-PLAN.md) | [STATUS](phase/phase10-beta-release/STATUS.md) |
| phase/phase11-ux-analysis-maps | [PHASE-PLAN](phase/phase11-ux-analysis-maps/PHASE-PLAN.md) | [STATUS](phase/phase11-ux-analysis-maps/STATUS.md) |
| phase/phase12-smartwatch-hr | [PHASE-PLAN](phase/phase12-smartwatch-hr/PHASE-PLAN.md) | [STATUS](phase/phase12-smartwatch-hr/STATUS.md) |
| phase/phase13-small-screen | [PHASE-PLAN](phase/phase13-small-screen/PHASE-PLAN.md) | [STATUS](phase/phase13-small-screen/STATUS.md) |
| phase/phase14-physics-accuracy | [PHASE-PLAN](phase/phase14-physics-accuracy/PHASE-PLAN.md) | [STATUS](phase/phase14-physics-accuracy/STATUS.md) |
| phase/phase15-strava-webhook | [PHASE-PLAN](phase/phase15-strava-webhook/PHASE-PLAN.md) | [STATUS](phase/phase15-strava-webhook/STATUS.md) |
| phase/phase16-training-coach | [PHASE-PLAN](phase/phase16-training-coach/PHASE-PLAN.md) | [STATUS](phase/phase16-training-coach/STATUS.md) |
| phase/phase17-live-update-notification | [PHASE-PLAN](phase/phase17-live-update-notification/PHASE-PLAN.md) | [STATUS](phase/phase17-live-update-notification/STATUS.md) |

## Lainnya
- [releases/](releases) — catatan rilis & [PRIVACY](releases/PRIVACY.md)
- [reports/DECISIONS.md](reports/DECISIONS.md) — log keputusan, diindeks per fase ke [reports/decisions/](reports/decisions)
- [reports/security/](reports/security) — hasil scan CVE & pengukuran per fase
- [templates/FEATURE_REPORT.md](templates/FEATURE_REPORT.md) — template laporan task
- [testing/field-tests.md](testing/field-tests.md) — catatan uji lapangan
- [brand/](brand) — ikon, poster, gambar pratinjau sosial

Aturan kerja agent: [../CLAUDE.md](../CLAUDE.md); panduan pengguna & build: [../README.md](../README.md).
