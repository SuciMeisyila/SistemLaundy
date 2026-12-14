/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ASUS
 */
import com.mycompany.sistemlaundry.model.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ModelTest {

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST SISTEM LAUNDRY ===");

        // TC-01 (Positive): Pembuatan objek LaundryKiloan valid
        try {
            LaundryKiloan lk = new LaundryKiloan(
                    "Budi Santoso",
                    "081234567890",
                    3.5,
                    Laundry.STATUS_DIPROSES,
                    "Reguler",
                    8000
            );
            assert "Budi Santoso".equals(lk.getNamaPelanggan()) : "Nama pelanggan tidak sesuai";
            assert Math.abs(lk.hitungTotal() - 28000.0) < 0.001 : "Perhitungan total kiloan tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek LaundryKiloan valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak berat negatif / nomor telepon tidak valid
        try {
            new LaundryKiloan(
                    "Sari",
                    "123",
                    -2.0,
                    Laundry.STATUS_DIPROSES,
                    "Express",
                    10000
            );
            System.out.println("[FAIL] TC-02: Seharusnya melempar DataTidakValidException.");
        } catch (DataTidakValidException e) {
            System.out.println("[PASS] TC-02: Input tidak valid ditolak -> " + e.getMessage());
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-02: " + e.getMessage());
        }

        // TC-03 (Negative): Menolak jumlah barang satuan <= 0
        try {
            new LaundrySatuan(
                    "Andi",
                    "081298765432",
                    1.0,
                    Laundry.STATUS_DIPROSES,
                    "Jas",
                    0,
                    25000
            );
            System.out.println("[FAIL] TC-03: Seharusnya menolak jumlah barang 0.");
        } catch (DataTidakValidException e) {
            System.out.println("[PASS] TC-03: Validasi LaundrySatuan tepat -> " + e.getMessage());
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-03: " + e.getMessage());
        }

        // TC-04 (Negative & Encapsulation): Koleksi read-only & getJumlahLaundry akurat
        try {
            ManajemenOutletLaundry model = new ManajemenOutletLaundry(
                    "Outlet Uji",
                    "test_laundry_enc.dat",
                    "test_log_enc.txt"
            );
            model.tambahLaundry(new LaundryKiloan(
                    "Rina",
                    "085612345678",
                    2.0,
                    Laundry.STATUS_SELESAI,
                    "Reguler",
                    7000
            ));
            assert model.getJumlahLaundry() == 1 : "Jumlah laundry seharusnya 1";

            List<Laundry> readOnly = model.getDaftarLaundry();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList & getJumlahLaundry valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Negative): Penolakan duplikasi ID pelanggan di Model
        try {
            ManajemenOutletLaundry model = new ManajemenOutletLaundry(
                    "Outlet Uji Anggota",
                    "test_laundry_plg.dat",
                    "test_log_plg.txt"
            );
            model.tambahPelanggan(new Pelanggan("PLG001", "Dina", "081122334455"));
            model.tambahPelanggan(new Pelanggan("PLG001", "Dina Kedua", "081122334466"));
            System.out.println("[FAIL] TC-05: Seharusnya menolak duplikasi ID pelanggan.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-05: Duplikasi ID pelanggan ditolak di Model.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        }

        // TC-06 (Integration): Persistensi File I/O (.dat dan .txt)
        String fileDbUji = "test_sistem_laundry.dat";
        String fileLogUji = "test_log_laundry.txt";
        try {
            ManajemenOutletLaundry modelSimpan = new ManajemenOutletLaundry(
                    "Outlet I/O",
                    fileDbUji,
                    fileLogUji
            );
            modelSimpan.tambahLaundry(new LaundryKiloan(
                    "Tono",
                    "082233445566",
                    4.0,
                    Laundry.STATUS_DIPROSES,
                    "Express",
                    10000
            ));
            modelSimpan.tambahPelanggan(new Pelanggan("PLG010", "Tono", "082233445566"));
            modelSimpan.prosesTransaksi("PLG010", 0, LocalDate.now());
            modelSimpan.simpanDataKeFile();

            ManajemenOutletLaundry modelMuat = new ManajemenOutletLaundry(
                    "Outlet I/O",
                    fileDbUji,
                    fileLogUji
            );
            modelMuat.muatDataDariFile();

            List<Laundry> ditemukan = modelMuat.cariLaundry("Tono");
            assert !ditemukan.isEmpty() && modelMuat.getJumlahLaundry() == 1 : "Data laundry gagal dimuat";
            assert modelMuat.getJumlahPelanggan() == 1 : "Data pelanggan gagal dimuat";
            assert modelMuat.getIsiLogTeks().contains("PLG010") : "Log transaksi tidak tercatat";
            System.out.println("[PASS] TC-06: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}