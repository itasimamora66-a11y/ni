# WiFi Guard — ZTE Edition

Proyek sumber Android untuk memindai sebagian perangkat pada jaringan lokal dan membuka halaman kontrol router ZTE di dalam aplikasi.

## Fitur
- Menampilkan IP HP dan gateway.
- Pemindaian host lokal menggunakan ping dan beberapa port umum.
- Membuka halaman admin router dalam WebView aplikasi pada gateway yang terdeteksi (default 192.168.1.1).

## Batasan penting
Aplikasi ini **belum dapat memblokir perangkat secara otomatis**. Router ZTE memiliki model dan firmware yang berbeda; tidak ada API blokir universal. Login admin dan fitur Access Control / WLAN MAC Filter / Blacklist yang didukung router tetap diperlukan. WebView hanya menampilkan panel router di dalam aplikasi, bukan melewati autentikasi atau melakukan pemblokiran otomatis.

Pemindaian juga tidak dijamin lengkap: perangkat yang memblokir ping/port bisa tidak muncul, dan Android membatasi akses ke MAC address perangkat lain.

## Build APK
1. Buka folder ini di Android Studio.
2. Tunggu Gradle sync dan pasang Android SDK Platform 35 jika diminta.
3. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

Gunakan hanya pada jaringan yang Anda miliki atau berwenang kelola.


## Build otomatis dengan GitHub Actions
1. Upload seluruh isi folder proyek ini ke repository GitHub (termasuk folder `.github/workflows`).
2. Pastikan branch utama bernama `main` atau `master`.
3. Buka tab **Actions** pada repository. Workflow **Build WiFi Guard APK** akan berjalan setelah push.
4. Setelah status workflow hijau, buka hasil run dan unduh artifact **WiFiGuard-debug-apk**.
5. Ekstrak ZIP artifact untuk mendapatkan `app-debug.apk`.

Anda juga dapat menjalankan build manual dari **Actions > Build WiFi Guard APK > Run workflow**.

APK debug ini untuk pengujian. Untuk distribusi publik, buat APK release yang ditandatangani dengan signing key pribadi; jangan simpan keystore atau password di repository.


## Upload dari Android dengan Termux (tanpa membuat folder manual)
1. Instal Termux dari F-Droid atau rilis resmi Termux.
2. Buka Termux, jalankan:
   ```sh
   termux-setup-storage
   pkg update
   pkg install git unzip -y
   ```
3. Simpan ZIP proyek di folder Download HP.
4. Di Termux jalankan:
   ```sh
   cd ~/storage/downloads
   unzip WiFiGuard-GitHub-Actions.zip
   cd WiFiGuard
   bash upload-to-github.sh
   ```
   Jika nama ZIP berbeda, sesuaikan nama pada perintah `unzip`.
5. Masukkan URL repository kosong, nama Git, dan email GitHub saat diminta.
6. Saat Git meminta password HTTPS, masukkan GitHub Personal Access Token (PAT) dengan izin `Contents: Read and write` untuk repository tersebut. GitHub tidak menerima password akun sebagai password Git HTTPS.
7. Setelah push selesai, buka tab Actions pada repository. Aktifkan Actions jika diminta, lalu lihat workflow build APK.

Jangan pernah mengirim PAT, password router, atau password GitHub ke chat atau menaruhnya di file script.
