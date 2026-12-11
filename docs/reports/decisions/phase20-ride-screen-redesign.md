# Keputusan — Fase 20 — Redesign layar ride & ikon tab Ride

→ [`docs/phase/phase20-ride-screen-redesign/`](../../phase/phase20-ride-screen-redesign/)

Kembali ke indeks: [`../DECISIONS.md`](../DECISIONS.md).

| # | Tanggal | Task | Keputusan | Alternatif | Alasan | Oleh |
|---|---|---|---|---|---|---|
| D-180 | 2026-12-11 | Fase: phase20-ride-screen-redesign, Task: T20.1, T20.2 | Permintaan redesign layar ride + ikon Play di tab Ride dibuat sebagai **Fase 20 baru** (T20.1 redesign, T20.2 ikon), bukan membuka kembali Fase 18. Layar ride tetap tunduk 02-DESIGN §1: kartu datar `surface` dengan sudut membulat dan jarak, pil REC/JEDA solid, tombol LAP tonal; tanpa bayangan, blur, gradien, animasi; tanpa perubahan logika. Ikon tab tengah = `ic_play`; `ic_nav_ride` tetap sebagai ilustrasi di onboarding/panduan/kartu share. | Membuka kembali Fase 18 (ditutup total, dan PHASE-PLAN-nya secara eksplisit mengecualikan layar ride); mengubah semua pemakaian `ic_nav_ride` | Fase 18 sudah ditutup dan sengaja mengecualikan layar ride, jadi cakupan dan batasan performa berbeda; fase kecil terpisah paling konsisten dengan histori (Fase 17/19 juga fase kecil per tema). Nomor 20 karena 19 sudah dipakai (peta detail). | agent (didelegasikan pemilik) |
