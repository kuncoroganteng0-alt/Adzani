# Adzani - Jadwal Sholat, Kiblat, Al-Qur'an & Panduan Ibadah

Aplikasi pendamping ibadah Muslim modern berbasis **Android (Jetpack Compose & Material 3)** yang dirancang dengan estetika hijau zamrud dan aksen emas (*Emerald & Gold*). Mengutamakan privasi pengguna, bebas iklan, ringan, serta dapat digunakan secara luring (*offline-first*).

---

## 🌟 Fitur Utama

### 1. Waktu Sholat & Notifikasi Adzan
- **9 Waktu Sholat:** Imsak, Subuh, Terbit, Dhuha, Dzuhur, Ashar, Terbenam, Maghrib, dan Isya.
- **Metode Perhitungan:** Standar Kementerian Agama Republik Indonesia (Kemenag RI), Egyptian General Authority of Survey, Muslim World League, Umm Al-Qura University Makkah, Islamic Society of North America (ISNA), dan University of Islamic Sciences Karachi.
- **Deteksi Lokasi:** GPS otomatis dengan koordinat presisi dan ribuan daftar kota/kabupaten di seluruh Indonesia.
- **Audio Adzan Lengkap:** Adzan Makkah, Madinah, Al-Aqsha, Abu Usamah, adzan khusus Subuh, serta suara pengingat pra-adzan (pria & wanita).

### 2. Arah Kiblat Akurat
- Kompas kiblat interaktif dengan kompensasi sensor perangkat.
- Perhitungan derajat kiblat langsung ke Ka'bah (Makkah) dengan akurasi tinggi.

### 3. Al-Qur'an Digital 30 Juz & Audio
- 114 Surah lengkap dengan teks Arab mushaf standar Indonesia/Madinah, transliterasi Latin, dan terjemahan resmi Kemenag RI.
- Audio murottal per ayat dan per surah dengan kontrol pemutar responsif.
- Fitur penanda bacaan terakhir (*bookmark*) dan pencarian surah cepat.

### 4. Belajar Al-Qur'an & Tajwid
- **Huruf Hijaiyah:** Pengucapan audio interaktif setiap huruf (nama huruf dan vokal Fathah, Kasrah, Dhammah).
- **Tanda Harakat & Tajwid:** Panduan hukum bacaan (Idzhar, Idgham, Ikhfa, Iqlab, Qalqalah, Mad).
- **Metode Iqro' 1–6:** Tahapan belajar membaca Al-Qur'an dari tingkat dasar hingga mahir.

### 5. Hub Ramadhan & Puasa
- **Jadwal Imsakiyah:** Jadwal imsak, subuh, dan berbuka puasa sebulan penuh.
- **Hitung Mundur Berbuka:** Pengingat waktu sahur dan berbuka secara *real-time*.
- **Target Khatam 30 Juz & Jurnal:** Pemantau tilawah harian dan catatan amalan Ramadhan.
- **Puasa Sunnah & Qadha:** Jadwal puasa Senin-Kamis, Ayyamul Bidh, Daud, Asyura, Arafah, serta pencatat hutang puasa qadha.

### 6. Dzikir, Doa & Amalan Harian
- **Dzikir Pagi & Petang:** Bacaan Al-Ma'tsurat lengkap dengan transliterasi, arti, dan audio offline.
- **Wirid Ba'da Sholat Fardhu:** Urutan dzikir dan doa setelah sholat wajib.
- **Ayat Pilihan & Doa Nabi:** Ayat Seribu Dinar, Ayat Kursi, doa Nabi Yunus, Musa, Ibrahim, dan Ashabul Kahfi.
- **Asmaul Husna:** 99 Asmaul Husna dengan arti, fadhilah, dan audio lantunan.
- **Shalawat & Amalan Jum'at:** Kumpulan bacaan shalawat Nabi dan amalan sunnah hari Jum'at.
- **Tasbih Digital:** Penghitung dzikir dengan target putaran dan getaran haptik.

### 7. Panduan Thaharah & Gerakan Sholat
- **Panduan Wudhu:** Urutan rukun dan sunnah wudhu disertai foto ilustrasi tata cara dan doa.
- **Panduan Gerakan Sholat:** 8 rukun gerakan sholat fardhu (Takbir, Qiyam, Ruku', I'tidal, Sujud, Duduk di Antara Dua Sujud, Tasyahud, dan Salam) dengan ilustrasi akurat dan audio bacaan.
- **Sholat Sunnah:** Panduan tata cara sholat Tahajud, Dhuha, Rawatib, Witir, Tarawih, Hajat, Taubat, dan Istikharah.

### 8. Kalkulator Zakat, Fidyah & Masjid Terdekat
- **Kalkulator Zakat:** Zakat Fitrah, Zakat Profesi/Penghasilan, dan Zakat Maal (Emas/Tabungan) sesuai nishab terkini.
- **Kalkulator Fidyah:** Perhitungan fidyah harian berdasarkan standar BAZNAS (rupiah dan beras).
- **Masjid Terdekat:** Pencarian lokasi masjid dan musholla terdekat secara langsung menggunakan GPS via OpenStreetMap Overpass API.

---

## 🛠️ Arsitektur & Teknologi

- **Bahasa:** Kotlin 100%
- **UI Framework:** Jetpack Compose (Material Design 3)
- **Komponen Android:** ViewModel, StateFlow, Coroutines, Room Database, DataStore Preferences
- **Audio:** MediaPlayer dengan penanganan fallback ganda dan manajemen cache audio lokal
- **Sensor:** SensorManager (Accelerometer & Magnetometer) untuk Kompas Kiblat
- **Peta/Lokasi:** Play Services Location & OpenStreetMap Overpass API
- **Build System:** Gradle (Kotlin DSL - `.gradle.kts`) dengan Android Gradle Plugin (AGP)

---

## 🚀 Cara Membuat File APK di GitHub Actions

Repositori ini sudah dilengkapi alur kerja otomatis (*workflow*) GitHub Actions untuk membuat APK secara langsung di server cloud tanpa perlu memasang Android Studio di komputer Anda.

### Langkah-langkah:
1. Masuk ke halaman repositori proyek ini di **GitHub**.
2. Klik tab **Actions** di menu atas.
3. Pada daftar alur kerja di sebelah kiri, klik **Build Adzani APK**.
4. Klik tombol **Run workflow** di sebelah kanan atas:
   - Pilih jenis APK: **`debug`** (siap langsung dipasang di HP Android).
   - Klik tombol hijau **Run workflow**.
5. Tunggu hingga proses kompilasi selesai (sekitar 2–3 menit dengan tanda centang hijau).
6. Klik pada hasil eksekusi alur kerja tersebut, lalu gulir ke bawah ke bagian **Artifacts**.
7. Unduh file **`adzani-debug-apk`**, ekstrak file `.zip`, dan pasang file `.apk` ke ponsel Android Anda.

---

## 💻 Menjalankan / Kompilasi Lokal

Jika ingin mengompilasi proyek ini langsung di komputer lokal menggunakan Android Studio:
```bash
# Klon repositori
git clone https://github.com/koploacong-oss/Adzani.git
cd Adzani

# Kompilasi Debug APK
./gradlew :app:assembleDebug

# Hasil APK akan tersedia di:
# app/build/outputs/apk/debug/app-debug.apk
```

---

## 📜 Lisensi & Catatan Privasi

- Proyek ini dirancang tanpa pelacak pihak ketiga (*no tracking*) dan tanpa analitik pengguna.
- Seluruh hisab astronomi sholat dijalankan secara lokal di perangkat pengguna.
