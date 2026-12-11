---
Phase: phase13-small-screen
Status: done
Depends on: -
Related: T13.2, T13.3, T13.4, T13.7, T13.8
---

# Feature Report — T13.1: Audit layar kecil

**Tanggal:** 2026-11-21
**Branch:** `docs/T13.1-small-screen-audit`
**Status:** Selesai 2026-11-21 (PR #4 di-merge; koreksi review di §11)

## 1. Ringkasan
Semua layar utama RideComp diperiksa di lebar **320 dp** (target terkecil Fase 13) dan **360 dp** (ukuran normal HP uji), dalam bahasa Indonesia & Inggris serta tema gelap & terang. Hasil: **tidak ada layar yang rusak (P1)**, **4 masalah P2** (teks kosong Rute terpotong tanpa scroll, angka ringkasan bulan di Riwayat menempel, tombol SELESAI di layar jeda terpotong, tombol Mulai di Sambutan baru terlihat setelah scroll), dan **11 P3** kosmetik. Hasil lengkap per layar, penyebab bersama, dan usulan isi T13.3–T13.8 ada di [`docs/phase/phase13-small-screen/T13.1-small-screen-audit/TEST.md`](TEST.md).

## 2. Perubahan per lapisan
| Lapisan | File | Keterangan |
|---|---|---|
| Dokumen | `docs/phase/phase13-small-screen/T13.1-small-screen-audit/TEST.md` (baru) | Cara uji, temuan per layar + prioritas, penyebab bersama, bug di luar cakupan, layar belum dicakup, usulan isi task berikutnya |
| Dokumen | `06-ROADMAP.md`, `phase/phase13-small-screen/PHASE-PLAN.md`, `MEMORY.md`, `DECISIONS.md` (D-140) | Centang T13.1, status fase, keputusan audit |

Tidak ada perubahan kode.

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
N/A (tanpa kode). Selama audit: ride simulasi memakai foreground service + Simulated GPS; ride dibuang, Simulated GPS dimatikan lagi, `dumpsys` menunjukkan 0 service aktif. Tema (Gelap), bahasa (Indonesia), dan density HP (480) dikembalikan seperti semula.

## 5. Checklist kode
N/A (tugas audit, tanpa kode).

## 6. Hasil testing
- Uji perangkat: Sony Xperia XZ (F8331), Android 8.0, **build debug** dari `main` `2988f76`. 320 dp = `wm density 540`, 360 dp = density bawaan.
- Kombinasi: 320 dp id-gelap / en-gelap / id-terang, 360 dp id-gelap / en-gelap; ±230 screenshot, 22 dari 25 `*Screen.kt` + dialog + onboarding langkah Sambutan, 1, 2 (emulator Pixel 9a bersih, 320 dp).
- Setiap screenshot diperiksa visual, plus cek otomatis dari `uiautomator dump` (keluar layar, teks bertumpuk/menempel, target sentuh < 48 dp).
- Crash / StrictMode / LeakCanary: tidak ada temuan. Mengubah density 320 ↔ 360 dp di tengah rekaman tidak menghentikan rekaman.
- `./gradlew ktlintCheck detekt lint test koverVerify`: tidak dijalankan untuk task ini karena tidak ada perubahan kode (hanya `docs/`).

## 7. Keamanan
- Checklist §D (13 poin): N/A, tidak ada kode, komponen, izin, data, atau dependency baru. Screenshot (berisi nama ride & sensor HP uji) disimpan lokal, tidak di-commit.
- Secret scan: hook pre-commit.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Spesifikasi meminta "setiap layar (25 `*Screen.kt`)"; **3 layar belum dibuka** (Detail rute, editor komponen, bantuan Strava) plus layar insiden, galeri share, editor segmen, dan onboarding langkah 3–6 (diperiksa dari kode). Alasan & rencana di audit §7 dan D-140 (emulator dihentikan atas permintaan pemilik).
- Tema terang diuji di 320 dp saja (360 dp tidak berubah di fase ini, R1).

## 9. Risiko & bug yang diketahui
1. Dua bug di luar ukuran layar dicatat (audit §6): format angka sesaat memakai titik setelah activity dibuat ulang; tab Setelan tidak kembali ke daftar dari sub-layar. Keduanya P3, belum diverifikasi lebih jauh.
2. Ringkasan ride membuka keyboard otomatis (audit #8): tidak disengaja (kode tidak meminta fokus), dicek di T13.4.
3. `wm density` ≠ HP 320 dp asli (font/inset bisa beda); uji akhir di HP kecil asli tetap diperlukan (DoD Fase 13).

## 10. Cara menguji (untuk pemilik proyek)
1. `adb shell wm density 540` (Sony XZ → 320 dp), buka Rute tanpa rute: teks kosong terpotong (P2 #1).
2. Riwayat › Aktivitas: "0,00 km" menempel ke kolom RIDE (P2 #2).
3. Mulai ride → PAUSE: tombol SELESAI terpotong di bawah (P2 #3).
4. Kembalikan: `adb shell wm density reset`.

## 11. Tambahan review (2026-11-21, agent, D-141)
Review PR #4 menemukan tiga hal, diperbaiki setelah merge di branch `docs/T13.1-review-fixes`:
1. **Batas target sentuh.** Cek otomatis memakai < 48 dp, padahal UI-07 dan spesifikasi T13.1 memakai 56 dp. HP uji tidak tersambung saat review, jadi skrip tidak bisa dijalankan ulang. Sebagai gantinya: cek statis di kode (audit §3a, 4 elemen < 56 dp, semuanya sama di semua lebar dan sudah ada sebelumnya). Skrip T13.2 memakai batas 56 dp.
2. **Temuan #15** dikoreksi: tombol tutup tips 56 × 56 dp di kode; angka 34 dp dari `uiautomator` kemungkinan batas yang terlihat dari kartu terpotong. Dicek ulang di T13.2.
3. **Task temuan #1** diseragamkan: diperbaiki di T13.3 (`MessageState`), dicek ulang di T13.7.

Keputusan yang didelegasikan pemilik: keyboard Ringkasan (#8) = tidak disengaja, dicek di T13.4; dua bug di luar ukuran layar (audit §6) tidak dikerjakan di Fase 13.
