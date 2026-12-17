# NotifVault

**Brankas arsip notifikasi Android, pemulih pesan terhapus, dan Smart Shield anti-spam promo — 100% offline, open-source, tanpa iklan, dan tanpa izin internet.**

[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026–35)-F05A28?style=flat-square&logo=android&logoColor=white)](https://github.com/setbud/NotifVault/releases)
[![APK Size](https://img.shields.io/badge/Release%20APK-1.75%20MB-111827?style=flat-square)](https://github.com/setbud/NotifVault/releases)
[![Network](https://img.shields.io/badge/INTERNET%20Permission-None%20(100%25%20Offline)-1EA856?style=flat-square)](#keamanan--privasi)
[![License](https://img.shields.io/badge/License-MIT-3B82F6?style=flat-square)](LICENSE)

<p align="center">
  <img src="docs/banner.png" width="100%" alt="NotifVault — Pulihkan chat terhapus. Bungkam spam promo." />
</p>

<p align="center">
  <img src="docs/screenshots/showcase.jpg" width="100%" alt="NotifVault 4 Screens: Arsip, Terhapus, Filter Smart Shield, dan Brankas 100% Offline" />
</p>

---

## Kenapa NotifVault?

Sebagian besar aplikasi pemulih chat terhapus di Android justru dipenuhi iklan pop-up, meminta izin `INTERNET` untuk pelacak analitik, berat di baterai, dan tidak memfilter banjir notifikasi promo e-commerce setiap hari.

**NotifVault** dibangun sebagai utilitas native Android (Kotlin + Jetpack Compose + Material 3) yang ringan (**1,75 MB**), menyimpan seluruh riwayat notifikasi secara lokal di SQLite perangkat Anda, dan **secara arsitektur tidak memiliki izin `android.permission.INTERNET`** sehingga data chat & kode OTP mustahil bocor ke server mana pun.

---

## Fitur Utama

- **Arsip Notifikasi Lokal & Pencarian Instan (`Arsip`):** Mencatat seluruh notifikasi masuk lengkap dengan ikon asli aplikasi sistem (`AppIconLoader`), pengirim, waktu, serta chip filter cepat (*Semua*, *Chat*, *Kurir & OTP*, *Lainnya*) dan pencarian kata kunci instan.
- **Anti-Hapus Otomatis (`Terhapus`):** Menyimpan teks asli notifikasi WhatsApp, Telegram, dan aplikasi chat lainnya di SQLite lokal sebelum sempat ditarik pengirim (*"Pesan ini telah dihapus"* / *"This message was deleted"*), lengkap dengan cap waktu asli dan tombol salin/pulihkan.
- **Smart Shield + Whitelist Prioritas (`Filter`):** Membungkam otomatis notifikasi promo *Flash Sale*, voucher, cashback, dan diskon e-commerce menggunakan `SpamClassifier` berbasis aturan lokal (plus kata kunci kustom Anda sendiri), sementara **Whitelist Prioritas** memastikan notifikasi krusial tetap lolos:
  - **Kurir & Paket** (JNE, J&T, SiCepat, Anteraja, SPX, kurir tiba di lokasi)
  - **OTP & Keamanan** (kode OTP, verifikasi login, 2FA)
  - **Bank & Finansial** (mutasi rekening, QRIS, transfer & konfirmasi bayar)
  - **Driver & Ojek** (pengemudi menuju lokasi, penjemputan & pengantaran)
- **Brankas Privasi 100% Offline (`Brankas`):**
  - Verifikasi status privasi langsung dari manifest sistem (`PrivacyAuditHelper`)
  - **Auto-Retensi Data** (7 / 14 / 30 / 90 hari) untuk pembersihan otomatis arsip lama
  - **Ekspor Arsip JSON** lokal melalui Android Storage Access Framework
  - **Tema** (*Sistem*, *Terang*, *Gelap*) & **Bahasa** (*Indonesia* / *English*)

---

## Cara Kerja (Arsitektur Teknis)

NotifVault bekerja 100% di sisi perangkat tanpa layanan backend apa pun:

1. **`NotifVaultListenerService` (`NotificationListenerService`):** Menerima event `onNotificationPosted()` secara real-time saat notifikasi masuk, mengekstrak judul, isi teks, nama paket, dan stempel waktu, lalu menulisnya secara lokal ke SQLite (`NotifVaultDatabaseHelper`).
2. **Deteksi Pesan Terhapus:** Ketika aplikasi chat memperbarui notifikasi dengan placeholder penghapusan (*"Pesan ini telah dihapus"*, *"This message was deleted"*, dll.), layanan menandai entri arsip asli sebelumnya sebagai terhapus sehingga teks aslinya tetap utuh di tab **Terhapus**.
3. **Klasifikasi & Pembungkaman Cerdas (`SpamClassifier`):** Setiap notifikasi baru dievaluasi terlebih dahulu terhadap aturan **Whitelist Prioritas** (Kurir, OTP, Bank, Driver). Jika tidak masuk whitelist dan cocok dengan pola spam promo (atau kata kunci kustom), notifikasi langsung dicatat sebagai dibungkam dan dibersihkan dari panel notifikasi sistem (`cancelNotification`).
4. **Tanpa Cloud Backup:** `AndroidManifest.xml` menetapkan `android:allowBackup="false"` dan meniadakan izin jaringan sepenuhnya.

---

## Cara Install & Menggunakan

### Instalasi
1. Buka halaman [**Releases**](https://github.com/setbud/NotifVault/releases) dan unduh file terbaru `NotifVault-v1.0.0-release.apk` (**1,75 MB**).
2. Buka file APK di perangkat Android Anda (**Android 8.0+ / API 26–35**) dan izinkan *Install unknown apps* jika diminta.

### Pengaturan Awal (1 Langkah)
1. Buka **NotifVault**, lalu ketuk banner pengaktifan **Akses Notifikasi**.
2. Aktifkan izin **NotifVault** pada halaman *Notification Access* sistem Android.
3. Kembali ke aplikasi — **Arsip**, **Terhapus**, dan **Smart Shield** langsung aktif berjalan secara lokal.

---

## Keamanan & Privasi

Seluruh klaim privasi NotifVault dapat diaudit langsung dari kode sumber maupun file APK release-nya:

| Jaminan | Cara Penegakan Teknis |
| :--- | :--- |
| **0 Izin Internet (100% Offline)** | `AndroidManifest.xml` **tidak mendeklarasikan** `android.permission.INTERNET` maupun `ACCESS_NETWORK_STATE`. Sistem operasi Android sendiri memblokir segala akses jaringan di tingkat kernel. |
| **Tanpa Cloud Backup** | `android:allowBackup="false"` mencegah data notifikasi ikut tersinkronisasi otomatis ke Google Drive backup. |
| **Penyimpanan SQLite Privat** | Seluruh data tersimpan di direktori privat aplikasi (`/data/data/com.notifvault.app/databases/`) dan dapat dihapus permanen kapan saja dari tab **Brankas**. |
| **Open-Source & Dapat Diaudit** | Zero ad SDK, zero analytics, zero tracker. Seluruh source code Kotlin tersedia transparan di repositori ini. |

### Verifikasi Mandiri Izin APK
Anda dapat memverifikasi sendiri daftar izin APK release menggunakan `aapt2`:
```bash
aapt2 dump permissions NotifVault-v1.0.0-release.apk
```
Output hanya berisi:
- `android.permission.QUERY_ALL_PACKAGES` — digunakan murni secara lokal oleh `AppIconLoader` untuk menampilkan ikon & nama asli aplikasi di daftar arsip.
- Layanan `NotifVaultListenerService` dilindungi `android.permission.BIND_NOTIFICATION_LISTENER_SERVICE` (hanya bisa diaktifkan secara eksplisit oleh pengguna di Pengaturan Android).
- **Tidak ada `INTERNET`, tidak ada `READ_CONTACTS`, tidak ada `LOCATION`, tidak ada `CAMERA`, tidak ada `MICROPHONE`.**

---

## Build dari Source Code

### Prasyarat
- **JDK 21**
- **Android SDK** (`compileSdk 35` / Android 15)

### Perintah Build
```bash
git clone https://github.com/setbud/NotifVault.git
cd NotifVault

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (opsional: siapkan keystore.properties untuk release signing)
./gradlew assembleRelease
```

Untuk menandatangani release build dengan keystore Anda sendiri, buat file `keystore.properties` di root proyek (file ini otomatis diabaikan oleh `.gitignore`):
```properties
storeFile=../keystore/your-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=your-alias
keyPassword=YOUR_KEY_PASSWORD
```

---

## Lisensi

Dirilis di bawah [MIT License](LICENSE).
