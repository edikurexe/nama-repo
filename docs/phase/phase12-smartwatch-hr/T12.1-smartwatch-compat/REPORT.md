---
Phase: phase12-smartwatch-hr
Status: done
Depends on: -
Related: T12.2, T12.3, T12.5a
---

# Feature Report — T12.1: Uji kompatibilitas jam tangan

**Tanggal:** 2026-11-19
**Branch:** `docs/T12.1-smartwatch-compat`
**Status:** Selesai 2026-11-21. Huawei Watch Fit 5 Pro (A1, didukung) dan Aolon GTR 3 (B, tidak didukung lewat standar) diuji.

## 1. Ringkasan
Huawei Watch Fit 5 Pro dengan **berbagi detak jantung** menyala langsung terbaca sebagai sensor HR standar (BLE `0x180D`) **tanpa perubahan kode**: muncul di Sensor → Cari sensor, sambung otomatis saat ride, HR terekam 1 Hz selama 10 menit tanpa putus. Dengan berbagi HR mati, pindaian selesai bersih (0 hasil) dan ride tetap merekam tanpa HR; saat berbagi HR dinyalakan lagi, RideComp tersambung sendiri. Hasil per model dicatat di [`phase/phase12-smartwatch-hr/T12.1-smartwatch-compat/TEST.md`](TEST.md).

Dikerjakan sebelum Fase 11 selesai atas izin pemilik untuk pembagian tugas (S1/D-114, D-123).

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | — | Tidak ada perubahan |
| Data (`:data`) | — | Tidak ada perubahan |
| Platform (`:platform`) | — | Tidak ada perubahan |
| Presentation (`:feature-*`) | — | Tidak ada perubahan |
| Dokumen | `docs/phase/phase12-smartwatch-hr/T12.1-smartwatch-compat/TEST.md` (baru), laporan ini, `DECISIONS.md` (D-123), `phase/phase12-smartwatch-hr/PHASE-PLAN.md` (status T12.1 + baris Huawei Watch Fit 5 Pro), `STATUS.md`, `docs/INDEX.md` | Tabel kompatibilitas, cara uji, status. Centang `- [x]` di `06-ROADMAP.md`/`phase/phase12-smartwatch-hr/PHASE-PLAN.md` §4/`STATUS.md` menunggu pemilik menerima laporan (dan uji Aolon) |

## 3. Dependency baru
Tidak ada. Alat bantu uji di HP: nRF Connect (bukan bagian aplikasi).

## 4. Resource & siklus hidup
Tidak ada resource baru. Pelepasan resource yang sudah ada diverifikasi dengan jam tangan sungguhan:

| Resource | Diakuisisi | Dilepas | Diverifikasi dengan |
|---|---|---|---|
| Koneksi BLE GATT (jam tangan) | Ride dimulai (±2,8 dtk) | Tombol **Selesai** (22:17:51) & **Buang ride** (22:54:29) | Logcat `BluetoothGatt: close()` + `unregisterApp()` |
| Scan BLE | Cari sensor | Timeout 15 dtk | `dumpsys bluetooth_manager` (scan 15.039 ms, berhenti) |
| Foreground service, wakelock, GPS | Ride dimulai | Ride selesai | `dumpsys activity services` / `power` / `location`: tidak ada milik RideComp |

## 5. Checklist kode
N/A: task ini hanya uji perangkat dan dokumen, tidak ada kode yang diubah.

