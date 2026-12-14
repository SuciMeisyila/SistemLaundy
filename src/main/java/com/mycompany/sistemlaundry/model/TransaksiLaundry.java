package com.mycompany.sistemlaundry.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiLaundry {

    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";

    public static String prosesTransaksi(Pelanggan pelanggan, Laundry laundry) throws IOException {
        return catatTransaksi(pelanggan, laundry, LocalDate.now(), DEFAULT_FILE_LOG);
    }

    public static String catatTransaksi(Pelanggan pelanggan, Laundry laundry,
            LocalDate tanggalTransaksi, String pathLog) throws IOException {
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

        try (FileWriter pipaTulis = new FileWriter(pathLog, true)) {
            String log = "[" + tanggalTransaksi + "] Pelanggan: " + pelanggan.getNama()
                       + " (" + pelanggan.getIdPelanggan() + ")"
                       + " | Berat: " + laundry.getBeratKg() + " kg | Status: " + laundry.getStatus() + "\n";
            pipaTulis.write(log);
        }

        return struk.toString();
    }
}