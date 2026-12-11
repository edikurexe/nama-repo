# Draf catatan resubmission kapasitas atlet (Strava)

Dikirim oleh pemilik lewat developers.strava.com → app RideComp → formulir kenaikan kapasitas atlet
(athlete count upgrade request), setelah kuota 10 penuh. Isi/edit seperlunya sebelum dikirim.

**Status: terkirim 2026-12-09** via https://share.hsforms.com/1VXSwPUYqSH6IxK0y51FjHwcnkd8 (dibantu agent,
field diisi otomatis kecuali 3 checkbox compliance yang dicentang pemilik sendiri setelah membaca
API Agreement/API Policy/Brand Guidelines). App Images: 3 screenshot dari realme RMX3830 (Setelan→Strava,
Detail Ride→Ekspor & Strava, Riwayat). Menunggu balasan email dari developers@strava.com.

---

Thank you for the earlier feedback. We've addressed both points raised:

**1. Webhook events, not polling.**
RideComp never polled the Activities API — the app is upload-only (it sends completed rides to Strava via
`POST /uploads`; it never reads activities back). We've now also implemented Strava's webhook push
subscription so the app complies with the webhook requirement even though it has no activity-read flow to
replace: `GET /webhook` answers the subscription challenge, `POST /webhook` acknowledges every event with a
fast `200`. The subscription is live (id `396406`, callback `https://ridecomp-strava.wahyuramadhon32.workers.dev/webhook`).

**2. Deauthorization handling.**
RideComp has no backend account system — the Strava connection is local to each rider's phone, with no
server-side mapping between `athlete_id` and device, so a `deauthorization` webhook event cannot be routed
to a specific phone. Instead, revokes are detected client-side and promptly: each app session, if Strava
shows as connected, the app forces one token refresh; a refusal (401) immediately clears the stored grant
and the rider's app shows "Not Connected" right away, rather than waiting for the token's normal ~6-hour
expiry. This keeps the number of connected-but-actually-revoked athletes low without requiring any
additional infrastructure (no FCM/push, no login system).

We believe this satisfies the intent of both requirements for an app of this design (single-device, no
backend accounts), and would appreciate reconsideration of the athlete capacity increase.

---

## Catatan internal (tidak dikirim)
- Referensi teknis: `docs/phase/phase15-strava-webhook/PHASE-PLAN.md`, Feature Report T15.1 & T15.2, D-154.
- Isi `<subdomain>`/`id` subscription di atas sudah sesuai hasil verifikasi nyata (2026-12-09); perbarui bila
  Worker pernah dipindah/redeploy ke subdomain lain.
- Sebelum kirim: baca ulang nada tulisan, sesuaikan kalau ada perubahan kebijakan Strava sejak draf ini dibuat.
