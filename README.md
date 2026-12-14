
# Sistem Laundry (JavaFX MVC)

Aplikasi desktop manajemen operasional laundry berbasis **Java**, **JavaFX (FXML)**, dan **Maven** dengan pemisahan arsitektur **Model–View–Controller (MVC)**.

## Fitur Utama
- **Login Petugas**: Autentikasi masuk ke dashboard utama (`admin` / `1234`).
- **Manajemen Laundry**: Input dan kelola pesanan layanan *Kiloan*, *Satuan*, dan *Dry Cleaning*, pencarian/filter, detail item, rating, serta penghapusan data.
- **Manajemen Pelanggan**: Pendaftaran dan pengelolaan data pelanggan dengan pencegahan duplikasi ID.
- **Ringkasan & Log Transaksi**: Pemrosesan transaksi/ringkasan serta pencatatan riwayat log.
- **Persistensi Data**: Penyimpanan dan pemuatan data biner (`data_laundry.dat`) serta log transaksi (`log_transaksi.txt`).

## Struktur Paket (`com.mycompany.sistemlaundry`)
- `model`: Entitas domain (`Laundry`, `LaundryKiloan`, `LaundrySatuan`, `LaundryDryCleaning`, `Pelanggan`), `DataTidakValidException`, dan `ManajemenOutletLaundry`.
- `controller`: Pengatur alur UI dan interaksi event (`LoginController`, `DashboardController`, dll.).
- `view` / `resources`: Berkas tata letak antarmuka FXML dan aset pendukung.
- `test` (`src/test/java`): Pengujian unit & integrasi model (`ModelTest.java`).

## Cara Menjalankan
1. Buka proyek di **Apache NetBeans** (pastikan JDK dan JavaFX/Maven terkonfigurasi dengan benar).
2. Jalankan **Clean and Build** pada proyek `SistemLaundry`.
3. Jalankan kelas utama (`Launcher` / `SistemLaundry`).
4. Untuk menjalankan pengujian model dengan assertion aktif, jalankan `ModelTest.java` dengan VM option `-ea`.

## Catatan Penyimpanan Data
- Berkas `data_laundry.dat` dan `log_transaksi.txt` dibuat/dibaca saat aplikasi berjalan dan menyimpan data outlet. Jika struktur serializable berubah dan memicu error saat memuat data lama, hapus atau pindahkan berkas `data_laundry.dat` lama sebelum menjalankan ulang.