## 6. Hasil testing
- Unit test baru: tidak ada (tidak ada kode).
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug`: lihat §6a.
- LeakCanary: tidak ada laporan leak selama sesi uji.
- StrictMode: **1 temuan lama, tidak terkait jam tangan**: `Untagged socket detected` dari `GitHubReleaseSource.kt:37` (cek pembaruan, muncul 2× di sesi). Diusulkan sebagai task perbaikan terpisah (§9).
- Crash: 0 (`FATAL EXCEPTION` tidak ada di logcat sesi).
- Uji perangkat: Sony Xperia XZ (F8331), Android 8.0 (API 26 = minSdk), RAM 2,8 GB, **build debug** 0.9.3. Build rilis tidak dipakai karena kunci rilis hanya di laptop pemilik; untuk uji kompatibilitas BLE build debug cukup (log BLE terlihat). Tidak ada pengukuran performa di task ini.

| Uji | Hasil |
|---|---|
| A: berbagi HR menyala, Cari sensor | Muncul sebagai `HUAWEI WATCH HR-E57` (kasus **A1**), dipasangkan sebagai sensor HR, baterai jam tangan terbaca |
| A: ride 10:38 | 612 sampel, 608 berisi HR (4 kosong = detik pertama sebelum tersambung), HR rata-rata 85, maks 91; 0 putus-sambung; baterai jam tangan 53 → 52 % |
| B: berbagi HR mati, Cari sensor | Selesai 15 dtk, 0 hasil, pesan "Tidak ada sensor baru…", tidak crash |
| B: ride dengan jam tangan tersimpan, berbagi HR mati | Rekaman jalan, kolom HR disembunyikan, coba sambung 20 dtk dengan jeda 2/4/8/15 dtk, tidak crash |
| Pulih: berbagi HR dinyalakan di tengah ride | Tersambung sendiri pada percobaan berikutnya, HR tampil lagi (78 bpm) |

### 6a. Verifikasi Gradle
`./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` → `BUILD SUCCESSFUL in 2m 50s`, exit 0 (2026-11-19, Mac kolaborator, JDK 21 dari toolchain Gradle).

## 7. Keamanan
- Checklist §D (13 poin): semua **N/A**, tidak ada diff kode (tidak ada input luar, komponen, data sensitif, file, PendingIntent, jaringan, SQL, rahasia, izin, dependency, pesan error, fitur debug, maupun SMS/kartu share baru).
- Dokumen tidak memuat alamat BLE lengkap jam tangan (hanya akhiran yang memang tampil di nama perangkat).
- Secret scan: hook pre-commit dengan gitleaks 8.30.1.

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Spesifikasi T12.1 menyebut "minimal Aolon milik pemilik"; Aolon ada di tangan pemilik dan belum diuji. Baris Aolon disediakan di tabel kompatibilitas.
- Build debug, bukan rilis (alasan di §6).

## 9. Risiko & bug yang diketahui
1. **Frekuensi kirim asli jam tangan belum terukur.** RideComp menyimpan nilai HR terakhir per detik; nilai sama bertahan sampai 27 dtk saat duduk. W2 (≥ 1 nilai/dtk) dipastikan saat ride sungguhan atau dengan nRF Connect.
2. Uji di dalam ruangan, HP diam (tanpa GPS). Uji lapangan W2 belum.
3. Pesan pindai kosong menyebut sabuk/pedal tetapi tidak menyebut "nyalakan berbagi HR di jam tangan" → masukan untuk T12.3.
4. Waktu pulih terburuk ±35 dtk setelah jam tangan kembali berbagi HR (timeout 20 dtk + jeda 15 dtk). Sesuai desain; dicatat untuk panduan T12.3.
5. Temuan StrictMode lama di cek pembaruan (§6) → usul task `fix/` terpisah.

## 9a. Tambahan 2026-11-21: Aolon GTR 3
Diuji bersama T12.2 (realme RMX3830, Android 15, build release lokal). Jam tidak mengiklankan layanan HR; dengan **Tampilkan semua perangkat Bluetooth** muncul sebagai `Aolon GTR3(ID-A05B)`, dan **Periksa** menemukan tidak ada Heart Rate Service setelah tersambung → kasus **B**. Koneksi pemeriksaan ditutup (`close()` + disconnect, logcat). Jalur berikutnya untuk jam ini hanya T12.5a (protokol GloryFit, go/no-go). Detail di [`T12.2-wide-scan.md`](../T12.2-wide-scan/REPORT.md) dan tabel kompatibilitas.

## 10. Cara menguji (untuk pemilik proyek)
Ikuti "Cara menguji jam tangan berikutnya" di [`phase/phase12-smartwatch-hr/T12.1-smartwatch-compat/TEST.md`](TEST.md), mis. dengan jam tangan Aolon.
