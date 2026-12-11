---
Phase: phase13-small-screen
Status: done
Depends on: T13.1
Related: T13.3
---

# Feature Report — T13.2: Skrip screenshot pembanding

**Tanggal:** 2026-11-21
**Branch:** `feature/T13.2-screen-compare`
**Status:** Selesai 2026-11-21 (baseline diambil di HP pemilik, §12)

## 1. Ringkasan
Alat untuk membuktikan tampilan HP besar tidak berubah selama Fase 13: `scripts/screens/capture.sh` mengambil screenshot setiap layar di 412, 390, dan 360 dp (atau lebar lain), `compare.py` membandingkan dua pengambilan per piksel, dan `targets.py` mendaftar target sentuh < 56 dp dari dump `uiautomator` (koreksi review T13.1). Layar dibuka lewat **rute debug** (extra intent yang hanya dibaca build debug), bukan ketukan koordinat. Tidak ada perubahan yang terlihat oleh pengguna.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| App (`debug`) | `DebugScreenRoute` (baru), `DevTools.screenRoute` | Membaca & memvalidasi extra `com.ridecomp.debug.SCREEN` |
| App (`release`) | `DevTools.screenRoute` | Selalu `null` (SEC-BLD-04) |
| App (`main`) | `IncomingDebugScreen` (baru), `MainActivity`, `RideCompApp.DebugScreenEffect` | Pola sama dengan `IncomingWidget`; navigasi di atas layar awal, rute tak dikenal hanya di-log |
| Skrip | `scripts/screens/capture.sh`, `compare.py`, `targets.py`, `screens.txt` | Bash + Python stdlib, tanpa alat baru |
| Dokumen | `phase/phase13-small-screen/T13.2-screen-compare/TEST.md`, 11-SECURITY §E, 16-PHASE13-PLAN, DECISIONS D-142, STATUS | Cara pakai, threat model, status |

## 3. Dependency baru
Tidak ada (R2).

## 4. Resource & siklus hidup
Tidak ada resource baru di app. Skrip mengubah density layar dan demo mode HP uji selama berjalan dan mengembalikannya di `trap EXIT` (juga saat Ctrl-C).

## 5. Checklist kode
- Tanpa `!!`, tanpa magic number (konstanta bernama di skrip & Kotlin), tanpa catch kosong (rute tak dikenal di-log lewat `Logger`).
- Composable baru `DebugScreenEffect` dipisah agar `RideCompApp` tidak melewati batas kompleksitas detekt.
- Logika bisnis: tidak ada.

## 6. Hasil testing
- Unit test baru: `DebugScreenRouteTest` (2 test: rute valid diterima; kosong, huruf besar, dua argumen, query, `../`, > 32 huruf, spasi ditolak) di `testDebug`.
- Uji skrip tanpa HP: `compare.py` dengan PNG buatan (5 jenis filter PNG): piksel sama dengan filter beda = SAME, 2 piksel beda terdeteksi dengan kotak yang benar, file hilang = MISSING, exit 1. `targets.py` dengan dump buatan: 32 dp terdeteksi, 56 × 34 dp di tepi layar ditandai `edge`. `bash -n capture.sh` lulus.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ (EXIT=0); `:app:compileReleaseKotlin` ✅.
- **Uji perangkat: belum.** Tidak ada HP uji/emulator tersambung (Mac tidak punya system image emulator). `capture.sh` belum pernah dijalankan di perangkat.

## 7. Keamanan
- §D: (1) input luar baru: extra intent, divalidasi pola + panjang, hanya debug · (2) manifest tidak berubah · (3) tidak ada data sensitif · (4) file: PNG/XML hanya di Mac (`build/`, tidak di-commit); file sementara di `/sdcard` dihapus · (5) tidak ada PendingIntent · (6) tidak ada jaringan · (7) tidak ada SQL · (8) tidak ada rahasia · (9) tidak ada izin baru · (10) tidak ada dependency · (11) pesan log hanya nama rute · (12) **tidak aktif di release**: `DevTools` release mengembalikan `null` · (13) tidak menyentuh SMS/kontak/kartu share.
- Threat model §E ditambah baris rute layar debug.
- Secret scan: hook pre-commit.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Spesifikasi memberi pilihan ketukan koordinat atau rute debug; dipilih **rute debug** (lebih tahan perubahan tata letak, D-142).
- **Baseline belum diambil**: butuh HP uji atau emulator dengan build debug. Baseline tetap bisa diambil kemudian dari commit merge T13.2 (sebelum T13.3), karena APK baseline dibangun dari commit itu, bukan dari HP.

## 9. Risiko & bug yang diketahui
1. Skrip belum diuji di perangkat; kemungkinan perlu penyesuaian waktu tunggu (`SETTLE_S`) di HP lambat.
2. Layar dengan data langsung atau animasi (Persiapan ride/cincin GPS) akan UNSTABLE dan perlu dicek dengan mata.
3. Android 8 (Sony XZ): demo mode didukung, tetapi tampilan ikon bisa beda antar ROM; tidak memengaruhi perbandingan pada HP yang sama.

## 10. Cara menguji (untuk pemilik proyek)
1. Sambungkan HP uji (bukan HP pribadi) atau jalankan emulator, pasang build debug.
2. `scripts/screens/capture.sh coba` → folder `build/screens/coba/412dp|390dp|360dp` berisi PNG semua layar.
3. Ulangi dengan label `coba2`, lalu `python3 -I scripts/screens/compare.py build/screens/coba build/screens/coba2` → "All screens identical".

## 11. Tambahan: app debug terpisah (D-144)
Build debug kini `com.ridecomp.app.debug` ("RideComp debug"), terpasang di samping release; tidak menerima tautan balik Strava. `capture.sh` memakai paket ini. Merged manifest release dicek: paket `com.ridecomp.app` dan skema `ridecomp` tidak berubah.

## 12. Uji perangkat (2026-11-21)
- HP pemilik realme RMX3830 (Android 15, 720 × 1600 px, 360 dp), app "RideComp debug" terpisah (D-144); onboarding: Bahasa Indonesia, tema gelap, level Pemula (kartu tips tampil), tanpa profil/sepeda.
- `capture.sh base-id-dark 412 390 360 320` dari APK `49f9141` (+ perubahan ID saja): 25 layar × 4 lebar, tidak ada yang UNSTABLE; density dikembalikan (`Physical density: 320`).
- Temuan saat uji, sudah diperbaiki: (1) **demo mode diabaikan ColorOS** (jam asli tetap tampil) → `capture.sh` mencatat tinggi status bar dari `dumpsys window` dan `compare.py` melewati baris itu; (2) setelah `adb install` ColorOS menampilkan layar "Security test" yang tertangkap sebagai `home` di 412/390 dp → opsi `SCREENS_ONLY=<file>` untuk memotret ulang layar tertentu; (3) `targets.py` kini menandai `edge` juga untuk elemen yang terpotong tepi daftar scroll (di atas bar navigasi), bukan hanya tepi layar.
- Pemeriksaan berulang `compare.py` atas dua pengambilan dengan build yang sama tidak dilakukan terpisah; pengambilan T13.3 di 360 dp yang identik 25/25 menunjukkan pengambilan deterministik.
