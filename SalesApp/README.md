# Aplikasi Penjualan Berbasis Java GUI dan MySQL

Aplikasi desktop sederhana (Java Swing + JDBC + MySQL) untuk mengelola data
barang, pelanggan, dan transaksi penjualan.

## Struktur Folder

```
SalesApp/
├── sql/
│   └── database.sql          <- Jalankan ini di MySQL terlebih dahulu
├── src/penjualan/
│   ├── Main.java              <- Entry point aplikasi
│   ├── model/                 <- Entitas, User, Pelanggan, Barang, Transaksi, DetailTransaksi
│   ├── dao/                   <- Akses JDBC (UserDAO, BarangDAO, PelangganDAO, TransaksiDAO)
│   ├── exception/              <- Custom exception (DataNotFoundException, StokTidakCukupException, InputTidakValidException)
│   ├── util/                  <- DatabaseConnection (koneksi JDBC)
│   └── view/                  <- Semua tampilan Swing (Login, Main, Barang, Pelanggan, Transaksi, Laporan, User)
```

## Cara Menjalankan

### 1. Siapkan Database
- Buka MySQL (Workbench / CLI / phpMyAdmin).
- Jalankan seluruh isi file `sql/database.sql`. Ini akan membuat database
  `db_penjualan`, semua tabel, **stored procedure**, **function**,
  **trigger**, **view**, serta data awal (seed).

### 2. Siapkan Driver JDBC MySQL
- Download `mysql-connector-j-<versi>.jar` dari situs resmi MySQL
  (Connector/J) atau via Maven Central.
- Simpan jar tersebut, misal di folder `lib/mysql-connector-j.jar`.

### 3. Sesuaikan Koneksi
Buka `src/penjualan/util/DatabaseConnection.java`, sesuaikan:
```java
private static final String URL = "jdbc:mysql://localhost:3306/db_penjualan?useSSL=false&serverTimezone=Asia/Jakarta";
private static final String USER = "root";
private static final String PASSWORD = ""; // isi password MySQL Anda
```

### 4. Compile & Jalankan (via terminal)
```bash
# Compile
javac -d bin $(find src -name "*.java")

# Jalankan (Windows pakai ; sebagai pemisah classpath, Linux/Mac pakai :)
java -cp "bin:lib/mysql-connector-j.jar" penjualan.Main
```

Atau jika pakai **NetBeans / IntelliJ / Eclipse**: buat Java project baru,
copy folder `src` ke dalamnya, tambahkan `mysql-connector-j.jar` ke
Libraries/Referenced Libraries, lalu Run `Main.java`.

### 5. Login
Akun default (dari seed data):
- Username: `admin` / Password: `admin123` (role ADMIN, bisa akses menu Data User)
- Username: `kasir1` / Password: `kasir123` (role KASIR)

## Fitur yang Diimplementasikan

| Ketentuan Tugas          | Implementasi |
|---------------------------|--------------|
| Login                     | `LoginFrame` + `UserDAO.login()` |
| CRUD Data User             | `UserPanel` + `UserDAO` (khusus role ADMIN) |
| CRUD Data Barang           | `BarangPanel` + `BarangDAO` |
| CRUD Data Pelanggan        | `PelangganPanel` + `PelangganDAO` |
| Pencarian Data Barang      | Kolom cari di `BarangPanel` (`BarangDAO.cari()`) |
| Pencarian Data Pelanggan   | Kolom cari di `PelangganPanel` (`PelangganDAO.cari()`) |
| Transaksi Penjualan        | `TransaksiPanel` (keranjang) + `TransaksiDAO.simpanTransaksi()` |
| Laporan Penjualan          | `LaporanPanel`, data dari `view_laporan_penjualan` |

### Konsep PBO (OOP)
- **Class & Object**: setiap entitas (`User`, `Barang`, `Pelanggan`, dst.) adalah class, diinstansiasi menjadi object di DAO & GUI.
- **Enkapsulasi**: seluruh field bersifat `private`/`protected`, diakses lewat getter/setter; setter pada `Barang` dan `Entitas` melakukan validasi (harga/stok tidak boleh negatif, nama tidak boleh kosong).
- **Inheritance**: `User` dan `Pelanggan` **extends** kelas abstrak `Entitas`.
- **Polimorfisme**: method abstrak `Entitas.getInfo()` di-override berbeda oleh `User` dan `Pelanggan`.
- **Package**: kode dipisah rapi menjadi `model`, `dao`, `exception`, `util`, `view`.
- **Exception Handling**: custom exception `DataNotFoundException`, `StokTidakCukupException`, `InputTidakValidException`, ditangani dengan try-catch di setiap panel dan DAO.

### Database
- **Stored Procedure**: `sp_buat_transaksi` (buat header transaksi), `sp_tambah_item_transaksi` (tambah item + trigger stok).
- **Function**: `fn_hitung_total_transaksi` (menghitung total dari detail transaksi).
- **Trigger**: `trg_cek_stok` (BEFORE INSERT, menolak jika stok kurang), `trg_update_stok` (AFTER INSERT, otomatis mengurangi stok).
- **View**: `view_laporan_penjualan` (laporan ringkas), `view_detail_penjualan` (laporan rinci per item).

## Catatan
- Kode sudah dikompilasi (`javac`) di lingkungan pembuatan dan **bebas dari
  error sintaks**. Karena tidak tersedia server MySQL di lingkungan ini,
  pengujian koneksi database perlu dilakukan di komputer Anda sendiri
  setelah database dibuat dan driver JDBC dipasang.
- Untuk kebutuhan tugas (upload ke GitHub, video live coding, laporan PDF),
  struktur folder ini sudah siap di-push langsung sebagai repository.
