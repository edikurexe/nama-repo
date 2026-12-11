---
Phase: phase16-training-coach
Status: done
Depends on: T16.5 (BottomNav redesign, FAB Ride)
Related: T16.5-bottomnav-redesign/BUGS.md (BUG-fab-content-overlap, BUG-fab-capsule-grey-block, REDESIGN-fab-flat), D-166–D-168
---

# Feature Report — T16.10: FAB Ride — dari bug ketutup konten sampai redesign rata di dalam bar

**Tanggal:** 2026-12-10
**Branch:** `feature/T16.10-fix-fab-content-overlap`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Dimulai dari uji manual sebagai user awam (setelah T16.9 mulai dikerjakan) yang menemukan bug konten ketutup FAB "Ride" (BottomNav, T16.5); berakhir dengan FAB didesain ulang total setelah pemilik melihat hasil perbaikan di device dan memberi arahan langsung. Tiga langkah berurutan (D-166, D-167, D-168), hasil akhir yang dipakai hanya D-168 (dua langkah sebelumnya superseded — tetap didokumentasikan di `T16.5-bottomnav-redesign/BUGS.md` untuk jejak keputusan):

1. **BUG-fab-content-overlap** (D-166): item/kartu paling bawah di Home, Latihan, Setelan tertutup kapsul FAB, tidak bisa discroll lepas. Perbaikan sementara: padding bawah ekstra di `RideCompApp.kt`.
2. **BUG-fab-capsule-grey-block** (D-167): kapsul `surfaceAlt` di belakang lingkaran FAB terlihat sebagai blok abu-abu. Perbaikan sementara: hapus background kapsul.
3. **REDESIGN-fab-flat** (D-168, final): pemilik menilai hasil #1+#2 "kurang bagus dan natural", memberi referensi tombol "+" TikTok (rata di dalam bar, kotak membulat, tanpa label). FAB didesain ulang total: sekarang `NavFabButton` duduk rata di `Row` yang sama dengan tab lain, tidak naik di atas bar sama sekali — sehingga perbaikan #1 (padding kompensasi) jadi tidak diperlukan lagi dan dihapus.

## 2. Perubahan per lapisan (kondisi akhir setelah D-168)
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Presentation (`:ui-common`) | `component/Navigation.kt` | `RideCompBottomNav`: `Box`+`align`+`offset()` dihapus, `Row` kini langsung berisi tab kiri + `NavFabButton` (weight 1f, sejajar tab lain) + tab kanan. `NavFabCapsule` (circle+label+capsule bg, naik di atas bar) diganti `NavFabButton` (rounded-square `touchTargetMin`=56dp, tanpa label, `contentDescription` untuk TalkBack). |
| Presentation (`:ui-common`) | `theme/RideCompDimens.kt` | `bottomNavFabSize`/`bottomNavFabRise` dihapus (tidak dipakai lagi). |
| Presentation (`:app`) | `RideCompApp.kt` | Padding kompensasi `bottom = RideCompDimens.bottomNavFabRise` (ditambah untuk D-166) dihapus lagi — tidak ada lagi bagian yang naik di atas bar, `Scaffold.innerPadding` otomatis benar tanpa kompensasi manual. |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
N/A — murni perubahan layout, tidak ada resource berat.

## 5. Checklist kode
- Arsitektur: perubahan di `:ui-common` (komponen) + `:app` (konsumsi), tidak melanggar batas layer. ✅
- Tidak ada magic number baru: pakai `RideCompDimens.touchTargetMin`/`cornerRadiusButton` yang sudah ada. ✅
- A11y: `NavFabButton` tanpa label visual tapi punya `contentDescription = item.label` untuk TalkBack. ✅
- Tidak ada `!!`, catch kosong, `GlobalScope`/`runBlocking`. ✅ (tidak relevan untuk perubahan UI murni ini)

## 6. Hasil testing
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: ✅ semua lulus (dijalankan ulang setelah redesign final D-168).
- `scripts/check-docs-links.sh` & `scripts/check-status-sync.py`: exit 0.
- Uji perangkat fisik (install APK debug, device Android 15, 720×1600 320dpi), mode gelap & terang, setelah redesign final:
  - FAB Ride: kotak membulat warna accent, rata di dalam bar, tanpa label, tidak ada kapsul/blok abu-abu, tidak ada bagian yang naik di atas bar.
  - Home, Latihan, Setelan: tidak ada lagi konten yang tertutup (karena FAB tidak lagi naik di atas bar sama sekali, bukan hanya dikompensasi padding).
- LeakCanary: 0 Distinct Leaks (baseline, dicek di awal sesi).

## 7. Keamanan
Tidak relevan — perubahan tampilan UI murni, tidak menyentuh input luar, izin, atau komponen export.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
PHASE-PLAN §3 Fase 16 diperbarui: deskripsi awal "FAB-style, naik di atas bar" diganti "kotak membulat, rata di dalam bar" (D-168, disetujui pemilik langsung saat redesign diminta).

## 9. Risiko & bug yang diketahui
Tidak ada. Semua tiga temuan (BUG-fab-content-overlap, BUG-fab-capsule-grey-block, REDESIGN-fab-flat) selesai di task ini.

## 10. Cara menguji (untuk pemilik proyek)
1. Buka layar mana pun dengan BottomNav (Home/Riwayat/Latihan/Rute/Setelan) — pastikan tombol Ride di tengah berbentuk kotak membulat, rata sejajar ikon lain, tanpa kapsul/blok abu-abu di belakangnya.
2. Scroll ke bawah di Setelan & Latihan — pastikan tidak ada baris/kartu yang tertutup tombol Ride.
3. Ulangi di mode terang (Setelan → Tampilan → Terang).
