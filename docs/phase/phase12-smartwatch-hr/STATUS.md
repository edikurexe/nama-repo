# Status Fase 12 — Detak jantung dari smartwatch

Rencana: [PHASE-PLAN.md](PHASE-PLAN.md) · Indeks: [../../MEMORY.md](../../MEMORY.md) · Aturan: [../../core/](../../core)

Format: `- [x]` done · `- [ ]` pending · `- [⏸]` blocked/ditunda. "done (no report)" = tidak ada Feature Report sendiri.


**12A — Jam tangan dengan broadcast HR standar**
- [x] T12.1 Uji kompatibilitas jam tangan sungguhan & tabel kompatibilitas. (D-123) · Status: done · [Report](T12.1-smartwatch-compat/REPORT.md) · [Test](T12.1-smartwatch-compat/TEST.md)
- [x] T12.2 Pemindaian luas "Tampilkan semua perangkat Bluetooth" (untuk jam tangan yang tidak mengiklankan layanan HR). (D-134) · Status: done · [Report](T12.2-wide-scan/REPORT.md)
- [x] T12.3 UX jam tangan: label/ikon & panduan menyalakan broadcast HR per merek. · Status: done · [Report](T12.3-watch-guide/REPORT.md)

**12B — Wear OS (opsional)**
- [⏸] T12.4 Aplikasi pendamping Wear OS (butuh persetujuan dependency). Ditunda (D-139) · Status: blocked

**12C — Jam tangan tanpa broadcast (eksperimental, Aolon milik pemilik)**
- [x] T12.5a Identifikasi protokol Aolon (go/no-go: HR real-time ≥ 1 nilai per 1–2 dtk). Lolos bersyarat (D-135) · Status: done · [Report](T12.5a-aolon-protocol/REPORT.md)
- [x] T12.5b Implementasi sensor "Jam tangan (eksperimental)" (hanya bila T12.5a lolos). (D-136) · Status: done · [Report](T12.5b-gloryfit-watch/REPORT.md)
- [⏸] T12.5c Uji ride sungguhan ±30 menit. Ditunda sampai pemilik sehat (D-139) · Status: blocked
