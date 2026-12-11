# Rencana Fase 15: Strava Webhook & Penanganan Deauthorization

**Status:** rencana, menunggu persetujuan pemilik.
**Acuan:** `docs/reports/DECISIONS.md` D-79/D-80/D-82/D-84 (desain Strava satu ketukan, token server stateless); `server/strava-token-server/` (Worker); `core/src/main/kotlin/com/ridecomp/core/usecase/StravaUseCases.kt`.

---

## 1. Permintaan

Strava menolak sementara pengajuan kenaikan kapasitas atlet (kuota 10 sudah penuh). Syarat sebelum bisa mengajukan lagi:

1. Implementasikan webhook, bukan polling API, untuk menerima update aktivitas.
2. Kelola token athlete yang stale/deauthorized dengan baik — app yang aktif mengelola deauthorization menjaga jumlah athlete terhubung tetap rendah dan jadi syarat kelayakan kenaikan kapasitas.

## 2. Kondisi saat ini (hasil audit kode)

- RideComp **tidak pernah polling** endpoint aktivitas Strava — app hanya push (upload FIT ride ke Strava), tidak ada sinkronisasi baca balik. Jadi makna literal "ganti polling dengan webhook" tidak berlaku untuk app ini, tapi Strava tetap mewajibkan endpoint webhook ada.
- Token server (`server/strava-token-server/worker.js`) **stateless by design** (D-82): tidak menyimpan token atau mapping athlete_id ↔ device apa pun. Ini prinsip keamanan yang disengaja (SEC-AUTH), bukan celah — jadi tidak boleh diubah jadi menyimpan data pengguna demi fitur ini.
- Token Strava hanya ada di HP masing-masing pengguna (`AndroidStravaAccountStore`, terenkripsi Keystore, `noBackupFilesDir`).
- Deauthorization **sudah terdeteksi sebagian**: `GetStravaAccessTokenUseCase.refresh()` — jika refresh token ditolak (401), token lokal langsung dihapus (`tokens = null`). Tapi ini hanya terpicu saat app refresh token, yaitu saat token mau kedaluwarsa (~tiap 6 jam) dan app dibuka (BAT-05, tidak ada proses latar belakang). Jeda antara revoke di sisi pengguna dan app menyadarinya bisa cukup lama.
- **Tidak ada sistem login/akun RideComp sendiri.** Koneksi Strava bersifat per-HP, lokal, tanpa identitas pengguna di server mana pun. Webhook `deauthorization` dari Strava membawa `athlete_id`, tapi Worker stateless tidak tahu HP mana yang punya athlete_id itu — **tidak ada jalur push dari Worker ke HP** (tidak ada FCM/infra notifikasi). Desain fase ini harus tetap jalan tanpa melanggar prinsip ini.

## 3. Keputusan

| # | Keputusan | Catatan |
|---|---|---|
| R1 | Tambah endpoint `GET/POST /webhook` di Worker: `GET` membalas `hub.challenge` untuk verifikasi subscription Strava, `POST` menerima event dan **selalu membalas 200 secepatnya** tanpa menyimpan apa pun (prinsip stateless D-82 dipertahankan) | Memenuhi syarat "webhook ada", tanpa menyimpan data athlete di server |
| R2 | Event `deauthorization` dari webhook **tidak bisa dan tidak perlu** memicu aksi ke HP tertentu (tidak ada mapping athlete↔device) — webhook di sini murni kepatuhan subscription, bukan jalur utama deteksi revoke | Dijelaskan eksplisit di catatan resubmission ke Strava supaya tidak disangka setengah jalan |
| R3 | Deteksi revoke di app dipercepat: tiap kali app dibuka dan status Strava `Connected`, lakukan pengecekan validitas token (pakai access token yang ada untuk satu panggilan API ringan, atau paksa refresh bila lewat ambang tertentu) — bukan hanya menunggu token hampir kedaluwarsa | Memperkecil jeda "tampak connected padahal sudah revoked"; tidak menambah proses latar belakang (tetap sesuai BAT-05) |
| R4 | Subscription webhook ke Strava (`POST https://www.strava.com/api/v3/push_subscriptions`) dibuat **manual sekali oleh pemilik** (curl/Postman) saat deploy, bukan dari dalam app — app tidak perlu tahu subscription id | Tidak menambah kompleksitas di app; sesuai pola "secret & setup Strava di luar repo" (D-79) |
| R5 | Tidak ada perubahan skema DB, tidak ada dependency baru (DEP-02 aman), tidak ada perubahan ke prinsip "tanpa login/akun RideComp" | — |

