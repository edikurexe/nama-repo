---
Phase: phase15-strava-webhook
Status: done
Depends on: -
Related: -
---

# Feature Report — T15.1: Endpoint webhook Strava di token server

**Tanggal:** 2026-12-09
**Branch:** `feature/T15.1-webhook-endpoint`
**Status:** Menunggu review pemilik

## 1. Ringkasan
Menambah `GET/POST /webhook` di `server/strava-token-server/worker.js` agar Strava bisa membuat dan memverifikasi push subscription (syarat kenaikan kapasitas atlet). `GET` membalas `hub.challenge` bila `hub.verify_token` cocok dengan secret Worker baru `STRAVA_WEBHOOK_VERIFY_TOKEN`, selain itu 403. `POST` selalu membalas `200 {}` secepatnya tanpa menyimpan atau mencatat isi event apa pun, konsisten dengan prinsip stateless Worker (D-82). Tidak ada perubahan ke `/token`, `/refresh`, `/revoke`.

## 2. Perubahan per lapisan
| Lapisan | File/kelas | Keterangan |
|---|---|---|
| Server (Cloudflare Worker, di luar modul Android) | `server/strava-token-server/worker.js` | Dispatch `/webhook` dipisah dari `ROUTES` (yang semua `POST`); tambah `webhook()`, `webhookChallenge()`, `webhookEvent()` |
| Test | `server/strava-token-server/worker.test.mjs` | 3 test baru: challenge match/mismatch/secret belum diset, POST selalu 200 (termasuk body oversized), method selain GET/POST ditolak 405 |
| Dokumen | `server/strava-token-server/README.md` | Bagian baru "Webhook (`/webhook`)": kontrak endpoint, cara subscribe manual (curl) |

Tidak menyentuh `:core`/`:data`/`:platform`/`:feature-*` — token server bukan bagian app Android.

## 3. Dependency baru
Tidak ada.

## 4. Resource & siklus hidup
Tidak relevan (Worker stateless, tidak ada resource Android/perangkat yang diakuisisi).

## 5. Checklist kode
- Tidak ada magic number/string baru selain yang sudah ada (`MAX_BODY_BYTES`, pola yang sudah dipakai `/token` dkk, reused).
- Tidak ada `!!`/`GlobalScope`/dsb — ini JavaScript (Workers), bukan Kotlin; aturan 08-CODING-RULES.md berlaku untuk kode Kotlin app, N/A di sini.
- Fungsi baru kecil, satu tanggung jawab per fungsi (`webhook` dispatch, `webhookChallenge` verifikasi, `webhookEvent` balas event).
- Tidak ada error ditelan diam-diam yang berdampak: `try { await request.text() } catch {}` sengaja — Strava tetap harus dapat 200 walau body gagal dibaca, komentar menjelaskan alasan.

## 6. Hasil testing
- Unit test baru: 3 (`webhook GET verifies the subscription challenge`, `webhook POST always replies 200 and never calls Strava`, `webhook rejects other methods`)
- Test lain: tidak ada (bukan kode Android, tidak ada instrumented/migrasi test)
- `node --test server/strava-token-server/`: ✅ — 7/7 test lulus (3 lama + 3 baru + 1 revisi dispatch), 0 gagal
- Coverage `:core`: N/A (bukan modul Kotlin)
- LeakCanary/StrictMode/dumpsys/uji perangkat: N/A (server-side, tidak jalan di Android)

## 7. Keamanan
- Checklist review manual (§D, ringkas): endpoint baru tidak menerima/menyimpan data pengguna; `hub.verify_token` dicocokkan ke secret Worker (bukan hardcode); body event tidak pernah di-log atau disimpan; tidak ada secret baru di kode (nilai `STRAVA_WEBHOOK_VERIFY_TOKEN` diisi sebagai Worker Secret saat deploy, sama seperti client id/secret); endpoint tidak menambah permukaan serangan ke app Android (app tidak memanggil `/webhook` sama sekali).
- Android Lint Security: N/A (bukan modul Android).
- Secret scan (gitleaks): belum dijalankan manual di sesi ini — tidak ada secret baru di source, hanya nama env var; pre-commit hook (`scripts/git-hooks`) akan jalan otomatis saat commit.
- Dependency baru: tidak ada.
- Komponen ter-export / izin baru: tidak ada (tidak relevan untuk Worker).
- Risiko keamanan sisa: bila `STRAVA_WEBHOOK_VERIFY_TOKEN` belum diset di Worker (mis. lupa saat deploy), `GET /webhook` selalu membalas 403 — subscription gagal dibuat, tidak membuka celah data (fail-closed, sudah diuji di test "no secret configured").

## 8. Penyimpangan dari spesifikasi / RULE-EXCEPTION
Tidak ada — sesuai §4 T15.1 di `PHASE-PLAN.md`.

## 9. Risiko & bug yang diketahui
- Event `deauthorization` dari webhook ini tidak memicu aksi apa pun ke HP (sudah dijelaskan di PHASE-PLAN R2/§7, bukan bug — keputusan sadar karena tidak ada mapping athlete↔device).
- Subscription ke Strava (R4) belum dibuat — langkah manual oleh pemilik, menunggu deploy Worker dengan kode ini + secret baru.

## 10. Cara menguji (untuk pemilik proyek)
1. `node --test server/strava-token-server/` → semua test harus hijau.
2. Deploy Worker (replace `worker.js`), tambah Secret `STRAVA_WEBHOOK_VERIFY_TOKEN` (string acak pilihan sendiri).
3. Jalankan `curl` subscribe sesuai README bagian "Webhook" — Strava akan memanggil balik `GET https://.../webhook?hub.challenge=...`; subscription berhasil bila `curl` menerima `{"id": ...}` dari Strava (bukan error).
4. (Opsional) verifikasi manual: `curl "https://<worker-url>/webhook?hub.mode=subscribe&hub.verify_token=<token>&hub.challenge=test123"` harus membalas `{"hub.challenge":"test123"}`.
