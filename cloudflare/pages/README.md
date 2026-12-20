# Scaffold Cloud ACube

Folder ini berisi landing page Cloudflare Pages dan Pages Functions untuk API. Backend menggunakan Clerk untuk memverifikasi sesi, Neon untuk data akun, R2 untuk file privat, dan adapter Resend untuk email transaksional.

> **Status:** ini baru scaffold lokal. Belum ada akun layanan, database cloud, bucket R2, atau deployment yang dibuat. Login Clerk dan pemanggilan API dari aplikasi Android juga belum dihubungkan. Room tetap menjadi penyimpanan lokal; katalog algoritma tetap offline di aset JSON.

## 1. Persiapan lokal

### Persyaratan

- Node.js 22.18 atau lebih baru dan npm.
- PowerShell dari root repository ACube.
- Akun Cloudflare diperlukan nanti untuk membuat bucket dan deploy. Akun Neon, Clerk, dan Resend diperlukan untuk mencoba integrasi masing-masing.

### Instal dan jalankan scaffold

Jalankan dari root repository:

```powershell
Set-Location .\cloudflare\pages
npm install
if (!(Test-Path .dev.vars)) { Copy-Item .dev.vars.example .dev.vars }
code .dev.vars
```

`.dev.vars` adalah konfigurasi khusus lokal dan sudah diabaikan Git. Isi nilai yang tersedia dari dashboard layanan masing-masing; jangan mengganti `.dev.vars.example` dengan secret asli dan jangan mengirim secret melalui chat.

Periksa kode dan tes:

```powershell
npm run build
npm test
```

Jalankan situs dan API lokal:

```powershell
npm run dev
```

Buka `http://localhost:8788`. Cek API dengan:

```powershell
Invoke-RestMethod http://localhost:8788/api/health
```

Respons `{"status":"ok","service":"acube-cloud"}` hanya memastikan Pages Functions berjalan; ini **tidak** membuktikan Neon, Clerk, Resend, atau R2 sudah tersambung. Endpoint terlindungi akan mengembalikan `401` tanpa bearer token. Jangan menguji upload ke data produksi dari server lokal; binding R2 lokal memakai penyimpanan development Wrangler.

## 2. Buat dan siapkan Neon

1. Buat akun di Neon, lalu buat project PostgreSQL baru. Pilih region yang dekat dengan pengguna dan simpan nama project/database.
2. Buka **SQL Editor** untuk database tersebut.
3. Jalankan [`migrations/0001_init.sql`](./migrations/0001_init.sql), lalu [`migrations/0002_account_sync.sql`](./migrations/0002_account_sync.sql), masing-masing satu kali dan berurutan. Migrasi kedua menambahkan metadata konflik dan tombstone untuk sinkronisasi penghapusan.
4. Di Neon, pilih **Connect** dan salin connection string PostgreSQL untuk database yang benar. Gunakan pooled connection string bila Neon menawarkannya untuk deployment serverless.
5. Tempel string tersebut sebagai nilai `NEON_DATABASE_URL` di `.dev.vars`. Jangan menaruhnya di `wrangler.jsonc`, source code, atau APK.

API membuat/memperbarui baris profil saat pengguna melakukan `POST /api/sync`. Foreign key memastikan solve dan mastery selalu terkait ke Clerk user ID yang diverifikasi server.

## 3. Buat dan siapkan Clerk

1. Buat aplikasi ACube di Clerk Dashboard. Pilih metode login yang akan dipakai saat integrasi Android/web dibuat.
2. Ambil issuer dari konfigurasi instance Clerk. `CLERK_ISSUER` harus cocok persis dengan klaim `iss` pada session token—jangan menambahkan atau menghapus slash tanpa mencocokkan nilainya.
3. Set `CLERK_JWKS_URL` ke endpoint JWKS instance, umumnya `https://<domain-frontend-Clerk>/.well-known/jwks.json`. Endpoint ini berisi public key untuk memeriksa tanda tangan token; private/secret key Clerk tidak diperlukan oleh scaffold ini.
4. Isi `CLERK_ALLOWED_PARTIES` dengan origin yang memang diizinkan, dipisahkan koma jika lebih dari satu. Jika token memiliki klaim `azp`, API akan menolak origin yang tidak ada di daftar. Untuk development dan production, gunakan origin masing-masing yang benar—jangan biarkan nilai contoh.
5. Biarkan `CLERK_AUDIENCE` kosong kecuali Anda memang mengatur audience pada token Clerk. Jika diatur, nilai di `.dev.vars` harus sama persis dengan klaim `aud`.
6. Salin issuer, JWKS URL, audience (bila digunakan), dan allowed parties ke `.dev.vars`.

API hanya mempercayai `sub` dari token yang tanda tangan dan issuer-nya valid untuk menentukan pemilik data. Header `X-ACube-User-ID` dari Android hanya dipakai sebagai pemeriksaan tambahan dan harus cocok dengan `sub`; header itu tidak menentukan pemilik data. Jangan menaruh secret key Clerk di aplikasi Android.

## 4. Penyimpanan file (opsional)

R2 hanya diperlukan bila aplikasi mulai mengunggah file pengguna. Sinkronisasi progres saat ini memakai Neon saja, jadi bucket R2 tidak perlu dibuat. Tanpa binding R2, endpoint `/api/files` akan merespons `503 File storage is not configured`.

## 5. Email (opsional)

1. Buat akun Resend dan tambahkan domain pengirim yang Anda miliki.
2. Ikuti instruksi DNS Resend untuk memverifikasi domain. Tunggu sampai status domain terverifikasi.
3. Buat API key di Resend dengan izin minimum yang tersedia untuk mengirim email.
4. Isi `RESEND_FROM_EMAIL` dengan alamat dari domain yang sudah diverifikasi, misalnya `ACube <noreply@domain-anda>`.
5. Simpan API key di `RESEND_API_KEY` pada `.dev.vars`. Jangan commit nilainya.

