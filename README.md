# Jamu by Oscar Mandala

Aplikasi musik Android (Kotlin + Jetpack Compose) bertema **Organic Liquid Glass**: kaca ala iOS di atas **Deep Emerald**, **Sage Green**, dan **Warm Amber**.
Dulunya bernama Otacix; sejak v3.0 seluruh aplikasi dirombak total dan berganti nama menjadi **Jamu**.
Pemutaran berjalan di **latar belakang** (layanan Media3 + notifikasi pemutar).

## Desain v3.0 (rombak total)
| | |
|---|---|
| **Tema** | Organic Liquid Glass |
| **Gaya UI** | Glassmorphism terinspirasi iOS: kartu kaca membulat, navigasi melayang, kontrol tembus pandang |
| **Warna** | Deep Emerald `#04261E` / `#0B4D3A`, Sage Green `#9DB59A`, Warm Amber `#F2B84B` |
| **Huruf** | Inter (teks) dan Inter Display (judul besar, padanan terdekat SF Pro Display yang boleh disertakan bebas lisensi) |
| **Ikon** | Ikon garis minimalis dengan ujung membulat (`ui/Icons.kt`), tanpa emoji |
| **Bentuk** | Kartu kaca membulat (28 dp), navbar kapsul melayang, mini player melayang |
| **Suasana** | Modern, segar, imersif, premium |

- Tema bisa dipilih di **Kamu ▸ Tema**: *Organic Glass* (bawaan), *Sage Mist*, *Amber Dusk*. Tema lama Komik dan Neon dihapus karena tidak cocok dengan arah desain baru.
- Tepi kaca memakai dispersi cahaya **amber ke sage** (bukan pelangi), latar berupa gumpalan emerald-sage-amber yang bergerak pelan.
- Logo baru (not musik + daun + uap jamu) dipakai di ikon aplikasi, splash, Beranda, Poster Studio, dan Jamu Warp.
- Nama paket kini `id.oscarmandala.jamu`, tautan Jam bareng `jamu://jam/KODE`. Karena id paket berubah, Jamu terpasang sebagai aplikasi baru (data Otacix lama tidak ikut; pakai Cadangkan/Pulihkan bila perlu).
- Catatan huruf: **SF Pro Display** adalah huruf milik Apple dan tidak boleh disertakan di APK Android, jadi Inter dipakai. Lisensi SIL OFL ada di `licenses/OFL_Inter.txt`.

## Fitur
- **Splash screen**: splash sistem + splash animasi (logo pegas, "JAMU", "by Oscar Mandala").
- **Beranda**: sapaan, pilihan cepat, streak harian, suasana hati (mood), rak lagu, Poster Studio.
- **Cari**: pencarian YouTube (InnerTube), riwayat pencarian, cadangan YouTube Music + Piped; iTunes hanya untuk metadata (audio tetap penuh).
- **Pustaka**: lagu disukai, playlist (buat/ganti nama/hapus), terakhir diputar.
- **Pemutar penuh**: seek, acak, ulang, antrian (lompat/hapus), kecepatan 0.75×–1.5×, **timer tidur dengan fade-out** (menit atau akhir lagu).
- **Latar belakang**: tetap memutar saat layar mati / aplikasi ditutup dari layar, kontrol di notifikasi & layar kunci.
- **Cache audio**: lagu yang pernah diputar bisa diputar ulang tanpa internet.
- **Poster Studio**: playlist → poster liquid glass (**Kartu** pemutar miring / Grid 3×3 / Tumpuk), simpan ke Galeri atau bagikan.
- **Lirik**: tombol lirik di pemutar penuh (sumber LRCLIB), baris yang sedang dinyanyikan disorot dan bisa diketuk untuk loncat.
- **Dukung developer**: popup QRIS setelah splash (bisa dibuka lagi di tab Kamu), QRIS bisa disimpan ke Galeri.
- Semua ikon memakai vektor SVG (tanpa emoji).
- **Cadangkan / Pulihkan** data (JSON).

