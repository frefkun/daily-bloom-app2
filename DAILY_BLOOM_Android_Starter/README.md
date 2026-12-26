# DAILY BLOOM Android

Fondasi awal proyek Android native DAILY BLOOM.

## Build APK
GitHub Actions workflow `.github/workflows/build-apk.yml` akan membangun APK debug saat ada push ke branch `main`, atau dapat dijalankan manual melalui tab Actions.

APK hasil build tersedia sebagai artifact `daily-bloom-debug-apk`.

## Status
Versi 0.1.0 ini hanya fondasi tampilan enam menu. Belum ada database transaksi, login Owner/Karyawan, kalkulasi HPP, sinkronisasi, atau backup. Fitur-fitur tersebut harus dibangun dan diuji sebelum dipakai untuk operasional toko.

## Target
- Android 8.0 (API 26) atau lebih baru
- Aplikasi offline-first
- Warna: Navy #0A1F58, Fresh Blue #6F96D1, Warm Ivory #F7F2EC