`src/email.ts` menyediakan adapter server-side ke Resend. Belum ada route publik yang mengizinkan klien mengirim email bebas; sebelum mengaktifkan pengiriman, tentukan event dan template yang dibutuhkan (misalnya pemberitahuan progres). Email verifikasi/reset akun perlu ditetapkan pada konfigurasi Clerk yang sesuai. Resend adalah API pengiriman email, bukan inbox Gmail.

Resend tidak diperlukan untuk sinkronisasi progres. Siapkan hanya jika nanti ACube mengirim email transaksional.

## 6. Buat project dan deploy ke Cloudflare Pages

Lakukan ini setelah migrasi Neon dan konfigurasi Clerk siap. Resend dan R2 opsional.

1. Pastikan branch produksi Git memang `main` (branch repository saat ini) atau ubah branch pada perintah berikut sesuai branch yang akan dipakai.
2. Login Wrangler bila belum:

   ```powershell
   npx wrangler login
   ```

3. Buat project Pages:

   ```powershell
   npx wrangler pages project create acube-cloud --production-branch main
   ```

4. Dari folder `cloudflare/pages`, simpan secret production melalui prompt Wrangler. Jalankan satu per satu; paste nilainya pada prompt, jangan menambahkannya sebagai argumen command:

   ```powershell
   npx wrangler pages secret put NEON_DATABASE_URL --project-name=acube-cloud
   ```

5. Di Cloudflare Dashboard buka **Workers & Pages → acube-cloud → Settings → Variables and Secrets**. Tambahkan nilai konfigurasi non-secret untuk Production: `CLERK_ISSUER`, `CLERK_JWKS_URL`, dan `CLERK_ALLOWED_PARTIES`. Tambahkan `CLERK_AUDIENCE` hanya jika audience token dikonfigurasi. Untuk Preview, tentukan dan isi variabel terpisah bila preview akan dipakai.
7. Dari `cloudflare/pages`, validasi sebelum deploy:

   ```powershell
   npm run build
   npm test
   ```

8. Deploy:

   ```powershell
   npm run deploy
   ```

9. Buka URL Pages yang ditampilkan Wrangler. Periksa landing page dan `https://<domain-pages-anda>/api/health`. Jangan menganggap API cloud siap hanya dari health check; uji route terlindungi dengan session token Clerk valid setelah Android dibangun dengan base URL Pages tersebut.

Deployment dapat membuat resource atau menimbulkan biaya sesuai paket dan pemakaian layanan. Scaffold lokal ini tidak menjalankan perintah login, membuat akun, membuat resource cloud, atau deploy secara otomatis.

## 7. Kontrak API yang tersedia

Semua route selain health memerlukan:

```http
Authorization: Bearer <Clerk session token>
```

`GET /api/sync` dan `POST /api/sync` juga memerlukan `X-ACube-User-ID` yang sama dengan subject token Clerk.

- `GET /api/health`: health check publik untuk proses Pages, tidak mengecek koneksi ke provider.
- `GET /api/sync`: mengembalikan array `solves`, `mastery`, dan `deletedSolves` milik pengguna.
- `POST /api/sync`: menerima array `solves`, `mastery`, dan `deletedSolves`, maksimum 500 item per array dan body 1 MB. Payload divalidasi lalu di-upsert dalam transaksi Neon.
- `POST /api/files`: body berisi byte gambar mentah dan `Content-Type` JPEG/PNG/WebP; maksimum 8 MiB. Respons berisi `id`, `contentType`, dan `size`.
- `GET /api/files/:fileId`: mengunduh file milik pengguna saat ini.
- `DELETE /api/files/:fileId`: menghapus file milik pengguna saat ini.

`clientId` solve harus stabil untuk rekaman lokal yang sama. Android menyimpan ID unik untuk setiap solve, memakai timestamp perubahan untuk penyelesaian konflik, dan mengirim tombstone supaya penghapusan offline tidak muncul kembali. Request Android dipecah menjadi batch kecil dan aman diulang.

## 8. Batas scaffold saat ini

- Android menggunakan Clerk session token dan Room terisolasi per akun; data lokal lama dipertahankan dan diklaim oleh akun pertama setelah migrasi aplikasi.
- Sinkronisasi Android aktif hanya jika base URL Pages diberikan saat build. Dari root repo, gunakan:

  ```powershell
  .\gradlew.bat assembleDebug "-PacubeSyncBaseUrl=https://<domain-pages-anda>"
  ```

- API cloud belum siap sebelum variabel Clerk/Neon dikonfigurasi, migrasi Neon dijalankan, dan Pages dideploy. Tanpa base URL, aplikasi tetap menyimpan progres secara lokal dan menampilkan status bahwa sinkronisasi belum dikonfigurasi.
- Email belum dikirim otomatis karena belum ada event/template yang dipilih.
- Katalog algoritma tetap offline di aset JSON; tidak dipindah ke Neon.

## Referensi resmi

- [Cloudflare Pages Functions](https://developers.cloudflare.com/pages/functions/)
- [Cloudflare Pages configuration](https://developers.cloudflare.com/pages/functions/wrangler-configuration/)
- [Neon serverless driver](https://neon.com/docs/serverless/serverless-driver)
- [Verifikasi JWT Clerk](https://clerk.com/docs/guides/sessions/manual-jwt-verification)
- [Resend Send Email API](https://resend.com/docs/api-reference/emails/send-email)
- [Cloudflare R2 Workers API](https://developers.cloudflare.com/r2/api/workers/workers-api-usage/)