## 4. Prinsip teknis

**T15.1 — Endpoint webhook di Worker**
1. Tambah ke `ROUTES`: `/webhook` dengan method `GET` (verifikasi) dan `POST` (event) — beda dari route lain yang semua `POST`, jadi perlu sedikit refactor dispatch method per route.
2. `GET /webhook?hub.mode=subscribe&hub.verify_token=...&hub.challenge=...`: cocokkan `hub.verify_token` dengan secret Worker baru (`STRAVA_WEBHOOK_VERIFY_TOKEN`), balas `{"hub.challenge": "..."}` bila cocok, 403 bila tidak.
3. `POST /webhook`: baca body JSON event (`object_type`, `aspect_type`, `owner_id`, dst.), **tidak log isi event** (konsisten prinsip "tidak menyimpan/log apa pun"), balas `200 {}` secepatnya (Strava butuh respons < 2 detik, retry bila gagal).
4. Test baru di `worker.test.mjs`: challenge match/mismatch, event POST selalu 200, body besar/invalid tetap ditangani aman (reuse `MAX_BODY_BYTES` pattern).

**T15.2 — Deteksi revoke lebih cepat di app**
1. Tambah use case kecil (atau perluas `GetStravaAccessTokenUseCase`) untuk memvalidasi token saat sesi app dibuka ketika status sudah `Connected` — satu panggilan API murah (mis. `GET /athlete`) lewat `StravaApi` yang sudah ada.
2. Kegagalan 401 → reuse jalur `store.update { it.copy(tokens = null, athleteName = null) }` yang sudah ada di `GetStravaAccessTokenUseCase.refresh()` (jangan duplikasi logic, extract helper bila perlu).
3. Pemicu: sekali per sesi app (bukan tiap buka layar Strava berulang) — perlu flag in-memory sederhana, bukan state DB baru.
4. Tidak menambah panggilan jaringan saat offline (cek `StravaError.OFFLINE` tetap diam, tidak menghapus token saat memang tidak ada internet).

## 5. Dampak pada data/dokumen

- `server/strava-token-server/README.md`: dokumentasikan endpoint webhook baru, cara subscribe manual (R4), dan env var `STRAVA_WEBHOOK_VERIFY_TOKEN` baru.
- `docs/core/11-SECURITY-RULES.md` / `docs/reports/DECISIONS.md`: catat keputusan baru (webhook stateless, kenapa tidak ada mapping device).
- Tidak ada perubahan `docs/core/05-DATA-MODEL.md` (tidak ada field/tabel baru).
- Setelah fase ini selesai & diverifikasi: siapkan draf catatan resubmission ke Strava (poin 1 & 2 di §1) untuk dikirim pemilik.

## 6. Daftar centang Fase 15

- [x] T15.1 Endpoint webhook (`GET` verifikasi + `POST` event) di token server
- [x] T15.2 Deteksi token revoked lebih cepat saat app dibuka

**Penutup fase**
- [x] `server/strava-token-server/README.md` diperbarui
- [x] Subscription webhook dibuat manual oleh pemilik (R4) dan diverifikasi — `id: 396406` (D-154)
- [x] Draf catatan resubmission ke Strava disiapkan — [RESUBMISSION-DRAFT.md](RESUBMISSION-DRAFT.md)
- [x] `docs/MEMORY.md` & `docs/core/06-ROADMAP.md` diperbarui

## 7. Di luar cakupan (ditunda)

- Mapping athlete_id ↔ device / notifikasi push ke HP saat deauth — butuh infra akun & push (FCM), bertentangan dengan prinsip "tanpa login" RideComp; tidak diajukan.
- Penyimpanan event webhook di server mana pun — bertentangan dengan prinsip stateless (D-82).
- Sinkronisasi baca aktivitas dari Strava ke RideComp (app tetap upload-only).
