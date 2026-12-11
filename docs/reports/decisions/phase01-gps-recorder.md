# Keputusan — Fase 1 — Perekam GPS (MVP-a)

→ [`docs/phase/phase01-gps-recorder/`](../../phase/phase01-gps-recorder/)

Kembali ke indeks: [`../DECISIONS.md`](../DECISIONS.md).

| # | Tanggal | Task | Keputusan | Alternatif | Alasan | Oleh |
|---|---|---|---|---|---|---|
| D-20 | 2026-11-13 | T1.3 | `RecordingService` mendapat dependensi lewat interface `RecordingDependencies` yang disediakan `Application` (Koin hanya di `:app`) | Koin `by inject()` di `:platform` | Service dibuat Android (tanpa constructor injection); `:platform` tetap bebas framework DI | (agent) |
| D-21 | 2026-11-13 | T1.5 | Gerakan selama konfirmasi resume (2 dtk) dicatat tentatif dan di-commit saat resume; awal jeda otomatis dimundurkan ke saat benar-benar berhenti | Ikuti status apa adanya | Uji simulasi: tanpa ini ±30 m & 5–12 dtk waktu bergerak salah di setiap berhenti (L1 ≤ 3 %, L5) | (agent) |
| D-22 | 2026-11-13 | T1.14 | FIT writer = encoder Kotlin murni di `:core` (bukan Garmin FIT SDK) | Garmin FIT SDK (Java) | Tanpa dependency & lisensi non-Apache, siap KMP/iOS; diverifikasi dengan decoder + CRC sendiri, validasi akhir FitCSVTool/Strava oleh pemilik | (agent) |
| D-23 | 2026-11-13 | T1.16 | Baseline Profile ditunda | Tambah modul macrobenchmark | Butuh perangkat/emulator & dependency baru (benchmark, uiautomator) yang belum disetujui | (agent) |