- **Liquid glass bening (v1.4)**: warna kuning dihapus dari kaca, jadi bening. Bar navigasi, mini player, dan gelembung navigasi sekarang benar-benar mem-**blur + zoom** latar di belakangnya, dengan tepi yang membelokkan cahaya dan **pecahan warna pelangi** di sisi kiri-kanan (Android 13+; Android 12 blur saja).
- **Dynamic Island (v1.4)**: pulau hitam kecil di tengah-atas layar saat lagu diputar dan aplikasi di latar belakang. Ketuk -> membesar melayang (tidak membuka aplikasi): sampul, judul, lirik berjalan, seek, jeda/lanjut, skip. Tahan lama -> buka Jamu. Berwarna kaca bening (bukan hitam). Aktifkan di tab **Kamu -> Dynamic Island**: pakai izin "Tampil di atas aplikasi lain", atau bila menu itu tidak ada di HP-mu, aktifkan layanan **Aksesibilitas** Jamu (hanya untuk menggambar pulau).

### Mode performa (otomatis)
| | **Hemat** (HP spek rendah) | **Penuh** (HP spek atas) |
|---|---|---|
| Latar | gradien biru-kuning statis | aurora bergerak + warna mengikuti sampul lagu |
| Kaca | translusen + tepi berkilau | + **kilau spekular mengikuti kemiringan HP** (sensor gravitasi) |
| Pemutar | latar aurora | sampul diburamkan (Android 12+) |
| Cache | gambar 60 MB, audio 128 MB, RGB565 | gambar 150 MB, audio 512 MB |

Terdeteksi otomatis (RAM ≥ 5,5 GB, ≥ 8 inti, Android 10+). Bisa dipaksa di **Kamu ▸ Performa**.

## Update v1.1
- **Liquid glass lebih jernih**: kaca nyaris bening dengan tepi seperti lensa (kilau kiri-atas, pantulan kanan-bawah). Mode Hemat tetap sedikit lebih pekat agar ringan dan terbaca.
- **Navbar gelembung**: gelembung bening (tanpa warna). Saat digeser membesar dan sedikit memanjang searah geseran, ikon di bawahnya ikut terzoom. Saat dilepas, gelembung jatuh memantul kenyal disertai percikan tetesan kecil.
- **Poster: hapus latar otomatis**: pilih foto latar, orangnya otomatis dipisah dari latar lalu digambar DI DEPAN kartu lagu (lagu terlihat di belakang orang).
  - Bawaan: ML Kit Selfie Segmentation (di perangkat, gratis, tanpa internet, khusus foto orang).
  - Opsional: isi kunci API **remove.bg** (tombol "API remove.bg" di Poster Studio) untuk hewan/benda. Jika gagal/kuota habis, otomatis kembali ke ML Kit.
- **Impor playlist** (Pustaka ▸ Impor):
  - YouTube / YouTube Music: lewat NewPipeExtractor. Playlist harus publik atau tidak publik-terdaftar; mix/radio dan playlist pribadi tidak bisa.
  - Spotify: daftar lagu dibaca dari halaman embed Spotify (tanpa login/kunci, maks sekitar 100 lagu), lalu tiap lagu dicocokkan ke YouTube berdasarkan artis, judul, dan durasi.
- **Lirik di layar kunci** (Kamu ▸ Lirik di layar kunci, atau tombol "Layar kunci" di pemutar): jam & tanggal besar, lirik berjalan dengan baris aktif terisi per huruf, kartu pemutar, dan "Geser ke atas untuk membuka". Tampil di atas layar kunci sistem; membuka HP tetap lewat PIN/sidik jari.
  - Otomatis muncul saat layar mati ketika lagu diputar. Android 10+ memakai notifikasi layar-penuh (butuh izin Notifikasi; Android 14+ juga izin "Notifikasi layar penuh"). Di Xiaomi/Oppo/Vivo aktifkan "Tampilkan di layar kunci".
  - Hanya lirik bertanda waktu (LRC) yang bisa berjalan.
- Dependensi baru: `com.google.mlkit:segmentation-selfie:16.0.0-beta6`. Izin baru: `USE_FULL_SCREEN_INTENT`.
- Seperti sebelumnya, **belum dikompilasi** di lingkungan pembuatan. Jika ada error Build, kirim pesannya.

