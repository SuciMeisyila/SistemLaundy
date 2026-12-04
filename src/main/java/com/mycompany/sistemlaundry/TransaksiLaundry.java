package com.mycompany.sistemlaundry;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiLaundry {

    public static void prosesTransaksi(Pelanggan pelanggan, Laundry laundry) {
        String hasil = prosesTransaksiGUI(pelanggan, laundry, LocalDate.now());
        System.out.println("\n" + hasil);
    }

    public static String prosesTransaksiGUI(Pelanggan pelanggan, Laundry laundry, LocalDate tanggalTransaksi) {
        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pelanggan.getNama()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Item      : ").append(laundry.getClass().getSimpleName()).append("\n");
        struk.append("Tanggal   : ").append(tanggalTransaksi).append("\n");
        struk.append("Bayar     : ").append(laundry.getMetodePembayaran())
             .append(laundry.isLunas() ? " (Lunas)" : " (Belum Lunas)").append("\n");
        struk.append("Status    : Berhasil dicatat di sistem.\n");

        laundry.aksiLaundry();
        if (laundry instanceof DapatDiantar) {
            ((DapatDiantar) laundry).prosesAntar();
            struk.append("Catatan   : Cucian akan diantar kurir ke alamat pelanggan.");
        } else {
            struk.append("Catatan   : Cucian diambil sendiri di outlet.");
        }

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "[" + tanggalTransaksi + "] Pelanggan: " + pelanggan.getNama()
                       + " (" + pelanggan.getIdPelanggan() + ")"
                       + " | Berat: " + laundry.getBeratKg() + " kg | Status: " + laundry.getStatus() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}