# Panduan AI untuk ACube

Dokumen ini menjadi arahan kerja untuk AI atau kontributor berikutnya. Baca sebelum mengubah kode.

## Konteks proyek

- ACube adalah aplikasi Android Kotlin dengan UI Jetpack Compose.
- Data algoritma disimpan offline dalam `app/src/main/assets/algorithms_2x2.json` dan `algorithms_3x3.json`, lalu dibaca melalui repository.
- Room dipakai untuk data pengguna seperti progres dan riwayat; jangan pindahkan katalog algoritma ke database atau layanan online tanpa kebutuhan dan persetujuan yang jelas.
- Mesin kubus dan parser notasi berada di `app/src/main/java/com/example/engine/`.
- Layar, komponen Compose, dan tes berada di `app/src/main/java/com/example/ui/` dan `app/src/test/`.
- `applicationId` debug saat ini adalah `com.aistudio.rubikmaster.kzqvn`.

## Cara bekerja

1. Periksa instruksi repo, file yang terkait, dan `git status` sebelum mengedit. Worktree bisa berisi perubahan pengguna atau pekerjaan sebelumnya.
2. Buat perubahan sekecil mungkin yang menyelesaikan kebutuhan. Jangan mereset, menghapus, atau menimpa perubahan yang tidak dibuat untuk tugas ini.
3. Pertahankan arsitektur, pola, penamaan, bahasa, dan gaya kode yang sudah dipakai. Hindari abstraksi atau dependensi baru jika tidak dibutuhkan.
4. Untuk permintaan implementasi, selesaikan perubahan, jalankan tes/build yang relevan, dan laporkan hasil nyata. Jangan mengklaim tes, build, atau instalasi berhasil sebelum memverifikasinya.
5. Untuk perubahan UI, periksa tampilan pada ukuran layar HP dan pertahankan alur yang ada. Jangan melakukan redesign luas tanpa diminta.
6. Untuk data algoritma, gunakan sumber cubing yang dapat diperiksa dan catat URL sumber di katalog bila sesuai. Jangan menyebut kurikulum atau metode sebagai standar resmi WCA.
7. Jelaskan dalam bahasa Indonesia secara ringkas apa yang berubah, hasil validasi, dan hal yang belum dapat diverifikasi.

## Arahan UI/UX

- Utamakan penggunaan satu tangan dan keterbacaan pada layar HP.
- Pertahankan arah desain pertama yang sudah dipilih pengguna; jangan menggantinya dengan tampilan generik atau melakukan redesign ulang tanpa persetujuan.
- Buat visual kubus atau petunjuk interaktif membantu pemahaman; jangan menjadikan layar materi hanya kumpulan teks bila visual yang relevan bisa dipakai.
- Hindari dekorasi berlebihan, pola “AI slop”, dan shadow pada card yang tidak diperlukan. Gunakan komponen, warna, dan tipografi yang telah tersedia.
- Jaga fitur yang sudah ada saat memperbarui tampilan, termasuk navigasi, bookmark, progres, timer, dan aksesibilitas.

## Algoritma dan mesin kubus

- Katalog harus tetap bisa dipakai offline dan relatif ringan; JSON lokal adalah pilihan awal untuk data algoritma.
- Saat mengubah algoritma, pastikan setiap `id` unik, notasi didukung parser, dan `setupMoves` benar-benar invers dari `notation`.
- Tes katalog harus menerapkan setup lalu algoritma ke mesin kubus dan memastikan kubus kembali solved. Perbarui ekspektasi jumlah kasus hanya jika katalog memang berubah.
- Parser harus menolak notasi yang tidak dikenal atau malformed secara jelas; jangan diam-diam mengabaikan gerakan yang gagal diparse.
- Bedakan algoritma kasus tetap dari langkah intuitif atau panduan metode; jangan menggambarkan contoh LSE Roux sebagai katalog kasus lengkap jika bukan demikian.

## Validasi Android

Jalankan perintah dari root repo di PowerShell. Untuk perubahan katalog, mesin kubus, atau UI, gunakan:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Jika gagal, baca penyebabnya dan perbaiki hal yang terkait sebelum menyimpulkan tugas selesai. Jangan menginstal paket atau mengubah dependency kecuali dibutuhkan.

## Debugging nirkabel ke HP

Instal APK ke perangkat hanya jika pengguna meminta atau konteks tugas saat ini secara jelas mengizinkannya. Jangan menganggap perangkat masih terhubung dari sesi sebelumnya.

1. Minta pengguna mengaktifkan **Developer options → Wireless debugging** pada HP, dan pastikan komputer serta HP berada pada jaringan yang dapat saling menjangkau.
2. Pair menggunakan alamat dan **pairing port** yang tampil di layar Wireless debugging:

   ```powershell
   adb pair <IP_HP>:<PAIRING_PORT> <KODE_SEMENTARA>
   ```

3. Periksa koneksi:

   ```powershell
   adb devices -l
   ```

   Jika perangkat sudah berstatus `device`, lanjutkan. Jika belum, pairing port mungkin berbeda dari **connect port**. Temukan alamat dan port koneksi aktif di layar Wireless debugging atau `adb mdns services`, lalu jalankan:

   ```powershell
   adb connect <IP_HP>:<CONNECT_PORT>
   adb devices -l
   ```

4. Setelah build berhasil dan perangkat berstatus `device`, instal APK debug:

   ```powershell
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

5. Verifikasi hasil, jangan hanya mengandalkan exit code instalasi:

   ```powershell
   adb shell pm path com.aistudio.rubikmaster.kzqvn
   adb shell dumpsys package com.aistudio.rubikmaster.kzqvn
   ```

   Laporkan jika `versionName` tetap sama; APK dapat diperbarui tanpa perubahan nomor versi.

### Keamanan ADB

- Pairing code bersifat sementara dan sensitif. Jangan tulis kode atau alamat IP privat pengguna ke file repo, log, commit, dokumentasi, atau jawaban akhir.
- Gunakan hanya alamat/perangkat yang diberikan atau dikonfirmasi pengguna. Jangan mencoba menghubungi perangkat atau jaringan lain.
- Jika perangkat tidak terhubung, minta pengguna membuka kembali Wireless debugging dan memberikan pairing port/kode baru. Jangan mengklaim APK sudah terpasang.
- Setelah selesai, pengguna dapat mematikan Wireless debugging atau mencabut otorisasi komputer dari pengaturan HP.

## Batasan perubahan

- Jangan mengubah versi aplikasi, ikon, branding, format penyimpanan, atau fitur di luar permintaan tanpa alasan yang diperlukan.
- Jangan menambahkan layanan cloud atau mengirim kode/data proyek ke layanan pihak ketiga.
- Jangan mengubah atau menghapus file rahasia/konfigurasi lokal seperti `.env`, `local.properties`, atau keystore.
- Jangan membuat commit, memasang build ke HP, atau menjalankan tindakan eksternal lain kecuali pengguna meminta atau konteksnya dengan jelas mengizinkan.
