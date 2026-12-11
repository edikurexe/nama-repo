# Rencana Fase 3 — Navigasi rute

Status & checklist: [STATUS.md](STATUS.md) · Indeks: [../../MEMORY.md](../../MEMORY.md)

**Judul di roadmap:** Fase 3 — Navigasi rute (GPX)

**Hasil/tujuan:** Import GPX, peta offline, off-route, info tanjakan (ClimbPro), peringatan belokan
**Status saat dokumen ini dibuat:** ✅ Selesai (13/13)

## Daftar task (disalin dari roadmap)
- [x] T3.1 Import GPX (file picker + intent "Buka dengan"), parsing aman (SEC-IN-01..04: tanpa DOCTYPE/entity, batas ukuran & titik, validasi nilai), simplifikasi, simpan ke DB.
- [x] T3.2 Daftar & detail rute (statistik, profil elevasi), "balik arah".
- [x] T3.3 **Ajukan pilihan sumber tile offline** (`04-INTEGRATIONS.md` §D) ke pemilik → implementasi MapLibre + atribusi. (Dipilih: MapLibre + PMTiles, D-64.)
- [x] T3.4 Manajer peta offline (unduh/impor area, hapus, ukuran). (Impor file `.pmtiles` saja; app tanpa izin internet, D-64.)
- [x] T3.5 Halaman peta di layar ride: rute, posisi, jejak, north-up, follow mode.
- [x] T3.6 Route tracker: proyeksi ke rute, jarak tersisa, ETA, sisa tanjakan.
- [x] T3.7 Off-route & back-on-route alert (getar + suara + banner).
- [x] T3.8 Mode breadcrumb tanpa tile.
- [x] T3.9 Profil elevasi dengan penanda posisi di halaman tanjakan.
- [x] T3.10 Unit test: proyeksi titik ke polyline, rute bersilangan/berputar, off-route timing.
- [x] T3.11 `ClimbDetector` saat import + daftar tanjakan + halaman tanjakan ala ClimbPro + peringatan 500 m (§6).
- [x] T3.12 `TurnDetector` saat import + peringatan belokan 150/30 m + field "Belokan berikutnya" (§7).
- [x] T3.13 Unit test tanjakan & belokan dengan GPX referensi (belok 90°, hairpin, tikungan landai tanpa alert, noise GPS, rute tanpa elevasi).

## DoD
**DoD:** ride uji mengikuti GPX ≥ 20 km dengan sengaja keluar jalur 2x; alert benar; peta tampil tanpa internet (mode pesawat + GPS); peringatan tanjakan & belokan muncul tepat waktu pada rute uji.
