# BUGS — T18.2 (Fase 18, bagian kartu peta Rute/Riwayat, D-175)

## BUG-snapshotter-incorrect-context — StrictMode `IncorrectContextUse` dari `MapSnapshotter`
Status: fixed (2026-12-11, D-181)
Ditemukan di: T18.2 lanjutan (kartu peta snapshot, D-175); terlihat di logcat saat uji T19 (RMX3830, debug, 2026-12-11)
Tidak diperbaiki di Fase 19 (bukan lingkup).

### Gejala
Setiap snapshot kartu Riwayat/Rute selesai, StrictMode (debug) melaporkan
`IncorrectContextUseViolation: Tried to access the API:ViewConfiguration ... from a non-UI Context: RideCompApplication`.
Stack: `MapSnapshotter.createTextView` ← `getAttributionMeasure` ← `drawOverlay` ← `addOverlay` ← `onSnapshotReady`.

### Penyebab
`rememberRouteSnapshot` membuat `MapSnapshotter(context, ...)` dengan `context` dari `LocalContext`, tetapi MapLibre
menggambar overlay atribusi dengan `TextView` dari konteks aplikasi. `withAttribution(false)` dan `withLogo(false)`
sudah diset, namun jalur `addOverlay` tetap dipanggil di versi 13.7.1. Tidak crash, hanya temuan StrictMode debug.

### Perbaikan
Konteks yang kita kirim ke `MapSnapshotter(context, options)` di `RouteSnapshot.kt` sudah benar (Activity context dari
`LocalContext.current`, dengan `onDispose { snapshotter.cancel() }`) — bukan salah pakai context di kode kita. Akarnya
di internal MapLibre 13.7.1: `addOverlay()` tetap jalan dan membuat `TextView` atribusi dari application context,
walau `withAttribution(false)`/`withLogo(false)` sudah diset. Dicek changelog rilis setelah 13.7.1 (termasuk 13.8.0):
tidak ada fix terkait disebut. Pemilik pilih opsi: filter log di `DevTools.report()` (`app/src/debug/.../DevTools.kt`,
D-181, RULE-EXCEPTION) — pola yang sama dipakai untuk pelanggaran system-service (D-132) dan OEM leak (D-87): temuan
dari stack `org.maplibre.android.snapshotter.*` dicatat `logger.debug` bukan `logger.warn`, supaya temuan StrictMode
aplikasi lain tetap kelihatan. `VmPolicy` tetap `detectAll()`, tidak ada detector yang dimatikan.
`ktlintCheck detekt lint test koverVerify` lulus semua.
