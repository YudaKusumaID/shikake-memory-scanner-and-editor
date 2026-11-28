# Shikake Memory Scanner and Editor

Shikake adalah aplikasi desktop Windows x64 untuk memindai dan mengubah nilai pada memori proses. Proyek ini dibuat untuk tugas Pemrograman Berorientasi Objek dengan cakupan exact dan comparison scan, address list, Freeze Value, penyimpanan daftar, dan Write Value.

Gunakan Shikake hanya pada Demo Target atau proses yang Anda miliki dan izinkan untuk diuji. Proyek ini tidak memiliki driver kernel, debugger, DLL injection, atau mekanisme bypass proteksi.

## Kebutuhan

- Windows x64.
- JDK 24 x64.
- Maven 3.9 atau Maven bawaan IDE.

## Build

```powershell
mvn clean package
```

Hasil packaging:

```text
target/shikake.jar
```

Jalankan aplikasi utama:

```powershell
java --enable-native-access=ALL-UNNAMED -jar target/shikake.jar
```

Jalankan Demo Target dari class hasil build:

```powershell
java --enable-native-access=ALL-UNNAMED -cp target/shikake.jar org.shikake.demo.DemoTargetApp
```

Demo Target menyimpan Int32 dan Float32 pada native memory. Alamatnya tidak ditampilkan pada antarmuka sehingga proses pencarian tetap dilakukan melalui scanner.

## Cara demonstrasi

1. Jalankan Demo Target.
2. Jalankan Shikake.
3. Klik `Select Process`.
4. Cari proses Java Demo Target berdasarkan PID.
5. Masukkan nilai Int32 yang terlihat pada Demo Target.
6. Jalankan `First Scan`.
7. Ubah nilai melalui Demo Target.
8. Pilih mode `Changed` lalu jalankan `Next Scan`, atau masukkan nilai baru dengan mode `Exact Value`.
9. Pilih hasil lalu klik `Add Address` dan isi deskripsi.
10. Pilih address list lalu klik `Edit Value`.
11. Aktifkan checkbox `Freeze` untuk mempertahankan nilai terakhir.
12. Gunakan `Save List` dan `Open List` untuk menyimpan atau memuat metadata address.
13. Pastikan nilai pada Demo Target berubah.

## Fitur

- Daftar proses melalui Tool Help API.
- Akses proses melalui `OpenProcess`.
- Enumerasi region melalui `VirtualQueryEx`.
- Pembacaan memori melalui `ReadProcessMemory`.
- Penulisan memori melalui `WriteProcessMemory`.
- Exact Value, Changed, Unchanged, Increased, dan Decreased scan untuk Int32 dan Float32.
- First Scan dan Next Scan dengan snapshot nilai per kandidat.
- Pembatalan dan progress scan.
- Address list dengan deskripsi, refresh otomatis, dan Freeze Value.
- Penyimpanan address list ke file `.shikake`.
- Verifikasi baca ulang setelah Write Value.
- Penanganan access denied, proses berhenti, dan alamat tidak valid.

## Struktur PBO

- `ValueType` menjadi abstraksi tipe nilai.
- `Int32ValueType` dan `Float32ValueType` memberi implementasi polimorfik.
- `ProcessMemorySession` mengenkapsulasi native process handle.
- `MemoryScanner` menangani pencarian tanpa mengetahui detail UI.
- `MemoryEditor` menangani pembacaan dan penulisan nilai.
- `ScanController` mengelola state dan background worker.
- Table model memisahkan data dari komponen Swing.

## Pengujian

Jalankan unit test:

```powershell
mvn test
```

Smoke scenario Windows menjalankan Demo Target sebagai proses terpisah, memindai nilai awal, menjalankan Next Scan, menulis nilai akhir, lalu memeriksa nilai pada target:

```powershell
java --enable-native-access=ALL-UNNAMED -cp target/shikake.jar org.shikake.demo.SmokeScenario
```

## Batasan

- Hanya Windows x64 dan JVM x64.
- First Scan menggunakan Exact Value. Mode perbandingan tersedia pada Next Scan.
- Hanya Int32 dan Float32.
- Scan menggunakan alignment 4 byte.
- Protected process dan proses dengan integrity level lebih tinggi dapat menolak akses.
- Hasil scan dibatasi untuk mencegah penggunaan memori yang tidak terkendali.
- Address yang dimuat dari file dapat berubah setelah proses dimulai ulang dan harus diverifikasi pada proses target.
- Freeze berjalan melalui refresh periodik aplikasi, bukan proteksi kernel.
