# Keputusan — Fase 0 — Fondasi

→ [`docs/phase/phase00-foundation/`](../../phase/phase00-foundation/)

Kembali ke indeks: [`../DECISIONS.md`](../DECISIONS.md).

| # | Tanggal | Task | Keputusan | Alternatif | Alasan | Oleh |
|---|---|---|---|---|---|---|
| D-01 | 2026-11-12 | T0.1 | Package/applicationId `com.ridecomp.app`; modul `com.ridecomp.*` | `com.ways.ridecomp` | Sesuai dokumen | Pemilik |
| D-02 | 2026-11-12 | T0.8 | Daftar dependency Fase 0 disetujui (lihat `gradle/libs.versions.toml`) | — | — | Pemilik |
| D-03 | 2026-11-12 | T0.7 | `gradlePluginPortal()` hanya di `pluginManagement`, dibatasi `content{}` ke grup plugin build (RULE-EXCEPTION SUP-01) | Tolak Plugin Portal | Plugin ktlint/Dependency-Check/license-report hanya ada di Portal | Pemilik |
| D-04 | 2026-11-12 | T0.11 | Penjaga arsitektur = pemeriksaan dependensi modul di Gradle (saat konfigurasi) + aturan `ForbiddenImport` detekt per lapisan | Konsist | Tanpa dependency tambahan | Pemilik |
| D-06 | 2026-11-12 | T0.2 | Modul tambahan `:ui-common` untuk design system bersama | Design system di `:app` | `:feature-*` tidak boleh bergantung ke `:app`; ARCH-02 mengizinkan `:ui-common` | (agent) |
| D-07 | 2026-11-12 | T0.7 | Daemon Gradle memakai **JDK 21 LTS** (`gradle/gradle-daemon-jvm.properties`), bukan JDK 25 | detekt 2.0 alpha; hapus detekt | detekt 1.23.8 crash di JDK 25; JDK 21 didukung AGP 9.5 & Kotlin 2.4 dan diunduh otomatis (foojay) | (agent) |
| D-08 | 2026-11-12 | T0.7 | Konfigurasi detekt dipaksa memakai Kotlin compiler 2.0.21 (versi bawaan detekt 1.23.8) | — | detekt berjalan di classpath terpisah; versi Kotlin proyek (2.4.21) tidak kompatibel dengannya | (agent) |
| D-09 | 2026-11-12 | T0.7 | Lint `ObsoleteLintCustomCheck` dinonaktifkan | Biarkan (build gagal) | Lint check bawaan library AndroidX (lifecycle) tidak kompatibel dengan versi lint; lint melewatinya sendiri, ini bukan temuan pada kode kita | (agent) |
| D-10 | 2026-11-12 | T0.7 | Level SDK/JVM (`compileSdk`, `targetSdk`, `minSdk`, `jvmTarget`) disimpan di `libs.versions.toml` dan diterapkan sekali dari root build | Diulang per modul | Permintaan pemilik: tanpa magic number, satu sumber | (agent) |
| D-11 | 2026-11-13 | T0.5 | Setting disimpan di tabel Room `settings` (key-value, sesuai 05-DATA-MODEL), bukan DataStore; DataStore belum dipakai | DataStore Preferences | Setting ikut otomatis dalam snapshot DB untuk backup `.rcbackup` (F-19); satu sumber data | (agent) |
| D-12 | 2026-11-13 | T0.5 | Semua kolom `activities` yang sudah diketahui (sampai Fase 5) dibuat sejak skema v1; `route_id`/`profile_id` tanpa foreign key dulu | Tambah kolom per fase via migrasi | Mengurangi migrasi & risikonya; FK ke tabel yang belum ada tidak mungkin | (agent) |
| D-13 | 2026-11-13 | T0.5 | Kolom `laps.index` diberi nama `lap_index` | `index` (di-quote) | `index` adalah kata kunci SQL | (agent) |
| D-14 | 2026-11-13 | T0.5 | Heap daemon Gradle 4 GB (`gradle.properties`) | 2 GB | D8 kehabisan memori saat dex merge test APK | (agent) |
| D-15 | 2026-11-13 | T0.13 | Backup Android: **cloud backup tidak menyimpan apa pun**; device-to-device transfer menyalin DB & file. Android 8–11: tidak ada backup | Izinkan cloud backup data ride | Data lokasi rumah & HR; PRD "data hanya di perangkat"; RideComp punya backup sendiri (F-19) yang bisa dienkripsi | (agent) |
| D-16 | 2026-11-13 | T0.13 | Scan CVE: OWASP Dependency-Check terpasang tetapi **butuh NVD API key** (v13 mewajibkan); sementara dipakai `scripts/osv-scan.ps1` (OSV.dev, tanpa key, hanya mengirim koordinat library publik) | Tunggu key; OSV-Scanner CLI | Scan tetap berjalan tanpa menunggu pemilik mendaftar NVD key | (agent) |
| D-17 | 2026-11-13 | T0.13 | Temuan CVE dibedakan **SHIPPED** (masuk APK = blocker) vs **TOOLING** (plugin build: lint/detekt/dependency-check; diperbarui di Phase Gate) | Semua temuan = blocker | Tool build tidak ikut ke APK; 14 temuan High/Critical semuanya di tooling (lihat `security/phase0-osv-scan.txt`) | (agent) |
| D-18 | 2026-11-13 | T0.13 | `gradle-wrapper.jar` bawaan template diganti dengan jar resmi Gradle 9.6.0 | Biarkan | Checksum jar template tidak cocok dengan checksum resmi (SUP-05) | (agent) |
| D-19 | 2026-11-13 | T0.13 | Hook `scripts/git-hooks/pre-commit`: gitleaks bila terpasang, selain itu pola dasar; gitleaks **belum terpasang** di mesin ini | Unduh binary gitleaks otomatis | Tidak menjalankan binary unduhan tanpa pemilik; pemilik disarankan memasang gitleaks | (agent) |
