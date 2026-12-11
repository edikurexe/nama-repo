---
Phase: phase18-ui-redesign
Status: done
Depends on: -
Related: -
---

# Feature Report — T18.1: Redesign Riwayat

**Tanggal:** 2026-12-10
**Branch:** `feature/T18.1-redesign-riwayat`
**Status:** Diterima (2026-12-10)

## 1. Ringkasan
Restyle halaman Riwayat (list aktivitas + detail satu ride) sesuai arah Fase 18: palet warna
tidak berubah (tetap `RideCompColors`), hanya komponen & layout yang dimodernkan. `MonthCard`
dapat label section "Ringkasan bulan ini". `ActivityCard` dapat placeholder track-sketch (kotak
netral, menunggu data polyline) dan badge status ekspor (pill berwarna, menggantikan teks polos).
Komponen `Badge` baru ditambahkan ke `ui-common` untuk dipakai ulang di T18.2–T18.4. Di
`ActivityDetailScreen`, tabel Lap padat diganti jadi daftar kartu per-lap dengan badge "Tercepat".

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | — | Tidak disentuh |
| Data (`:data`) | — | Tidak disentuh |
| Platform (`:platform`) | — | Tidak disentuh |
| Presentation (`:ui-common`) | `component/Badge.kt` (baru), `theme/RideCompDimens.kt` | Komponen pill status baru (5 tone); token `cardTrackPlaceholderHeight` |
| Presentation (`:feature-history`) | `ui/HistoryScreen.kt`, `ui/ActivityDetailScreen.kt`, `res/values(-in)/strings.xml` | `MonthCard` label, `ActivityCard` placeholder+badge, `Laps`→kartu per-lap |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak relevan (tidak ada resource berat disentuh — murni Compose UI).

## 5. Checklist kode
- [x] Tanpa magic number baru di luar `RideCompDimens`/token terpusat
- [x] Tanpa `!!`, tanpa logika baru di luar presentation layer
- [x] Komponen baru (`Badge`) reusable, didaftarkan di `ui-common`
- [x] Preview (`@ThemePreviews`) existing tetap jalan (tidak ada state baru yang butuh Preview
      tambahan — `HistoryEmptyPreview`, `ActivityDetailMissingPreview` sudah mencakup kasus kosong)
- [ ] Preview eksplisit untuk "1 ride", "list panjang + load more", "ride dengan badge ekspor" —
      **belum ditambahkan**, dicatat sebagai item susulan (§9)
- [N/A] Tidak ada perubahan Room schema/migrasi

## 6. Hasil testing
- Unit test baru: 0 (murni UI, tidak ada logika baru untuk diuji; test existing tetap hijau)
- `./gradlew ktlintCheck detekt lint test koverVerify`: ✅ (semua modul, tanpa temuan baru)
- `./gradlew :app:assembleDebug`: ✅
- LeakCanary / StrictMode: tidak dijalankan sesi ini (tidak menyentuh resource berat/lifecycle)
- Uji perangkat: realme (device asli, Android 15, build **debug**) — dicek visual:
  - Riwayat (list): label "Ringkasan bulan ini" tampil, placeholder track sketch tampil di
    tiap kartu ride, layout tidak pecah dengan 3 ride dummy
  - Detail aktivitas: tidak ada regresi pada layar tanpa lap (ride test tidak punya ≥2 lap,
    jadi kartu Lap baru **belum terverifikasi visual** — hanya lolos compile/lint/test)
  - Build **release** belum diuji (D-153 pola sebelumnya: verifikasi performa release menyusul)

## 7. Keamanan
- Checklist review manual (§D): tidak relevan — tidak ada input eksternal, jaringan, intent, atau
  komponen baru yang disentuh
- Android Lint Security: 0 temuan baru
- Secret scan: tidak ada secret disentuh
- Dependency baru: tidak ada
- Komponen ter-export / izin baru: tidak ada
- Risiko keamanan sisa: tidak ada

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Mini track-sketch di kartu ride **tidak memakai data polyline nyata** (`TrackSketch.kt`
  existing), diganti placeholder visual netral, sesuai keputusan di PLAN.md §4.1 (T18.1 dibatasi
  UI-only; `HistoryUiState` belum membawa data titik GPS per ride di list). Bukan pelanggaran,
  melainkan keputusan terdokumentasi — menyusul sebagai task terpisah bila pemilik mau data
  polyline nyata ditambahkan ke state.

## 9. Risiko & bug yang diketahui
- Preview Compose untuk state "1 ride"/"banyak ride"/"badge ekspor" belum ditambahkan secara
  eksplisit (hanya state kosong yang punya `@ThemePreviews`) — disarankan ditambah sebelum merge
  bila pemilik mau cakupan Preview penuh sesuai UI-06.
- Kartu Lap baru (badge "Tercepat") belum diverifikasi visual di device nyata (tidak ada ride uji
  dengan ≥2 lap tersedia saat sesi ini) — hanya terverifikasi lewat compile + lint + test hijau.
- Build **release** (R8) belum diuji untuk halaman ini; verifikasi performa low-end menyusul.

## 10. Cara menguji (untuk pemilik proyek)
1. `git checkout feature/T18.1-redesign-riwayat`, `./gradlew installDebug` (atau pakai APK yang
   sudah terpasang di device uji sesi ini, package `com.ridecomp.app.debug`).
2. Buka tab **Riwayat** → cek label "Ringkasan bulan ini" di kartu bulan, dan kotak placeholder
   abu-abu (track sketch) di tiap kartu ride.
3. Buka salah satu ride yang **sudah diekspor ke FIT/Strava** → cek badge pill hijau muncul di
   pojok kanan atas kartu (perlu ride dengan status ekspor; ride dummy sesi ini belum diekspor).
4. Buat ride dengan **≥ 2 lap** (tekan LAP saat rekam), lalu buka detailnya → cek bagian Lap kini
   berupa kartu per-lap, lap tercepat punya badge oranye "Tercepat".
5. Bandingkan tema gelap & terang (Setelan → Tampilan) untuk memastikan kontras tidak berubah.
