---
Phase: phase18-ui-redesign
Status: done
Depends on: -
Related: -
---

# Feature Report — T18.4: Redesign Setelan

**Tanggal:** 2026-12-10 — 2026-12-11
**Branch:** `feature/T18.4-redesign-setelan`
**Status:** Diterima (2026-12-11)

## 1. Ringkasan
`SettingsScreen.kt` ternyata sudah lumayan modern (kartu `ListCard` dikelompokkan via
`SectionCard`, `ValueTone` untuk status), berbeda dari dugaan awal rencana Fase 18. Dikerjakan
lewat 3 iterasi berdasarkan feedback pemilik langsung:

1. **Iterasi 1:** tambah `SectionHeader` "Ride"/"Aplikasi" saja → pemilik: masih monoton.
2. **Iterasi 2:** tambah `IconTile` berwarna-warni per baris (tiap section warna beda) → pemilik:
   "norak" (terlalu ramai).
3. **Iterasi 3:** profil pengendara dipromosikan jadi **hero card** di paling atas (keluar dari
   grup "Ride"), dan 17 section sisanya **dikelompokkan ulang berdasarkan fungsi** jadi 5 grup
   (bukan 2 grup generik "Ride"/"Aplikasi"): *Sepeda & aktivitas*, *Saat ride*, *Tampilan & peta*,
   *Data & integrasi*, *Lainnya* — tiap grup **satu warna ikon konsisten**, bukan rainbow per baris.
4. **Iterasi 4:** hero diperbesar & dikasih baris `Badge` (berat, FTP, jumlah sepeda);
   `WarningCard` dapat parameter opsional `iconRes` (ikon baterai) — pemilik: "kurang bagus,
   redesign dan anti slop".
5. **Iterasi 5:** hero dirombak total jadi kartu solid `colors.accent` penuh dengan baris angka
   besar ala `DataField` ("70 KG", "— FTP", "1 SEPEDA") memakai bahasa visual khas RideComp sendiri
   (02-DESIGN §1: angka besar, label kecil) — bukan lagi ikon-dalam-kotak + badge + border generik.
6. **Iterasi 6 (final):** pemilik: jangan ada hero sama sekali, dan warning jangan jadi kartu
   sendiri — gabung jadi kategori seperti item lain. **Hero card dan `WarningCard` dihapus total**
   dari layar ini: `PROFILE` dipindah jadi baris pertama grup "Profil & Sepeda" (sebelumnya "Profil
   & Sepeda" bernama "Sepeda & Aktivitas"), `BATTERY_HELP` dipindah jadi baris di grup "Lainnya" —
   keduanya kini `ListCardRow` biasa, sama persis perlakuannya dengan 16 section lain.

## 2. Perubahan per lapisan (keadaan final)
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain/Data/Platform | — | Tidak disentuh |
| Presentation (`:feature-settings`) | `ui/SettingsScreen.kt` | `SettingsGroup` (5 grup fungsional, satu tint ikon per grup, `PROFILE`+`BATTERY_HELP` ikut jadi baris biasa di grup); `SECTION_ICONS` map (ikon per section); `batteryHelpSubtitle()` (pesan per-merek HP, dipakai sebagai `subtitle` baris) |
| Presentation (`:ui-common`) | `component/Cards.kt` | `WarningCard` dapat parameter opsional `iconRes: Int? = null` (tidak dipakai lagi di Setelan setelah iterasi 6, tapi tersedia untuk pemanggil lain — default `null` tidak mengubah perilaku 3 pemanggil existing) |
| Presentation | `res/values(-in)/strings.xml` | String baru: `settings_group_bike/ride/display/data/other` (judul `settings_group_bike` final: "Profil & sepeda") |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak relevan (murni Compose UI).

## 5. Checklist kode
- [x] Reuse `RideCompCard`, `IconTile`, `SectionHeader` existing — tidak ada komponen baru
- [x] Tidak ada aset ikon baru — 18 section tetap dipetakan ke ikon vector yang sudah ada
      (`SECTION_ICONS`), hanya warnanya kini ditentukan per grup, bukan per section
- [x] Tidak menyentuh ViewModel/use case/model — `ProfileHeroCard` pakai fungsi `profileSummary()`
      yang sudah ada
- [x] Pemetaan ikon tetap via `Map` (hindari `CyclomaticComplexMethod` detekt, ambang 15)
- [x] `ktlintFormat` dijalankan sekali untuk merapikan spasi parameter kelas `SettingsGroup`

## 6. Hasil testing
- Unit test baru: 0 (murni UI)
- `./gradlew ktlintCheck detekt lint test koverVerify`: ✅ (beberapa kali `ktlintFormat` dijalankan
  antar iterasi untuk `MaxLineLength`/spacing)
- `./gradlew :app:assembleDebug`: ✅
- Uji perangkat (realme, Android 15, build debug), screenshot tiap iterasi; **final (iterasi 6)**:
  - Grup **"PROFIL & SEPEDA"** (biru): "Profil pengendara" (70 kg · FTP —), "Sepeda saya", "Profil
    aktivitas" — semua baris seragam ✅
  - Grup **"SAAT RIDE"** (oranye): Layar & baterai, Jeda & lanjut otomatis, Pengingat, Keselamatan ✅
  - Grup **"LAINNYA"** (abu): Bantuan & panduan, **"HP saya mematikan app"** (kini baris biasa
    dengan subtitle "Panduan Autostart & baterai untuk realme", bukan kartu kuning sendiri),
    Pembaruan aplikasi, Lisensi open source ✅
  - Tidak ada kartu/hero/warning-box berdiri sendiri lagi di layar ini — seluruhnya konsisten
    `ListCardRow` dalam `ListCard` per grup

## 7. Keamanan
Tidak relevan — tidak ada input eksternal/komponen baru/izin baru.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Mockup awal Fase 18 untuk Setelan tidak secara eksplisit menyebut "hero card" atau "grouping
  fungsional" — ini muncul dari iterasi feedback pemilik langsung di sesi ini (lihat §1), bukan
  dari rencana ① awal. Perubahan tetap dalam batas UI-only (tidak menyentuh ViewModel/state).

## 9. Risiko & bug yang diketahui
Tidak ada yang diketahui — semua grup dan hero card terverifikasi visual di device.

## 10. Cara menguji (untuk pemilik proyek)
1. `git checkout feature/T18.4-redesign-setelan`, install debug APK.
2. Buka tab **Setelan** → cek hero card "Profil pengendara" di paling atas (border oranye).
3. Scroll: cek 5 grup dengan judul & warna ikon berbeda (Sepeda & aktivitas = biru, Saat ride =
   oranye, Tampilan & peta = hijau, Data & integrasi = kuning, Lainnya = abu-abu).
