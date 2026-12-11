# Status Fase 14 — Akurasi perhitungan fisik

Rencana: [PHASE-PLAN.md](PHASE-PLAN.md) · Implementasi: [PLAN.md](PLAN.md) · Indeks: [../../MEMORY.md](../../MEMORY.md) · Aturan: [../../core/](../../core)

Format: `- [x]` done · `- [ ]` pending · `- [⏸]` blocked/ditunda.

- [x] T14.1 ρ udara dinamis dari barometer untuk estimated power · Status: done · [Report](T14.1-air-density/REPORT.md)
- [x] T14.2 Smoothing kecepatan GPS adaptif berbasis akurasi fix · Status: done · [Report](T14.2-gps-speed-alpha/REPORT.md)

**Penutup fase**
- [x] `docs/core/05-DATA-MODEL.md` diperbarui (§3.2, §3.7)
- [⏸] Verifikasi device dengan ride nyata (bandingkan power/speed sebelum-sesudah) — **dilewati atas permintaan pemilik** (D-153, RULE-EXCEPTION). Sudah ada: unit test TDD lengkap + simulasi di realme RMX3830 (Simulated GPS), tapi tanpa barometer & swing altitude kecil sehingga efek R1/R2 belum terlihat jelas di device. Risiko sisa dicatat di D-153.
- [x] `docs/MEMORY.md` & `docs/core/06-ROADMAP.md` diperbarui

**Fase ditutup:** 2026-12-09 (2/2 task, device verification dilewati — D-153).
