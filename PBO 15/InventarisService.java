package app.service;

import app.dao.BarangDAO;
import app.dao.TransaksiDAO;
import app.exception.InputTidakValidException;
import app.exception.StokTidakCukupException;
import app.model.Barang;
import app.model.Transaksi;
import app.model.TransaksiKeluar;
import app.model.TransaksiMasuk;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer yang menjembatani objek-objek OOP (Barang, Transaksi)
 * dengan lapisan DAO. Di sinilah objek Transaksi (TransaksiMasuk /
 * TransaksiKeluar) benar-benar dibuat dan method prosesTransaksi()
 * (POLIMORFISME) dipanggil sebelum data disimpan ke database.
 */
public class InventarisService {

    private final BarangDAO barangDAO = new BarangDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    public void tambahBarang(String nama, String kategori, int stokAwal)
            throws InputTidakValidException, SQLException {

        if (nama == null || nama.trim().isEmpty()) {
            throw new InputTidakValidException("Nama barang tidak boleh kosong.");
        }
        if (stokAwal < 0) {
            throw new InputTidakValidException("Stok awal tidak boleh bernilai negatif.");
        }

        Barang barang = new Barang(nama, kategori, stokAwal); // OBJECT dibuat di sini
        barangDAO.tambahBarang(barang);
    }

    public List<Barang> lihatDaftarBarang() throws SQLException {
        return barangDAO.getAllBarang();
    }

    /**
     * Memproses transaksi barang masuk.
     * Membuat objek TransaksiMasuk (INHERITANCE dari Transaksi),
     * lalu memanggil prosesTransaksi() (POLIMORFISME).
     */
    public void barangMasuk(int idBarang, int jumlah)
            throws InputTidakValidException, StokTidakCukupException, SQLException {

        validasiUmum(idBarang, jumlah);

        int stokSaatIni = barangDAO.getStokTerkini(idBarang);
        Transaksi transaksi = new TransaksiMasuk(idBarang, jumlah);
        transaksi.prosesTransaksi(stokSaatIni); // polimorfisme: perilaku TransaksiMasuk

        transaksiDAO.tambahTransaksi(idBarang, transaksi.getJenisTransaksi(), jumlah);
    }

    /**
     * Memproses transaksi barang keluar.
     * Membuat objek TransaksiKeluar (INHERITANCE dari Transaksi),
     * lalu memanggil prosesTransaksi() yang akan memvalidasi stok
     * (POLIMORFISME: perilaku berbeda dari TransaksiMasuk).
     */
    public void barangKeluar(int idBarang, int jumlah)
            throws InputTidakValidException, StokTidakCukupException, SQLException {

        validasiUmum(idBarang, jumlah);

        int stokSaatIni = barangDAO.getStokTerkini(idBarang);
        Transaksi transaksi = new TransaksiKeluar(idBarang, jumlah);
        transaksi.prosesTransaksi(stokSaatIni); // polimorfisme: perilaku TransaksiKeluar (validasi stok)

        transaksiDAO.tambahTransaksi(idBarang, transaksi.getJenisTransaksi(), jumlah);
    }

    public List<Barang> lihatLaporanStok() throws SQLException {
        return barangDAO.getLaporanStok();
    }

    public List<String> lihatRiwayatTransaksi() throws SQLException {
        return transaksiDAO.getRiwayatTransaksi();
    }

    private void validasiUmum(int idBarang, int jumlah)
            throws InputTidakValidException, SQLException {

        if (jumlah <= 0) {
            throw new InputTidakValidException("Jumlah harus lebih besar dari 0.");
        }
        if (!barangDAO.isIdBarangValid(idBarang)) {
            throw new InputTidakValidException("ID barang " + idBarang + " tidak ditemukan.");
        }
    }
}