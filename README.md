# Aplikasi Manajemen Inventaris Barang CLI

Aplikasi berbasis Java Console (CLI) untuk mengelola data barang pada gudang
sederhana. Dibuat sebagai project Pemrograman Berbasis Objek (PBO) dengan
penerapan konsep Object, Inheritance, Polimorfisme, dan Enkapsulasi, serta
terintegrasi dengan database MySQL (procedure, function, trigger, dan view).

## Struktur Menu

- **Kelola Barang**: Tambah Barang, Lihat Daftar Barang
- **Transaksi Barang**: Barang Masuk, Barang Keluar
- **Laporan**: Lihat Stok Barang, Lihat Riwayat Transaksi
- **Keluar**

## Struktur Project

```
InventarisCLI/
├── pom.xml
├── sql/
│   └── db_inventaris.sql        # database, tabel, procedure, function, trigger, view
└── src/main/java/app/
    ├── Main.java                 # entry point & menu CLI
    ├── model/
    │   ├── Barang.java
    │   ├── Transaksi.java        # abstract parent
    │   ├── TransaksiMasuk.java   # child (inheritance + polimorfisme)
    │   └── TransaksiKeluar.java  # child (inheritance + polimorfisme)
    ├── dao/
    │   ├── BarangDAO.java
    │   └── TransaksiDAO.java
    ├── database/
    │   └── DatabaseConnection.java
    ├── service/
    │   └── InventarisService.java
    └── exception/
        ├── StokTidakCukupException.java
        └── InputTidakValidException.java
```

## Konsep OOP yang Diterapkan

| Konsep | Penerapan |
|---|---|
| Object | Setiap data `Barang` dan `Transaksi` dibuat sebagai objek |
| Inheritance | `TransaksiMasuk` dan `TransaksiKeluar` mewarisi `Transaksi` |
| Polimorfisme | Method `prosesTransaksi()` di-override berbeda pada tiap child |
| Enkapsulasi | Seluruh atribut `private`, diakses lewat getter/setter |
| Package | `app`, `model`, `dao`, `database`, `service`, `exception` |
| Exception Handling | Try-catch pada koneksi DB, validasi input, dan validasi stok |

## Cara Menjalankan

### 1. Siapkan Database

Jalankan script `sql/db_inventaris.sql` di MySQL (misalnya lewat MySQL
Workbench, phpMyAdmin, atau CLI `mysql`):

```bash
mysql -u root -p < sql/db_inventaris.sql
```

### 2. Sesuaikan Konfigurasi Koneksi

Buka `src/main/java/app/database/DatabaseConnection.java` dan sesuaikan
`USER` dan `PASSWORD` dengan konfigurasi MySQL di komputer kamu.

### 3. Build & Jalankan (Maven)

```bash
mvn clean package
java -jar target/inventaris-cli-jar-with-dependencies.jar
```

## Struktur Database

**Tabel**
- `barang (id_barang, nama_barang, kategori, stok)`
- `transaksi (id_transaksi, id_barang, jenis_transaksi, jumlah, tanggal)`

**Database Lanjutan**
- Procedure `tambah_transaksi(id_barang, jenis_transaksi, jumlah)`
- Function `hitung_stok(id_barang)`
- Trigger update stok otomatis setelah transaksi masuk/keluar
- View `v_laporan_stok`
