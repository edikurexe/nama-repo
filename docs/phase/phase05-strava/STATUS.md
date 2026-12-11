# Status Fase 5 — Strava API (opsional)

Rencana: [PHASE-PLAN.md](PHASE-PLAN.md) · Indeks: [../../MEMORY.md](../../MEMORY.md) · Aturan: [../../core/](../../core)

Format: `- [x]` done · `- [ ]` pending · `- [⏸]` blocked/ditunda. "done (no report)" = tidak ada Feature Report sendiri.

- [x] T5.0 Baca dokumentasi & changelog Strava terbaru; laporkan perbedaan dengan `04-INTEGRATIONS.md` §E.2. · Status: done · [Report](T5.0-T5.4-strava/REPORT.md)
- [x] T5.1 Layar setup: input Client ID/Secret + panduan membuat app API. · Status: done · [Report](T5.0-T5.4-strava/REPORT.md)
- [x] T5.2 OAuth via Custom Tabs (scope `activity:write`, `state` acak, PKCE bila didukung, redirect dicocokkan persis), token di Keystore & dikecualikan dari backup, refresh token (SEC-AUTH-*). · Status: done · [Report](T5.0-T5.4-strava/REPORT.md)
- [x] T5.3 Upload FIT + polling status + antrian retry + penanganan duplikat. · Status: done · [Report](T5.0-T5.4-strava/REPORT.md)
- [x] T5.4 Disconnect (`/oauth/revoke`), base URL dapat dikonfigurasi (migrasi `api-v3` 2027). · Status: done · [Report](T5.0-T5.4-strava/REPORT.md)

**Laporan keamanan/pengukuran**
- [phase5-osv-scan.txt](../../reports/security/phase5-osv-scan.txt)
