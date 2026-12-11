---
Phase: phase12-smartwatch-hr
Status: done
Depends on: -
Related: T12.5b
---

# Feature Report — T12.3: UX & panduan jam tangan

**Tanggal:** 2026-11-21
**Branch:** `feature/T12.3-watch-guide`
**Status:** Menunggu review pemilik (lewat Pull Request)

## 1. Ringkasan
Sensor yang namanya menunjukkan jam tangan atau gelang (mis. `HUAWEI WATCH HR-E57`, `Aolon GTR3`) kini tampil dengan **ikon jam** dan label **"Jam tangan · Detak jantung"**, baik di sensor tersimpan maupun hasil pindai. Bantuan punya topik baru **"Detak jantung dari jam tangan"**: cara menyalakan broadcast HR untuk Garmin, Polar, COROS, Suunto, Amazfit/Zepp, Xiaomi Smart Band, dan Huawei, serta catatan bahwa jam tanpa fitur ini (mis. Aolon/GloryFit) belum bisa dipakai. Pesan "Tidak ada sensor baru" dan "… tidak membagikan detak jantung" punya tautan **"Pakai jam tangan? Cara berbagi detak jantung"** ke topik itu.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Domain (`:core`) | `engine/sensors/WatchDetection.kt` (baru) | `WatchNames.WATCH_PARTS` / `NOT_A_WATCH`, `isLikelyWatch(name)`: fungsi murni, hanya petunjuk tampilan |
| Domain (`:core`) | `model/GuideModels.kt` | `GuideTopic.WATCHES` setelah `SENSORS` |
| Design system (`:ui-common`) | `res/drawable/ic_watch.xml` (baru) | Ikon jam, gaya garis sama dengan ikon lain |
| Presentation (`:feature-sensors`) | `SensorsScreen` | `SensorCard(isWatch)`, `watchLabel()`, aksi panduan di banner pindai kosong & "tidak membagikan"; parameter `onOpenWatchGuide` di Route/Screen; 2 string en/id |
| Presentation (`:feature-settings`) | `GuideUi.kt` | Judul/ringkasan/isi topik `WATCHES`; 3 string en/id |
| App | `RideCompNavHost` | Tautan membuka `help/WATCHES` |

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak ada resource baru (tidak ada koneksi, pindai, listener, atau penyimpanan baru).

## 5. Checklist kode
- [x] Dependency rule: logika pengenalan di `:core` (Kotlin murni); feature hanya memanggilnya.
- [x] Tanpa `!!`, tanpa magic string: kata kunci di satu tempat (`WatchNames`), teks di `strings.xml` en/id.
- [x] `when` exhaustive untuk `GuideTopic` (3 pemetaan diperbarui, tanpa `else`).
- [x] Screen stateless; preview diperbarui (`onOpenWatchGuide = {}`).
- [x] KDoc untuk API publik `:core` baru.
- [x] Target sentuh: aksi banner memakai `BannerAction` yang ada.
- N/A: konkurensi, DB, migrasi, resource siklus hidup.

## 6. Hasil testing
- Unit test baru `WatchDetectionTest` (4 test, lulus): nama dari uji perangkat (Huawei, Aolon) dikenali; lini jam Garmin/Polar/COROS/Suunto/Amazfit/Xiaomi Band dikenali tanpa peduli huruf besar-kecil; strap & sensor dari merek yang sama (HRM-Dual, Polar H10, Verity Sense, TICKR, COROS HRM, Amazfit Helio Strap, KICKR) **tidak**; nama kosong bukan jam.
- `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` → `BUILD SUCCESSFUL in 4m 5s`, exit 0. Peringatan lint yang muncul (`ride_settings_battery_saver_description`) berasal dari string lama, bukan task ini.
- Crash / StrictMode / LeakCanary: 0 di logcat proses aplikasi selama uji.
- Uji perangkat: Sony Xperia XZ (F8331), Android 8.0, **build debug** (kunci rilis hanya di laptop pemilik; task ini tidak mengubah performa).

