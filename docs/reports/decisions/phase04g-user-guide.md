# Keputusan — Fase 4G — Panduan pengguna

→ [`docs/phase/phase04g-user-guide/`](../../phase/phase04g-user-guide/)

Kembali ke indeks: [`../DECISIONS.md`](../DECISIONS.md).

| # | Tanggal | Task | Keputusan | Alternatif | Alasan | Oleh |
|---|---|---|---|---|---|---|
| D-74 | 2026-11-16 | Fase 4G (TG.1–TG.3) | Panduan pengguna (permintaan pemilik): (1) langkah onboarding baru **"Sudah berapa lama bersepeda?"** setelah izin (onboarding jadi 4 langkah, menyimpang dari 3 langkah desain D-58): Pemula (< 1 th, default terpilih) · Menengah (1–3 th) · Berpengalaman (> 3 th / latihan terstruktur); bisa diubah di Setelan → Bantuan & panduan; (2) level mengatur **tips kontekstual** (kartu hijau, bisa ditutup, tautan "Pelajari"): Pemula = semua tips, Menengah = tips fitur lanjutan (export, backup, peta offline), Berpengalaman = tanpa tips; pengguna lama tanpa level = Menengah; tips di Home (ride pertama), Rute (GPX), Sensor, Detail aktivitas (export/Strava), Backup, Peta offline — disisipkan lewat slot dari `:app` (ARCH-02); "Tampilkan lagi semua tips" di Bantuan; (3) halaman **Bantuan & panduan** dengan 12 topik berbahasa awam (en/id, offline, label tombol sesuai app): ride pertama, rute & GPX, mengikuti rute, peta offline, sensor, export FIT & Strava, backup & pindah HP, rekor & segmen, beban latihan, kartu share, keselamatan, baterai & HP yang mematikan app; (4) level & tips tertutup disimpan di tabel `settings` (`guide.*`), tanpa migrasi | Kuis/tur interaktif; level mengubah default fitur; panduan online | Ringan, offline, tidak menghalangi pengguna berpengalaman; teks bisa diperbarui tanpa kode | (agent, atas permintaan pemilik) |
