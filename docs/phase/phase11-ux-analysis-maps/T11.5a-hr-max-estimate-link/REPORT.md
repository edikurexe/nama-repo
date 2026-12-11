---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.5
Related: -
---

# Feature Report — T11.5a: Tautan perkiraan HR max di Profil

**Tanggal:** 2026-11-19
**Branch:** `fix/T11.5a-hr-max-estimate-link`
**Status:** Diterima (pemilik: "periksa dan fix dulu sebelum lanjut")

## 1. Temuan & penyebab
Saat uji T11.5, layar Profil menampilkan teks oranye "Perkiraan dari umur (220 − umur)" walau tahun lahir kosong.

Teks itu bukan status yang salah, melainkan **tombol** (`LinkText`) yang mengisi HR max dari tahun lahir. Ada dua masalah:
- Tombol itu **selalu tampil**. Saat tahun lahir kosong, menekannya hanya menandai kolom tahun lahir salah.
- Kalimatnya terbaca seperti keterangan, bukan aksi.

## 2. Perbaikan
- `ProfileUiState.canEstimateHrMax`: tahun lahir lengkap (≥ `ProfileDefaults.MIN_BIRTH_YEAR`).
- Tanpa tahun lahir lengkap tampil keterangan abu-abu "Isi tahun lahir untuk memperkirakan HR max dari umur (220 − umur)."
- Dengan tahun lahir lengkap tampil tautan aksi **"Isi HR max dari umur (220 − umur)"** (en: "Fill HR max from age (220 − age)").
- Logika perkiraan tidak berubah. Tautan tetap tampil setelah dipakai, agar bisa dihitung ulang bila tahun lahir diubah.

## 3. Dependency / keamanan
Tidak ada perubahan.

## 4. Hasil testing
- **Unit test diperbarui:** tidak ditawarkan saat kosong atau "19"; ditawarkan saat "1996"; hasil 190.
- **Gradle:** `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` ✅ exit 0.
- **Uji perangkat** (RMX3830, debug, subagent, tanpa menyimpan):
  - Kosong: keterangan abu-abu tanpa tautan.
  - Ketik 1996: tautan oranye.
  - Tekan tautan: HR max 190 + "Hanya perkiraan — uji lapangan lebih akurat."
  - Keluar tanpa simpan: Profil kembali kosong.
  - Crash 0.
