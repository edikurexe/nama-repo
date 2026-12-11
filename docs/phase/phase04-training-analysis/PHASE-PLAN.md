# Rencana Fase 4 — Latihan & analisis

Status & checklist: [STATUS.md](STATUS.md) · Indeks: [../../MEMORY.md](../../MEMORY.md)

**Judul di roadmap:** Fase 4 — Latihan & analisis

**Hasil/tujuan:** Personal record, segmen pribadi, beban latihan, kartu share
**Status saat dokumen ini dibuat:** ✅ Selesai (9/9)

## Daftar task (disalin dari roadmap)
- [x] T4.1 `BestEffortCalculator` (jarak tercepat, power terbaik, rekor lain) dijalankan setelah ride disimpan + layar Rekor + badge PR di ringkasan (§8).
- [x] T4.2 Segmen pribadi: buat dari aktivitas/tanjakan, `SegmentMatcher` setelah ride, layar Segmen (§9.1–9.2).
- [x] T4.3 Live segment saat ride: deteksi start, field Segmen, selisih vs PR, banner hasil (§9.3).
- [x] T4.4 `TrainingLoadCalculator` (power/HR), tabel `daily_training` inkremental, layar Latihan dengan grafik & ringkasan mingguan (§10).
- [x] T4.5 Kartu share Story/Kotak dengan opsi privasi, render offline, share via FileProvider (§11).
- [x] T4.6 Unit test: best efforts dengan data sintetis (termasuk pause di tengah), pencocokan segmen (lewat sebagian, arah terbalik, GPS noise), nilai referensi TSS/TRIMP, CTL/ATL inkremental saat ride dihapus.

## DoD
**DoD:** PR dan segmen terdeteksi benar pada 3 ride uji di rute yang sama; grafik latihan konsisten setelah menambah/menghapus ride; kartu share tidak memuat awal/akhir rute saat opsi privasi aktif.
