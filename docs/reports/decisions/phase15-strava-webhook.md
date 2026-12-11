# Keputusan — Fase 15 — Strava webhook & deauthorization

→ [`docs/phase/phase15-strava-webhook/`](../../phase/phase15-strava-webhook/)

Kembali ke indeks: [`../DECISIONS.md`](../DECISIONS.md).

| # | Tanggal | Task | Keputusan | Alternatif | Alasan | Oleh |
|---|---|---|---|---|---|---|
| D-154 | 2026-12-09 | Fase 15 webhook Strava ditutup; rotasi secret pasca-insiden | Fase: phase15-strava-webhook. T15.1 (endpoint `GET/POST /webhook` di token server) dan T15.2 (force-refresh token sekali per sesi app untuk deteksi revoke lebih cepat) selesai & diverifikasi (`ktlintCheck detekt lint test koverVerify` lulus). Subscription webhook dibuat pemilik: `curl POST push_subscriptions` sukses (`id: 396406`), diverifikasi `GET push_subscriptions` menunjukkan `callback_url` sesuai. **Insiden kecil:** Client Secret Strava sempat ter-paste di chat sesi ini oleh pemilik saat minta agent menjalankan test subscription langsung (bukan dari CLAUDE.md §"Yang tidak boleh": bukan disimpan di repo/log/source, tapi tetap dianggap bocor begitu tertulis di luar vault) — pemilik diminta rotate Client Secret di strava.com/settings/api dan update Secret `STRAVA_CLIENT_SECRET` di Worker segera setelah; subscription yang sudah dibuat tidak perlu diulang (client_secret hanya untuk otentikasi API call, bukan bagian data subscription). Draf catatan resubmission kapasitas atlet ke Strava disiapkan terpisah. | Minta pemilik jalankan sendiri semua curl (lebih aman tapi lebih lambat, dan secret tetap berisiko dibaca agent dari riwayat command) | Pemilik yang minta agent mengetes langsung; blast radius kecil (reversible, subscription bisa dihapus/dibuat ulang) dan sudah dimitigasi dengan rotasi | pemilik |