## Update v1.2
- **Jenis kartu** di Poster Studio (gaya Kartu): **Gelap**, **Kaca** (buram + kilau), **Bening** (nyaris tembus pandang, tepi lensa), **Warna** (mengikuti warna sampul), **Terang** (kaca putih, teks gelap), **Gradasi**. Latar di belakang kartu kaca ikut diburamkan.
- **Kilau bintang** di sudut kartu + pita cahaya yang menyapu kaca, juga pada poster biasa (gambar diam).
- **Foto Live**: tombol *Foto Live* di Poster Studio. Pratinjau bergerak (kartu melayang & berayun pelan, kilau menyapu, bintang berkelip, orang hasil AutoCut tetap di depan). Disimpan sebagai **Motion Photo** (satu berkas .jpg = gambar diam + video 3 dtk, standar Google yang dibaca Google Foto dan galeri Android modern). Ada juga **Simpan/Bagikan MP4**.
- **Auto edit** (poster): memilih jenis kartu & tata letak otomatis lalu menyalakan Foto Live. Tombol hapus latar diganti nama **AutoCut**.
- **Video Lirik + Auto Edit** (Beranda ▸ kartu biru, atau tombol *Video lirik* di pemutar):
  - Pilih bagian lirik (ketuk baris awal lalu akhir) atau tekan **Auto edit** (memilih bagian reff otomatis).
  - **Gaya**: Fokus / Lirik / Kartu pemutar. **Rasio**: 1:1, 4:5, 9:16, 16:9. **Latar**: Kaca, Polos, Buram, Gradasi. **Huruf** (5 jenis) dan **Ketebalan** (4 tingkat). **Mulai** dan **Durasi** bisa digeser ±0,5 dtk.
  - Pratinjau bergerak langsung; **Buat video** menghasilkan MP4 (maks 45 dtk) lengkap suara lagu bila audionya AAC (bila tidak, video tanpa suara).
  - Setelah jadi: Simpan ke Galeri, **Status WA**, **WA Bisnis**, **Instagram**, atau Bagikan lainnya.
- Tanpa dependensi baru. Versi 1.2.0 (versionCode 3). Seperti sebelumnya, **belum dikompilasi** di lingkungan pembuatan; bila ada error Build, kirim pesannya.

## Update v1.3
Mengikuti video update: pemilihan lirik dari pemutar + editor Video Lirik baru.
- **Pilih lirik di pemutar**: di panel lirik, **tekan lama** satu baris untuk memilih, ketuk baris lain untuk menambah/mengurangi pilihan (baris terpilih tampil dalam kotak gelap). Tombol **Bagikan** membuka Video Lirik langsung dengan bagian itu; tombol **×** membatalkan pilihan.
- **Sinkron ulang**: bila lirik digulir manual, muncul tombol *Sinkron ulang* untuk kembali mengikuti lagu.
- **Editor Video Lirik baru**: kontrol segmen satu baris (Gaya, Rasio, Latar, Ketebalan), **Mulai** `1:23 · 18 dtk` dengan tombol −0,5 / +0,5 dtk, **Huruf** berupa menu tarik-turun, dan **Rata** teks (Otomatis / Kiri / Tengah / Kanan).
- **Pratinjau**: ketuk pratinjau (atau tombol ⏸/▶ di bawah) untuk jeda dan lanjut.
- **Tombol gambar**: membuat **gambar diam** dari momen pratinjau saat ini (jeda dulu untuk memilih momennya) -> *Gambar siap*.
- **Progres + Batal**: bilah progres saat video dibuat, dan tombol *Batal* untuk menghentikan.
- **Layar hasil**: pratinjau hasil, tombol Status WA / Status WA Bisnis / Instagram / Simpan / Lainnya (berlaku untuk video maupun gambar), serta **Ubah** (kembali ke editor) dan **Selesai**.
- Bagian lirik tetap bisa dipilih manual dan **Auto edit** tetap ada di editor.
- Tanpa dependensi baru. Versi 1.3.0 (versionCode 4). Belum dikompilasi di lingkungan pembuatan; bila ada error Build, kirim pesannya.

## Update v1.3.1 (disamakan dengan video)
- **Huruf**: Inter + Inter Display (huruf utama seluruh aplikasi, sejak v3.0) dan Rubik disertakan di `res/font` (lisensi SIL OFL ada di folder `licenses/`). Menu *Huruf* di Video Lirik: Inter (bawaan), Rubik, lalu 5 huruf sistem. Huruf pilihan juga dipakai pada gaya *Kartu pemutar*.
- **Pemutar**: lirik **layar penuh** tanpa kotak (huruf besar, tepi atas/bawah memudar), baris judul dengan sampul kecil + ikon (video lirik, layar kunci, menu ⋯), **bilah tipis** dengan sisa waktu `-5:05`, kontrol ◀◀ ⏸ ▶▶ putih, **slider volume** + ikon Bluetooth (muncul bila terhubung), dan **4 tab bawah**: Lirik, Antrian, Bagikan, Timer tidur. Menu ⋯ berisi Suka, Playlist, Lirik layar kunci, Video lirik, Kecepatan, Bagikan lagu.
- **Editor Video Lirik**: latar hitam, kontrol segmen abu-abu, urutan Gaya, Rasio, Mulai, Latar, Huruf, Ketebalan, Rata; tombol *Buat video* putih. Durasi, Auto edit, dan pilihan bagian lirik ada di bagian bawah (gulir).

