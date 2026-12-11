# Keputusan — Fase 14 — Akurasi perhitungan fisik

→ [`docs/phase/phase14-physics-accuracy/`](../../phase/phase14-physics-accuracy/)

Kembali ke indeks: [`../DECISIONS.md`](../DECISIONS.md).

| # | Tanggal | Task | Keputusan | Alternatif | Alasan | Oleh |
|---|---|---|---|---|---|---|
| D-152 | 2026-12-09 | Fase 14 akurasi fisik disetujui | Pemilik menyetujui `docs/phase/phase14-physics-accuracy/PHASE-PLAN.md` (R1–R5) dan rencana implementasi TDD di PLAN.md: kerjakan T14.1 (ρ udara dinamis ISA untuk estimated power) lalu T14.2 (smoothing kecepatan GPS adaptif berbasis akurasi fix) berurutan di sesi yang sama. Kalori tidak diubah (R3); koreksi elevasi DEM tetap di luar cakupan (R4, D-148). | Hanya T14.1 dulu; minta pemilik review PLAN.md detail dulu | Pemilik sudah membaca ringkasan rencana sebelum menyetujui | pemilik |
| D-153 | 2026-12-09 | Fase 14 ditutup tanpa verifikasi ride nyata | **RULE-EXCEPTION** (CLAUDE.md §5, menyimpang dari `10-FEATURE-CHECKLIST.md` tahap ③ & PLAN.md Phase Closeout): pemilik meminta fase ditutup sekarang, melewati langkah "ride nyata, bandingkan power/speed sebelum-sesudah". Verifikasi yang sudah ada: unit test TDD lengkap (T14.1/T14.2 Feature Report) + simulasi di realme RMX3830 (Simulated GPS, lihat sesi 2026-12-09) yang membuktikan kode berjalan tanpa crash dan angka `est_power`/`alt_m`/`speed_mps` masuk akal, tapi HP ini tanpa barometer dan swing altitude simulator kecil (120–135 m) sehingga efek ρ udara (R1) belum terlihat jelas, dan akurasi GPS simulator tetap (5 m) sehingga kontras alpha adaptif (R2) belum teruji di device — keduanya hanya tervalidasi lewat unit test. **Risiko sisa**: besaran efek nyata di ride sungguhan (dataran tinggi, sinyal GPS lemah) belum dikonfirmasi; bila nanti POWER EST atau kecepatan terasa aneh di ride nyata, cek dulu T14.1/T14.2 sebagai kandidat penyebab sebelum menyalahkan bagian lain. | Tunda penutupan sampai ride nyata tersedia | Pemilik memilih menutup sekarang | pemilik |
