# N2 IOT Android — Source APK

Aplikasi Android N2 IOT versi 2.3.0 untuk mengontrol ESP32 empat relay ACTIVE LOW melalui dua jalur:

1. **HTTP lokal langsung** ke ESP32 saat HP berada di jaringan yang sama.
2. **Cloudflare Worker + D1** saat kontrol dilakukan dari luar rumah. Worker mengantrekan perintah sampai ESP32 mengambilnya (polling 2 detik).

Aplikasi tidak lagi menggunakan Blynk atau MQTT. Fitur dashboard, monitoring, event, pengaturan perangkat, timer, dan jadwal harian dipertahankan.

## Konfigurasi perangkat di APK

- Device ID: harus sama persis dengan ID yang dibuat saat provisioning Worker.
- Alamat lokal ESP32: `http://192.168.4.1` saat tersambung langsung ke AP ESP32, atau IP ESP32 pada router rumah.
- Worker URL: URL HTTPS Cloudflare Worker.
- App Token: token aplikasi dari provisioning Worker. Jangan gunakan Device Token di kolom ini.
- App Token disimpan terenkripsi AES-256-GCM menggunakan Android Keystore.

Jika alamat lokal tidak dapat dijangkau, adapter mencoba Cloudflare sebagai fallback. Jika hanya ingin kontrol lokal, Worker URL dan App Token boleh dikosongkan.

## Build

Buka folder yang berisi `settings.gradle.kts` dan folder `app/` di Android Studio dengan JDK 17. Untuk GitHub Actions, letakkan `.github/workflows/android.yml` di root repository; workflow mendeteksi project di root atau di folder `android-source/`, lalu menjalankan `gradle -p <folder-project> :app:assembleDebug`. Workflow also verifies the project list and module tasks before building. It deliberately does not call root-level `clean`, because this root project does not apply the Gradle Base plugin and therefore may not expose a root `clean` task.. `versionCode=16`, `versionName=2.3.0`.

## Catatan kompatibilitas

Room database dinaikkan ke versi 4 dengan migrasi dari versi 1–3. Record perangkat lama dipertahankan dan protokol lama ditandai ulang menjadi N2 HTTP; alamat lokal dan token Cloudflare harus diisi ulang karena kredensial Blynk lama tidak dapat dipakai pada sistem baru.

## Catatan keamanan

- Cloudflare API memakai HTTPS dan Bearer App Token.
- Kontrol lokal memakai HTTP tanpa autentikasi pada dashboard ESP32. Gunakan hanya pada jaringan tepercaya.
- Firmware memverifikasi sertifikat TLS Cloudflare menggunakan built-in root CA bundle; gunakan ESP32 Arduino core 3.3.10 atau lebih baru.
