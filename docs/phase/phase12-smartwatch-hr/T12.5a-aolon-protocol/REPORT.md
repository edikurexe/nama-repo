---
Phase: phase12-smartwatch-hr
Status: done
Depends on: T12.1, T12.2
Related: T12.5b, T12.5c
---

# Feature Report — T12.5a: Identifikasi protokol Aolon (go/no-go)

**Tanggal:** 2026-11-21
**Branch:** `docs/T12.5a-aolon-protocol`
**Status:** Selesai. **Lolos bersyarat** (D-135).

## 1. Ringkasan
Aolon GTR 3 (aplikasi GloryFit) tidak punya layanan HR standar (T12.1/T12.2). Lalu lintas BLE antara GloryFit dan jam direkam dengan HCI snoop log, lalu dibuktikan tanpa GloryFit memakai nRF Connect. Hasilnya: satu perintah (`FD 11 02 01`) cukup untuk memulai mode olahraga, dan jam lalu mengirim detak jantung real-time. Tidak perlu bonding, kunci, maupun akun. Format lengkap ada di `04-INTEGRATIONS.md` §A.5a.

## 2. Perubahan per lapisan
Tidak ada kode. Dokumen yang diperbarui:
- `04-INTEGRATIONS.md` §A.5a (baru)
- `smartwatch-compat.md`
- `phase/phase12-smartwatch-hr/PHASE-PLAN.md` (status, risiko)
- `06-ROADMAP.md`, `MEMORY.md`
- `DECISIONS.md` (D-135)

## 3. Dependency baru
Tidak ada. Alat uji di HP: nRF Connect (sudah terpasang). Analisis log memakai skrip Python kecil di scratchpad, tanpa Wireshark dan tanpa paket baru di Mac.

## 4. Resource & siklus hidup
Tidak ada resource baru di aplikasi. Selama uji, GloryFit dihentikan paksa (atas persetujuan pemilik) dan nRF Connect memegang koneksi. Setelah uji, koneksi terputus dan tidak ada bonding yang tersisa ("NOT BONDED").

## 5. Checklist kode
N/A (tanpa kode).

## 6. Hasil pengujian
| Uji | Hasil |
|---|---|
| Rekaman GloryFit (11:46–11:50) | Perintah ke `0x33F1`, jawaban di `0x33F2`. Mode olahraga: `FD 11 02 01`, HR `FD 02 <bpm>` 74–96 bpm, penghitung waktu `FD 44` tiap 1 dtk, berhenti `FD 00 02 01`. "Ukur sekarang" hanya memberi 1 nilai setelah ±30 dtk |
| nRF Connect 4 mnt (12:05–12:09) | Tanpa perintah pembuka, tanpa `FD 44`: 62 paket HR 71–93 bpm. Nilai pertama 0 setelah 5 dtk, nilai nyata setelah 15 dtk. Jeda median 2,7 dtk, maks 12,9 dtk. Tidak ada dua paket berurutan yang nilainya sama (kirim saat berubah). Tidak putus |
| nRF Connect 10 mnt (12:15–12:23) | 80 paket HR 73–91 bpm, jeda median 4,2 dtk, maks 19,8 dtk. **Putus sendiri pukul 12:23:30, HCI reason 0x08 (Connection Timeout)**, 5 dtk setelah paket terakhir. Interval koneksi 300 ms, supervision timeout 5 dtk |

## 7. Keamanan
- Rekaman mentah tidak masuk repo. Isinya data pribadi, misalnya teks balasan cepat dan alamat jam. Bugreport dihapus setelah log Bluetooth diekstrak, dan sisa log ada di scratchpad sesi.
- Clean-room: hanya rekaman perangkat sendiri, tidak memakai kode AGPL.
- Validasi input untuk T12.5b: panjang paket, rentang 30–230 bpm.

## 8. Penyimpangan dari spesifikasi
- Kriteria "≥ 1 nilai per 1–2 dtk" diganti dengan "setiap perubahan terkirim + aliran ≥ 10 mnt" (D-135). Alasannya, jam hanya mengirim saat nilai berubah.
- Uji stabilitas 10 mnt belum lolos penuh (putus di 7,5 mnt). Penentuan akhir ada di T12.5c, dengan sambung ulang otomatis.
- Analisis tanpa Wireshark (skrip Python).

## 9. Risiko
1. Putus koneksi (0x08). Penyebabnya bisa sinyal terhalang atau firmware tanpa penghitung `FD 44`. Mitigasi di T12.5b: kirim `FD 44`, sambung ulang lalu kirim `FD 11` lagi.
2. Jam mungkin mencatat sesi olahraga sendiri yang lalu tersinkron ke GloryFit (belum diamati).
3. Pembaruan firmware atau GloryFit bisa mengubah protokol, sehingga fitur diberi label eksperimental.

## 10. Cara menguji ulang
1. Tutup GloryFit, buka nRF Connect, lalu CONNECT ke jam.
2. Di layanan `0x55FF`, nyalakan notifikasi `0x33F2`.
3. Tulis BYTE ARRAY `FD110201` ke `0x33F1`. Setelah ±15 dtk muncul `FD-02-<bpm>`.
4. Hentikan dengan `FD000201`.