| Uji | Hasil |
|---|---|
| Sensor tersimpan Huawei Watch Fit 5 Pro | Ikon jam merah, "Jam tangan · Detak jantung · Baterai 52%" |
| Cari sensor tanpa hasil | Banner "Tidak ada sensor baru…" + tautan "Pakai jam tangan? Cara berbagi detak jantung" |
| Ketuk tautan | Membuka "Detak jantung dari jam tangan"; daftar merek tampil utuh (tanda `&`, `>` dan kutip benar) |

## 7. Keamanan
- Checklist §D: (1) nama BLE hanya dicocokkan sebagai teks, tidak disimpan/di-log di tempat baru; (2)–(13) N/A: tidak ada komponen, data sensitif, file, PendingIntent, jaringan, SQL, rahasia, izin, dependency, pesan error teknis, fitur debug, atau SMS/kartu share baru.
- Android Lint Security: 0 temuan baru. Secret scan: hook pre-commit (gitleaks).

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
- Spesifikasi menyebut "nama/appearance BLE"; dipilih **nama saja** (D-137) agar tanpa migrasi dan berlaku untuk sensor lama.
- Panduan di pesan "tidak ditemukan" berupa **tautan** ke topik Bantuan, bukan teks per merek di banner (banner tetap pendek).

## 9. Risiko & bug yang diketahui
1. Jam dengan nama di luar daftar tetap tampil sebagai "Detak jantung" biasa (tetap berfungsi, hanya tanpa label jam). Daftar bisa ditambah di `WatchNames`.
2. Langkah Suunto & Amazfit belum dari halaman resmi (tidak ditemukan); hanya nama fitur & batasan. Xiaomi hanya Smart Band 10 Pro/11 yang terkonfirmasi.
3. Nama menu jam dibiarkan dalam bahasa Inggris; di jam berbahasa Indonesia namanya bisa berbeda (dicatat di teks Huawei).
4. Sumber panduan: Garmin Forerunner 965 manual (garmin.com), support.polar.com (HR sensor mode, Ignite 3), support.coros.com (Broadcasting Heart Rate), consumer.huawei.com (HR Data Broadcasts), mi.com FAQ Band 10 Pro/11; Suunto release notes Race 2 dan blog HypeRate (bukan resmi) untuk Amazfit.

## 10. Cara menguji (untuk pemilik proyek)
1. Sensor: jam tersimpan (mis. Huawei) tampil dengan ikon jam dan "Jam tangan · …".
2. Cari sensor tanpa sensor baru → ketuk "Pakai jam tangan? Cara berbagi detak jantung".
3. Setelan → Bantuan: topik "Detak jantung dari jam tangan" ada setelah "Menyambungkan sensor".

## 11. Tambahan: penggabungan dengan versi agent (2026-11-21)
Agent juga mengerjakan T12.3 tanpa mengecek PR #3 yang sudah dibuka, lalu versi itu ter-merge ke `main`. Atas keputusan pemilik, versi agent di-revert (`7ea2041`), PR #3 di-merge di atas T12.5b (`11be463`), lalu ditambahkan bagian versi agent yang belum ada di PR #3 (D-138):
- Topik Bantuan menjadi **"Sumber detak jantung"** dengan tiga sumber: sensor HR, jam dengan broadcast HR, dan jam tanpa broadcast HR yang didukung khusus (**Aolon GTR 3, eksperimental**, sesuai T12.5b). Ini menggantikan kalimat lama "Aolon … belum bisa". Langkah per merek dari PR #3 tetap, kini sebagai butir "•" yang menjorok, ditambah catatan akurasi HR pergelangan.
- **Baris tetap "Cara menyambungkan detak jantung"** di kartu sakelar pindai luas, membuka topik yang sama, untuk semua level pengguna.
- Ikon jam juga untuk jam GloryFit (`isGloryFitWatch`), apa pun namanya.
- Konflik saat merge: D-136 milik T12.3 dinomori ulang menjadi **D-137** (D-136 = T12.5b); subtitle eksperimental GloryFit dipertahankan bersama label jam.

Verifikasi gabungan: `./gradlew ktlintCheck detekt lint test koverVerify assembleDebug` → exit 0; build release lokal dipasang di realme RMX3830 (Android 15).
