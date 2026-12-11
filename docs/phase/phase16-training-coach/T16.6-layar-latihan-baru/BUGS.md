---
Phase: phase16-training-coach
Status: done
Depends on: -
Related: T16.6 REPORT.md
---

# Bug — T16.6: Layar Latihan baru

| # | Status | Ditemukan | Ringkasan | Perbaikan |
|---|---|---|---|---|
| BUG-1 | fixed | Uji perangkat (sesi 1) | `GenerateDailyPlanUseCase` hanya dipicu dari trigger simpan/hapus ride (T16.3); setelah user set objektif baru tanpa ride, kartu "Hari ini"/"Besok" tidak pernah muncul karena `daily_plans` belum pernah digenerate untuk profil itu. | `TrainingViewModel` memanggil `GenerateDailyPlanUseCase` begitu goal aktif terbaca/berubah (bukan hanya menunggu ride berikutnya), sebelum memuat dashboard. Diverifikasi ulang di perangkat (sesi 2): kartu muncul langsung setelah goal diset. |

## Catatan non-bug (observasi uji perangkat, didokumentasikan untuk transparansi)
- Alasan "Form lagi rendah" muncul untuk profil baru tanpa histori beban sama sekali (TSB default 0.0 < `FORM_FRESH`). Sesuai logika `DailyPlanEngine` (D-155), bukan bug, tapi wording bisa terasa janggal untuk pengguna baru — kandidat perbaikan wording di fase berikutnya, bukan blocker T16.6.
- Kartu "Rencana latihan" (T7.4, training plan terstruktur seperti Zone2 Base/Gran Fondo) tetap tampil apa adanya di bawah kartu goal baru; ini fitur berbeda yang sudah ada sebelum Fase 16, di luar lingkup T16.6.
- Chip "Bangun ketahanan" tampil ter-highlight secara default saat sheet dibuka dari state kosong (belum ada pilihan) — kosmetik, tidak mencegah fungsi karena memilih langsung menyimpan.