## Struktur kode (mirip pola Metrolist)
```
app/src/main/java/id/oscarmandala/jamu/
  JamuApp.kt, MainActivity.kt
  data/    Models, Store (penyimpanan lokal), Yt (YouTube/Piped/iTunes), Repo
  player/  PlaybackService (Media3 ExoPlayer + MediaSession), PlayerController, Mappers
  ui/      Theme, Glass (efek liquid glass, tilt, aurora), Icons, Components, Dialogs,
           Root, Home, Search, Library, Profile, Player, Poster, Splash
  util/    Device (deteksi spek), PosterRenderer (kartu, kilau, animasi), Mp4Encoder (+MotionPhoto), LyricVideo
```

## Catatan penting
- **Bukan salinan kode Metrolist.** Di lingkungan pembuatan, akses GitHub diblokir sehingga repo Metrolist tidak bisa di-clone. Kode ditulis ulang dari nol dengan arsitektur setara (Compose + Media3 + layanan latar belakang). Metrolist berlisensi **GPL-3.0**: bila kamu menyalin kode dari sana ke proyek ini, proyek turunannya wajib dirilis dengan GPL-3.0 juga.
- **Belum dikompilasi.** Proyek ditulis tanpa Android SDK/Gradle, jadi belum pernah di-build. Bila ada error saat Sync/Build, kirim pesan error-nya agar bisa diperbaiki.
- Sumber lagu memakai **API YouTube tidak resmi** (seperti web Ocalix dan Metrolist). Bisa berhenti berfungsi kapan saja dan bisa melanggar ketentuan layanan YouTube; cocok untuk belajar/pemakaian pribadi, bukan untuk dirilis ke Play Store.
- Bila lagu gagal diputar, isi `Yt.customPiped` (di `data/Yt.kt`) dengan alamat instance Piped milikmu sendiri.
- `gradle-wrapper.jar` tidak disertakan; Android Studio mengunduh Gradle sendiri lewat `gradle-wrapper.properties`.


## Pemutaran (v3)
- URL audio: NewPipeExtractor (jalur utama), lalu klien YouTube langsung dan Piped sebagai cadangan.
- Audio diunduh per potongan 1 MiB (`player/ChunkedDataSource.kt`) memakai teknik pemutar Metrolist,
  supaya tidak ditolak/terputus oleh server googlevideo.
- Bila lagu gagal diputar, toast menampilkan alasannya.


## Update v2.0 (rombak besar)

### Tema (Kamu ▸ Tema)
Ganti tampilan satu aplikasi: **Liquid Glass** (bawaan), **Komik** (panel tebal, bayangan keras, titik halftone), **Neon Malam** (garis neon cyan/magenta), **Senja** (hangat oranye-ungu). Warna, kaca, latar, dan tombol semua ikut berubah. Tema Komik mematikan efek blur/refraksi karena gayanya datar.

### Jamu Warp (rekap bulanan)
- Setiap lagu yang didengar **≥ 30 detik** dicatat (hanya di perangkat, file `playlog.jsonl`), lengkap dengan menit mendengarkan.
- Beranda ▸ kartu **Warp** (menonjol di tanggal 1-10 saat rekap bulan lalu siap) atau Kamu ▸ Jamu Warp.
- Poster **4 halaman** 1080x1920: Ringkasan, Artis teratas, Lagu teratas, Kepribadian musik. Pilih bulan, pilih warna tema sendiri, atau **pakai fotomu** sebagai latar. Simpan satu halaman / semua, atau bagikan.
- Catatan: data Warp baru terkumpul sejak versi ini dipasang. Sebelum itu layar Warp menampilkan *contoh* dari riwayat lama. Belum ada notifikasi otomatis tiap awal bulan (hanya kartu di Beranda).

