# Pakly

Aplikasi Android untuk mengganti application ID pada APK tunggal, menandatangani ulang, menyimpan, dan membuka pemasang Android. Pemrosesan dilakukan pada perangkat dan aplikasi tidak meminta izin internet.

## Cara pakai

1. Pilih **Aplikasi terpasang** dan cari nama aplikasi, atau pilih **File APK** melalui pemilih berkas Android.
2. Isi package baru, contohnya `id.nama.aplikasi`.
3. Tekan **Buat APK** dan tunggu setiap tahap selesai. Setelah hasil siap, tekan **Simpan** dan/atau **Instal**. Android meminta izin pemasangan dari aplikasi ini saat pertama kali diperlukan.
4. Buka **Riwayat** untuk melihat hingga 50 catatan build berhasil, termasuk package, waktu, dan ukuran. Riwayat tersimpan lokal dan dapat dihapus; riwayat tidak menyimpan file APK. Pastikan hasil disimpan sebelum cache dibersihkan atau sumber lain dipilih.

Daftar aplikasi memerlukan izin untuk melihat daftar aplikasi terpasang. Data daftar dipakai di perangkat, tanpa izin internet. Aplikasi split ditandai dan tidak dapat dipilih untuk diproses.

## Batasan

- Versi ini mendukung APK tunggal, bukan APKM, XAPK, APKS, atau aplikasi yang membutuhkan split APK. APK dengan sharedUserId juga ditolak.
- Aplikasi hanya mengubah atribut tertentu di manifest. Kode DEX, resource, URL, konfigurasi server, dan pemeriksaan identitas aplikasi tidak ditulis ulang. Beberapa APK akan gagal dibangun, dipasang, atau berjalan; login, penyedia konten, notifikasi, dan integrasi lain juga dapat gagal.
- Hasil ditandatangani oleh Pakly dan dianggap aplikasi baru. Data asli tidak otomatis berpindah. Hasil tidak bisa memperbarui aplikasi asli yang ditandatangani dengan kunci lain.
- Kunci tanda tangan hasil dibuat dan disimpan dalam Android Keystore. Menghapus Pakly atau mereset perangkat dapat menghapus kunci tersebut, sehingga APK hasil berikutnya tidak bisa memperbarui hasil lama. Simpan file APK hasil di lokasi pilihan sebelum cache dibersihkan atau sumber lain dipilih.
- Jangan menghapus aplikasi asli atau datanya sebelum hasil diuji. Gunakan hanya pada aplikasi yang boleh dimodifikasi.

Mulai versi 2.0.0, package Pakly adalah `app.pakly.android`. Android memasangnya sebagai aplikasi terpisah dari versi lama (`id.lia.packageganti`): riwayat dan kunci penandatangan APK hasil tidak berpindah otomatis. Simpan versi lama dan kuncinya jika masih perlu memperbarui APK yang dibuat oleh versi lama.

## Build lokal

Di komputer ini jalankan `build.ps1`; skrip menggunakan Android SDK di `C:\AndroidSDK` dan JDK di `C:\Java\jdk-21.0.10`. Output: `Pakly.apk`. Keystore build lokal dibuat di folder proyek dan digunakan agar pembaruan aplikasi ini memiliki tanda tangan yang sama. Jangan bagikan berkas keystore tersebut.

## Ketergantungan

Memakai library `apksig` dari Android SDK Build Tools. AOSP apksig tersedia sebagai proyek open source di https://android.googlesource.com/platform/tools/apksig/ dan dilisensikan Apache License 2.0.
