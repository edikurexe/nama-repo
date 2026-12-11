---
Phase: phase11-ux-analysis-maps
Status: done
Depends on: T11.8
Related: T11.10
---

# Feature Report — T11.9: Pilihan tema

**Tanggal:** 2026-11-20
**Branch:** `feature/T11.9-theme-choice`
**Status:** Selesai (opsi dipilih pemilik; uji HP lulus)

## 1. Ringkasan
Setelan → **Tampilan** (baris baru di kartu aplikasi, dekat Bahasa, menampilkan tema terpilih) → **Tema: Gelap · Terang · Ikuti HP**, default **Gelap** sehingga pengguna lama tidak melihat perubahan. Ketuk langsung berlaku tanpa restart. Status bar, navigation bar, dan latar jendela mengikuti tema aplikasi. Aplikasi yang dibuka dengan tema Terang langsung tampil terang di frame pertama berkat salinan tema di SharedPreferences. Hitung mundur insiden tetap gelap di semua tema.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `AppTheme` (`SettingsModels.kt`), `SettingsRepository.observeTheme/setTheme`, `ThemeUseCases.kt` (`ObserveAppThemeUseCase`, `SetAppThemeUseCase`) | Default `AppTheme.DEFAULT = DARK` |
| Data (`:data`) | `SettingsKeys.THEME = "app.theme"`, `SettingsRepositoryImpl` | Tanpa migrasi (tabel key-value) |
| Platform (`:platform`) | `ThemeCache` | Salinan di SharedPreferences `ridecomp_theme`, dibaca sebelum frame pertama (RULE-EXCEPTION baca disk kecil, seperti bahasa D-88) |
| Presentation (`:feature-settings`) | `DisplayUi.kt` (`DisplayRoute`, `ThemeChooser`, preview), `DisplayViewModel`, `SettingsSection.DISPLAY`, ringkasan baris, string en/id | Pola layar sama dengan Bahasa |
| Presentation (`:feature-ride`) | `IncidentCountdown` | Dibungkus `RideCompTheme(DARK)` |
| App (`:app`) | `AppThemeRoot.kt`, `MainActivity`, `RideCompNavHost` (rute `display`), `UseCaseModule` | Root menulis setiap nilai dari tabel `settings` ke salinan; `enableEdgeToEdge` dengan gaya bar sesuai tema |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Satu Flow Room `settings` (`app.theme`) di root | `collectAsStateWithLifecycle` di `setContent` | Saat activity berhenti (lifecycle) | LeakCanary 0 leak |

## 5. Checklist kode
- [x] Satu sumber data: tabel `settings`; SharedPreferences hanya salinan yang selalu ditimpa dari sumber (D-126).
- [x] Tanpa magic number (scrim bar sebagai konstanta bernama), tanpa `!!`, `when` exhaustive untuk `AppTheme`.
- [x] Preview `@ThemePreviews`; string en/id.

## 6. Hasil testing
- Unit test: `SettingsViewModelsTest` (`DisplayViewModel`: mulai Gelap, pilihan tersimpan & tampil). Test lain diperbarui untuk `SettingsUseCases` baru.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ BUILD SUCCESSFUL, exit 0.
- Uji perangkat (realme RMX3830, mode HP terang, build debug `install -r`; subagent Sonnet):
  - Setelan → "Tampilan · Gelap" di antara Peta dan Bahasa; layar Tampilan dengan judul TEMA dan 3 kartu, pilihan diberi garis oranye.
  - Terang: langsung berubah, ikon status bar gelap terbaca; baris Setelan "Terang". Ride, Riwayat, detail ride (peta, grid, Hasil, grafik), Rute, Sensor: tidak ada teks/ikon yang hilang (audit kontras lengkap = T11.10).
  - Buka dingin dalam Terang: splash sistem hitam ±1,5–2 dtk (jendela pembuka sistem, sebelum kode aplikasi), lalu frame aplikasi pertama sudah terang; tidak ada kedip konten gelap.
  - Ikuti HP: terang, sesuai mode HP (terang).
  - Kembali ke Gelap; buka dingin → gelap. **Setelan pemilik dikembalikan ke Gelap.**
  - Logcat: tanpa FATAL, tanpa leak.

## 7. Keamanan
- Checklist §D: tidak ada izin, jaringan, atau komponen ter-export baru. SharedPreferences privat (`MODE_PRIVATE`) berisi nama tema saja (bukan data sensitif); nilai tak dikenal jatuh ke default. 13 poin: N/A atau tidak berubah.
- Android Lint Security: 0 temuan. Secret scan: hook pre-commit bersih.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- RULE-EXCEPTION `ThemeCache.read`: satu baca SharedPreferences di thread utama sebelum frame pertama (pilihan pemilik "cegah kedip", D-126).
- 02-DESIGN dulu menyebut tema per profil aktivitas; diganti satu tema untuk seluruh aplikasi sesuai rencana Fase 11 (D-110), dokumen diperbarui.

## 9. Risiko & bug yang diketahui
- Splash sistem tetap hitam pada tema Terang (Android menggambarnya sebelum aplikasi bisa membaca setelan).
- Tidak diuji: "Ikuti HP" saat HP mode gelap, dan perubahan mode HP saat aplikasi terbuka (pengujian tidak boleh mengubah setelan HP). Logikanya memakai `isSystemInDarkTheme()` bawaan Compose.
- StrictMode: satu baris tanpa stack di thread latar saat tema diganti (bukan thread utama; pola sama dengan baris MapLibre di T11.8, kemungkinan peta memuat ulang gaya), plus baris saat aplikasi dibuka yang sudah ada sebelumnya. Dicatat untuk task `fix/` StrictMode terpisah.

## 10. Cara menguji (untuk pemilik proyek)
1. Setelan → Tampilan → Terang: semua layar langsung terang.
2. Tutup paksa aplikasi lalu buka: setelah splash, aplikasi langsung terang.
3. Ikuti HP: ubah mode gelap HP, kembali ke aplikasi: tema ikut.