### Jam bareng (playlist bersama + chat)
- Buka playlist mana pun ▸ **Jam bareng**. Bagikan tautan `jamu://jam/KODE` atau kodenya. Teman yang gabung (Pustaka ▸ **Gabung Jam**, atau buka tautannya) otomatis memutar lagu yang sama: lagu, posisi, putar/jeda, dan lompat lagu ikut tersinkron. Semua anggota bisa mengontrol.
- Tab **Chat** di dalam Jam, dan menu ⋮ lagu ▸ **Tambah ke Jam**. Maks. 100 lagu per Jam; hanya lagu YouTube (lagu lokal/iTunes tidak ikut).
- Cara kerja: tanpa server sendiri. Perintah dikirim lewat relay publik berbasis topik (bawaan **ntfy.sh**, bisa diganti di Kamu ▸ Jam bareng). Audio tidak dikirim, tiap HP memutar sendiri dari YouTube.
- Batasan jujur: kode ruang = nama topik, siapa pun yang tahu kodenya bisa masuk, pesan tidak dienkripsi; relay gratis punya batas pesan harian; host harus membuka Jamu agar daftar lagu terkirim ke anggota baru; sinkron tidak sampai ke milidetik (kira-kira 1-3 detik, tergantung jaringan/buffer). Tautan `jamu://` kadang tidak bisa diketuk di sebagian aplikasi chat, pakai kode sebagai cadangan.

### Lossless & kualitas audio
- YouTube **tidak menyediakan lossless** (hanya AAC/Opus). Maka: Kamu ▸ **Kualitas audio** (Hemat / Normal / Tertinggi) memilih bitrate stream; format yang dipakai tampil di bawah judul pemutar.
- **Lossless sungguhan** lewat file di perangkat: Pustaka ▸ **Impor lokal** (atau Kamu ▸ Kualitas audio). FLAC, WAV, AIFF, ALAC (tergantung dukungan HP), MP3, dst. Masuk playlist "Lokal & Lossless", ditandai **LOSSLESS** + format & sample rate, diputar langsung dari file tanpa cache. Keluaran tetap lewat mixer Android (bukan bit-perfect kecuali DAC USB yang mendukung).

## Update v2.1: Jendela Mengambang
Seluruh Jamu bisa tampil sebagai **jendela kecil yang mengambang di atas aplikasi lain**, jadi kamu bisa cari lagu, atur playlist, atau lihat lirik tanpa keluar dari aplikasi yang sedang dibuka.

- **Lewat Aksesibilitas saja** (`TYPE_ACCESSIBILITY_OVERLAY`): tidak butuh izin "Tampil di atas aplikasi lain", jadi jalan di semua HP termasuk Go Edition. Memakai layanan Aksesibilitas kosong yang sama dengan Dynamic Island (tidak membaca layar atau ketikan).
- **Dua bentuk**: gelembung kecil di tepi layar (UI tidak dikomposisi, hemat RAM) dan jendela penuh. Ketuk gelembung untuk membuka jendela.
- **Jendela penuh**: seret bilah atas untuk memindah, tarik sudut kanan-bawah untuk mengubah ukuran (ukuran diingat). Tombol: panah bawah = jadi gelembung, kotak = buka Jamu layar penuh, silang = matikan.
- **Keyboard** muncul hanya saat jendela disentuh; menyentuh aplikasi di belakangnya mengembalikan fokus ke aplikasi itu. Tombol Kembali menutup layar/panel di dalam jendela dulu, baru mengecilkannya jadi gelembung.
- **Cara menyalakan**: Kamu ▸ Jendela mengambang ▸ Nyala (lalu aktifkan Jamu di Aksesibilitas), atau Pemutar ▸ titik tiga ▸ Jendela mengambang, atau ubin Pengaturan Cepat **Jamu mengambang** (nyala/mati dari aplikasi mana pun).
- Muncul hanya saat Jamu ada di latar belakang. Dialog di dalam jendela digambar di lapisan sendiri (`DialogHost`), dan pemilih file/foto dibuka lewat `FloatPickerActivity` (perantara transparan).
- File baru: `island/FloatingWindow.kt`, `island/FloatPickerActivity.kt`, `island/FloatTileService.kt`.
- Keterbatasan: jendela ini adalah Jamu sendiri, bukan jendela aplikasi lain (Android tidak mengizinkan aplikasi biasa membuat aplikasi lain mengambang). Saat jadi gelembung, posisi layar/navigasi di dalam jendela direset.

