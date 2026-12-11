# Rencana Fase 16: Latihan — Rekomendasi & Pengingat (Coach di Genggaman)

**Status:** ✅ Selesai (9/9), ditutup 2026-12-10 (D-171: tanpa screenshot layar baru, atas keputusan pemilik).
**Acuan:** `docs/core/12-FEATURE-SPECS.md` §10 (beban latihan existing: CTL/ATL/TSB, Fase 4/11); `docs/core/13-UI-SCREENS.md` (#11, #20, BottomNav); `docs/core/09-RELIABILITY-RULES.md` (notifikasi lokal, tanpa proses latar belakang berat).

---

## 1. Latar belakang & tujuan

Fitur "Latihan" saat ini cuma sub-tab pasif di Riwayat (grafik Fitness/Kelelahan/Form + rekor). Pemilik ingin fitur ini lebih menonjol dan aktif memberi rekomendasi: user pilih objektif, app menyarankan apa yang harus dilakukan hari ini & besok, mengingatkan tiap hari (opt-in), dan mereview hasil setelah ride — seperti pelatih pribadi di HP.

## 2. Objektif pengguna (pilihan, satu aktif per profil aktivitas)

1. **Bangun ketahanan** — naikkan jarak & durasi jauh bertahap. Level awal otomatis lebih ringan kalau histori ride sedikit (termasuk kasus pemula).
2. **Naikin performa** — FTP/kecepatan naik lewat interval terstruktur (lebih akurat dengan power meter/HR strap, tapi tetap jalan pakai HR saja).
3. **Turun berat badan / bakar kalori** — fokus frekuensi + durasi moderate, bukan intensitas tinggi.
4. **Persiapan event** — user set tanggal target; plan disusun mundur dari tanggal itu.

Disimpan per **profil aktivitas** (bukan global), konsisten dengan pola profil yang sudah ada (05-DATA-MODEL).

## 3. Navigasi (perubahan BottomNav)

`[Riwayat] [Latihan]  ⬤RIDE  [Rute] [Setelan]`

- **Ride** jadi tombol tengah mencolok — kotak membulat warna accent, rata di dalam bar (tanpa label; diperbaiki dari desain awal "naik di atas bar" di T16.10/D-168, dirasa kurang natural) — bukan tab biasa.
- **Sensor** keluar dari BottomNav permanen; diakses dari Home (kartu status sensor) dan dari alur persiapan ride (sebelum GPS waiting), bukan dihapus fungsinya.
- Tab **Latihan** di SegmentedTabs layar Riwayat (#11) **dihapus**; Riwayat tinggal Aktivitas · Rekor · Segmen.
- Layar Latihan (#20 lama) diganti total — lihat §5.
- **Dampak:** audit ulang lebar tap target BottomNav di layar kecil (Fase 13, 320 dp) karena tombol tengah lebih besar dari tab biasa.

## 4. Home — kartu "Latihan hari ini"

Kartu baru di Home (antara kartu ride aktif/rute dan BottomNav, lihat peta alur 13-UI-SCREENS §3): jenis latihan hari ini + durasi target + CTA "Lihat detail" → buka layar Latihan. Kartu tidak tampil kalau user belum pilih objektif (tampilkan ajakan "Atur tujuan latihanmu" sebagai gantinya).

## 5. Layar Latihan (baru, gantikan #20)

- **Kartu "Hari ini":** jenis latihan (easy/tempo/interval/istirahat) + durasi target + alasan singkat (mis. "Form lagi rendah, hari ini easy").
- **Kartu "Besok" (preview):** label eksplisit "bisa berubah sesuai hasil hari ini" — bukan janji pasti.
- **Grafik Fitness/Kelelahan/Form** + ringkasan minggu ini + daftar rekor — pindahan dari #20 lama, tanpa perubahan rumus.
- **Kartu review** (muncul setelah ride selesai pada hari dengan rencana): bandingkan rencana vs hasil aktual ("sesuai target" / "lebih ringan dari rencana" / "lebih berat dari rencana") + satu kalimat insight.
- **Pengaturan objektif:** chip/tombol ganti objektif kapan saja (termasuk tanggal target utk "Persiapan event").

## 6. Logic rekomendasi (on-device, reuse mesin training load existing)

- Sinyal utama: **CTL/ATL/TSB** yang sudah dihitung incremental tiap ride disimpan/dihapus (12-FEATURE-SPECS §10.2) — tidak ada rumus baru untuk load, hanya lapisan keputusan di atasnya.
- Keputusan jenis hari (rest/easy/tempo/interval) dari kombinasi: TSB saat ini (ambang rendah → rest/easy), objektif aktif, dan pola hari dalam seminggu (rest day terjadwal agar tidak overtraining).
- Durasi target: dari rata-rata jarak/durasi 4 minggu terakhir histori ride profil aktif, disesuaikan arah objektif (naik bertahap untuk ketahanan/event, stabil untuk berat badan, bervariasi untuk performa).
- **"Persiapan event":** hitung mundur dari tanggal target, taper (kurangi beban) di 1–2 minggu terakhir sebelum tanggal.
- Dihitung ulang **setiap kali ride baru disimpan/dihapus** (reuse trigger existing), bukan proses background terjadwal — sesuai BAT-05 (tanpa proses latar belakang berat saat tidak merekam).
- Ambang TSB & definisi easy/tempo/interval didokumentasikan di kode (konstanta bernama, `core.config`) supaya bisa di-tweak tanpa jadi magic number.

## 7. Pengingat harian

- Toggle opt-in (default **mati**) di layar Latihan atau Setelan — konsisten pola toggle lain (Keselamatan, Backup).
- Jam bisa diatur user.
- **Local notification** terjadwal (`AlarmManager`/`WorkManager`, sesuai pola existing kalau app sudah pakai salah satu untuk pengingat lain — cek 04-INTEGRATIONS saat implementasi), isi ringkasan rencana hari itu (mis. "Hari ini: 45 menit easy ride"). **Bukan push server** — tidak ada infra kirim notifikasi dari luar HP, konsisten prinsip semua-lokal (sama seperti keputusan Fase 15 soal webhook stateless).
- Tidak butuh izin baru selain notifikasi (POST_NOTIFICATIONS, API 33+).

## 8. Dampak data & dokumen

- **Skema DB baru** (skema v11, lihat `05-DATA-MODEL.md` saat implementasi): tabel objektif per profil aktivitas (jenis objektif, tanggal target opsional), tabel/field plan harian (tanggal, jenis hari, durasi target) agar review bisa bandingkan rencana vs aktual walau app ditutup di antaranya.
- `12-FEATURE-SPECS.md` §10: tambah sub-bagian rekomendasi & pengingat (tidak mengubah rumus CTL/ATL/TSB existing).
- `13-UI-SCREENS.md`: update BottomNav, peta alur, #11, #20 → layar baru, tambah spesifikasi Home card.
- `09-RELIABILITY-RULES.md`: tambah baris tabel §1 untuk pemilik/akuisisi/pelepasan alarm/notifikasi terjadwal.
- Tidak ada dependency baru kalau notifikasi lokal cukup pakai `AlarmManager`/`NotificationManager` platform (tanpa library tambahan) — kalau butuh WorkManager dan belum ada di version catalog, perlu persetujuan terpisah (DEP-02).

## 9. Non-goals / anti-goals

- Bukan nilai medis — semua label tetap "estimasi" (konsisten 12-FEATURE-SPECS §10 disclaimer).
- Bukan jadwal multi-minggu kaku yang di-generate sekali di awal — adaptif harian.
- Tidak ada data yang dikirim ke server mana pun (selaras DEP-03/SUP-09, keputusan sesi ini soal analytics).
- Tidak menambah BottomNav jadi 6 tab biasa — Sensor sengaja dikeluarkan, bukan terlupa (lihat §3).

## 10. Keputusan terbuka yang diputuskan sendiri (ditandai saat implementasi, bisa dikoreksi pemilik)

- Wording persis 4 objektif di UI (bahasa Indonesia casual vs formal).
- Nilai ambang TSB untuk easy/tempo/interval (dari literatur training load umum, didokumentasikan sebagai konstanta).
- Mekanisme notifikasi terjadwal persis (AlarmManager vs WorkManager) — ikuti pola yang sudah dipakai app untuk pengingat lain kalau ada.

## 11. Daftar centang Fase 16

Urutan task mengikuti dependency (schema → logic → UI → integrasi). Tiap task melalui alur penuh `10-FEATURE-CHECKLIST.md` (Rencana tersendiri → persetujuan → kode+test → verifikasi → Report) sebelum lanjut ke task berikutnya — breakdown di bawah ini cuma lingkup & urutan, bukan rencana teknis final.

- [x] T16.1 Skema DB v11: entity objektif latihan (per profil aktivitas: jenis objektif, tanggal target opsional) + entity plan harian (tanggal, jenis hari, durasi target). Migrasi Room v10→v11, tanpa `fallbackToDestructiveMigration`. — [Report](T16.1-schema-db-v11/REPORT.md)
- [x] T16.2 Domain: `SetTrainingGoalUseCase`, `GetTrainingGoalUseCase` (§2) — simpan/baca objektif per profil aktif.
- [x] T16.3 Domain: engine rekomendasi harian — `GenerateDailyPlanUseCase` (§6), pakai CTL/ATL/TSB existing + objektif + histori 4 minggu → jenis hari & durasi target hari ini & besok (preview). Dipanggil ulang dari trigger recalculation training-load existing.
- [x] T16.4 Domain: `ReviewTrainingDayUseCase` (§5) — bandingkan plan vs ride aktual hari itu, hasilkan status compliance + insight singkat.
- [x] T16.5 BottomNav redesign (§3): tombol RIDE jadi FAB tengah, Sensor pindah keluar nav permanen (akses dari Home/alur persiapan ride), tab Latihan ditambah (reuse `TrainingRoute` sementara, sampai T16.6). Audit tap target & layout di 320 dp selesai — [Report](T16.5-bottomnav-redesign/REPORT.md).
- [x] T16.6 Layar Latihan baru (§5): gantikan #20 — kartu hari ini/besok, grafik Fitness/Kelelahan/Form + rekor (pindahan dari Riwayat), kartu review, pengaturan objektif. Hapus tab "Latihan" dari SegmentedTabs Riwayat (#11). — [Report](T16.6-layar-latihan-baru/REPORT.md)
- [x] T16.7 Kartu "Latihan hari ini" di Home (§4), termasuk state belum pilih objektif. — [Report](T16.7-home-training-card/REPORT.md)
- [x] T16.8 Pengingat harian (§7): toggle opt-in + jam, local notification (`AlarmManager.setAndAllowWhileIdle`, D-165; 04-INTEGRATIONS tidak punya pola notifikasi existing, tanpa dependency baru), izin `POST_NOTIFICATIONS` (sudah ada dari onboarding). Sudah di-merge ke `main` (PR #13) — [Report](T16.8-pengingat-harian/REPORT.md).
- [x] T16.10 Perbaikan konten ketutup FAB Ride + kapsul abu-abu di belakang FAB (ditemukan uji user awam, di luar breakdown awal) — [Report](T16.10-fix-fab-content-overlap/REPORT.md)
- [x] T16.11 Redesign layar Latihan (hierarki visual + copy coach, di luar breakdown awal) — [Report](T16.11-redesign-latihan-screen/REPORT.md)
- [x] T16.9 Penutup fase: `12-FEATURE-SPECS.md` §10, `05-DATA-MODEL.md`, `09-RELIABILITY-RULES.md` §1 (tabel resource notifikasi terjadwal — sudah dari T16.8) diperbarui; tanpa dependency baru di fase ini. Screenshot semua layar baru dilewati atas keputusan pemilik (D-171). [Report](T16.9-penutup-fase/REPORT.md).

**Penutup fase**
- [x] Semua task di atas selesai & Report terisi
- [x] `scripts/check-docs-links.sh` & `scripts/check-status-sync.py` exit 0
- [x] `docs/MEMORY.md` & `docs/core/06-ROADMAP.md` diperbarui ke status akhir
