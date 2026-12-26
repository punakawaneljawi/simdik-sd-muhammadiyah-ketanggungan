# SIMDIK — SD Muhammadiyah Ketanggungan

Aplikasi Android native untuk layanan informasi sekolah: data siswa, guru, kelas,
jadwal, presensi, nilai, pengumuman, dan core values sekolah. Antarmuka dibuat
dengan Kotlin dan Jetpack Compose; Firebase Authentication dan Cloud Firestore
menjadi backend opsional.

## Menjalankan

1. Buka repository ini menggunakan Android Studio (JDK 17 atau lebih baru dan
   Android SDK 35).
2. Jalankan konfigurasi `app` pada emulator atau perangkat Android.
3. Tanpa kredensial Firebase, aplikasi otomatis membuka **mode demo**. Login
   Firebase aktif setelah mengisi properti konfigurasi berikut melalui Gradle:

   ```properties
   FIREBASE_API_KEY=...
   FIREBASE_APP_ID=...
   FIREBASE_PROJECT_ID=...
   FIREBASE_SENDER_ID=...
   ```

   Simpan properti tersebut di `~/.gradle/gradle.properties` (bukan di repository),
   lalu sinkronkan ulang Gradle. Buat Firebase project, aktifkan Email/Password
   pada Authentication, dan daftarkan aplikasi Android dengan ID
   `id.sch.muhammadiyahketanggungan.simdik`.

## Koleksi Firestore

Setiap modul membaca koleksi dengan nama yang sama: `students`, `teachers`,
`classes`, `schedules`, `attendance`, `grades`, dan `announcements`. Dokumen
ditampilkan menggunakan field pertama yang tersedia dari `name`, `title`, atau
`date`; jika tidak ada, ID dokumen yang ditampilkan. Akun untuk login dibuat
melalui Firebase Authentication. Atur Firestore Security Rules sesuai peran
admin, guru, orang tua, dan siswa sebelum memasukkan data nyata.

Mode demo hanya untuk pratinjau antarmuka. Fitur pengelolaan data (tambah/ubah/
hapus), pembatasan akses berdasarkan peran, serta skema data final memerlukan
konfigurasi backend sekolah.
