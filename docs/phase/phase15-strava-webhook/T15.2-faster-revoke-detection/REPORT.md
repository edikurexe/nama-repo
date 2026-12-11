---
Phase: phase15-strava-webhook
Status: done
Depends on: -
Related: -
---

# Feature Report — T15.2: Deteksi token Strava revoked lebih cepat saat app dibuka

**Tanggal:** 2026-12-09
**Branch:** `feature/T15.2-faster-revoke-detection`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Saat app dibuka dan status Strava sudah `Connected`, sekali per sesi app, token yang tersimpan dipaksa refresh (bukan menunggu hampir kedaluwarsa). Bila Strava sudah menolak (revoke dari sisi pengguna), token lokal langsung dihapus seperti alur refresh biasa — jeda antara revoke dan app menyadarinya turun dari "sampai token hampir kedaluwarsa + app dibuka" (~6 jam) menjadi "app berikutnya dibuka". Tidak ada perilaku baru yang terlihat pengguna selain status Strava yang lebih cepat berubah ke "Not Connected" setelah revoke.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `usecase/StravaUseCases.kt` — `CheckStravaConnectionUseCase` baru | No-op bila tidak connected; selain itu memanggil `GetStravaAccessTokenUseCase(forceRefresh = true)`, reuse jalur 401→hapus token yang sudah ada, tidak duplikasi logic |
| Presentation (app-level) | `app/AppViewModel.kt` — `StravaQueue.checkConnection`, dipanggil sekali di `init` | Sekali per sesi (ViewModel app-scoped, `init` jalan sekali sampai proses mati) |
| DI | `app/di/UseCaseModule.kt`, `app/di/AppModules.kt` | `factory { CheckStravaConnectionUseCase(get(), get()) }`; `StravaQueue(get(), get(), get(), get())` |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource baru — satu panggilan jaringan lewat `StravaApi.refresh` yang sudah ada (token server `/refresh`), tidak ada proses latar belakang baru (BAT-05 tetap aman: tidak jalan saat app tertutup).

## 5. Checklist kode
- Tidak ada magic number/string baru.
- Tidak ada duplikasi logic deteksi-revoke: `CheckStravaConnectionUseCase` murni delegasi ke `GetStravaAccessTokenUseCase` yang sudah menangani 401→hapus token dan OFFLINE→token dipertahankan.
- `when`/null-check tanpa `!!`.
- Dipanggil via `viewModelScope.launch` terpisah agar kegagalan jaringan tidak mengganggu alur upload/analisis lain di `AppViewModel`.

## 6. Hasil testing
- Unit test baru (`core/src/test/kotlin/com/ridecomp/core/usecase/StravaUseCasesTest.kt`):
  - `checking the connection forces a refresh that drops a revoked grant`
  - `checking the connection does nothing when not connected`
  - `checking the connection while offline keeps the tokens`
- `./gradlew ktlintCheck detekt lint test koverVerify`: ✅ BUILD SUCCESSFUL (545 tasks, 232 executed/313 up-to-date, 2m 8s)
- Coverage `:core`: tidak diukur terpisah di sesi ini (koverVerify lulus, ambang tidak berubah)
- LeakCanary/StrictMode/dumpsys/uji perangkat: belum dilakukan di sesi ini — perubahan murni logic (satu panggilan jaringan tambahan saat start), risiko rendah; disarankan diverifikasi sekali di HP nyata sebelum penutupan fase bila dirasa perlu

## 7. Keamanan
- Checklist review manual (§D, ringkas): tidak ada data baru yang disimpan/dikirim; memakai token yang sudah ada di Keystore; tidak ada endpoint baru dipanggil (reuse `/refresh` token server yang sudah ada dan sudah diuji); gagal jaringan (offline) tidak menghapus token (sudah ditest).
- Android Lint Security: 0 temuan baru (lint lulus).
- Secret scan: tidak ada secret baru di kode.
- Dependency baru: tidak ada.
- Komponen ter-export / izin baru: tidak ada.
- Risiko keamanan sisa: satu panggilan refresh tambahan per sesi app ke Strava — volume sangat kecil (1 athlete saat ini), tidak berisiko rate limit (dibahas & disetujui bersama pemilik sebelum implementasi).

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada — sesuai §4 T15.2 PHASE-PLAN, dengan satu penyesuaian teknis: tidak menambah metode `StravaApi` baru (mis. `GET /athlete`) seperti disebut sebagai opsi di §4.1; dipilih opsi "paksa refresh" yang juga disebut di R3/§4.1, karena reuse penuh jalur refresh+401 yang sudah ada dan teruji, tanpa menambah permukaan API baru. Dicatat di sini, bukan RULE-EXCEPTION karena opsi ini eksplisit disebutkan sebagai alternatif valid di rencana.

## 9. Risiko & bug yang diketahui
Tidak ada yang diketahui.

## 10. Cara menguji (untuk pemilik proyek)
1. `./gradlew test --tests "com.ridecomp.core.usecase.StravaUseCasesTest"` → 3 test baru harus hijau.
2. Manual (opsional, di HP): hubungkan Strava, lalu dari strava.com/settings/apps cabut akses RideComp, tutup app sepenuhnya (bukan hanya ke background), buka lagi → layar Strava harus langsung menunjukkan "Not Connected" tanpa perlu menunggu token kedaluwarsa.
