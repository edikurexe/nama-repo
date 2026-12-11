# Rencana Fase 5 — Strava API (opsional)

Status & checklist: [STATUS.md](STATUS.md) · Indeks: [../../MEMORY.md](../../MEMORY.md)

**Judul di roadmap:** Fase 5 — Strava API (opsional; hanya bila disetujui)

**Hasil/tujuan:** Upload otomatis bila pengguna berlangganan Strava
**Status saat dokumen ini dibuat:** ✅ Selesai (5/5)

## Daftar task (disalin dari roadmap)
- [x] T5.0 Baca dokumentasi & changelog Strava terbaru; laporkan perbedaan dengan `04-INTEGRATIONS.md` §E.2.
- [x] T5.1 Layar setup: input Client ID/Secret + panduan membuat app API.
- [x] T5.2 OAuth via Custom Tabs (scope `activity:write`, `state` acak, PKCE bila didukung, redirect dicocokkan persis), token di Keystore & dikecualikan dari backup, refresh token (SEC-AUTH-*).
- [x] T5.3 Upload FIT + polling status + antrian retry + penanganan duplikat.
- [x] T5.4 Disconnect (`/oauth/revoke`), base URL dapat dikonfigurasi (migrasi `api-v3` 2027).

## DoD
**DoD:** ride tersimpan otomatis ter-upload ke Strava; mode offline mengantrikan upload.
