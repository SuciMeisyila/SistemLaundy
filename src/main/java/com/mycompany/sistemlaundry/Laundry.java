/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemlaundry;

import java.io.Serializable;
import java.time.LocalDate;
/**
 *
 * @author ASUS
 */
public abstract class Laundry implements Serializable{
    private static final long serialVersionUID = 1L;
    private String namaPelanggan;
    private String noTelepon;
    private double beratKg;
    private String status;
    
    private String metodePembayaran = "Tunai";
    private LocalDate tanggalMasuk = LocalDate.now();
    private String catatan = "";
    private boolean lunas = false;

    static int totalLaundryBerhasilDibuat = 0;

    public Laundry(String namaPelanggan, String noTelepon, double beratKg, String status) throws DataTidakValidException {
        setNamaPelanggan(namaPelanggan);
        setNoTelepon(noTelepon);
        setBeratKg(beratKg);
        setStatus(status);
        totalLaundryBerhasilDibuat++;
    }

    public String getNamaPelanggan() {
        return this.namaPelanggan;
    }

    public void setNamaPelanggan(String namaPelanggan) throws DataTidakValidException {
        if (namaPelanggan != null && !namaPelanggan.trim().isEmpty()) {
            this.namaPelanggan = namaPelanggan.trim();
        } else {
            throw new DataTidakValidException("Nama pelanggan tidak boleh kosong.");
        }
    }

    public String getNoTelepon() {
        return this.noTelepon;
    }

    public void setNoTelepon(String noTelepon) throws DataTidakValidException {
        if (noTelepon != null && noTelepon.matches("\\d{10,13}")) {
            this.noTelepon = noTelepon;
        } else {
            throw new DataTidakValidException("Nomor telepon harus 10-13 digit angka.");
        }
    }

    public double getBeratKg() {
        return this.beratKg;
    }

    public void setBeratKg(double beratKg) throws DataTidakValidException {
        if (beratKg >= 0) {
            this.beratKg = beratKg;
        } else {
            throw new DataTidakValidException("Berat laundry tidak boleh bernilai negatif.");
        }
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) throws DataTidakValidException {
        if (status != null && (status.equalsIgnoreCase("Diproses")
                || status.equalsIgnoreCase("Selesai")
                || status.equalsIgnoreCase("Diambil"))) {
            this.status = normalisasiStatus(status);
        } else {
            throw new DataTidakValidException("Status hanya boleh: Diproses, Selesai, atau Diambil.");
        }
    }

    private String normalisasiStatus(String status) {
        if (status.equalsIgnoreCase("Diproses")) return "Diproses";
        if (status.equalsIgnoreCase("Selesai")) return "Selesai";
        return "Diambil";
    }
    
    public String getMetodePembayaran() {
        return (metodePembayaran == null || metodePembayaran.isBlank()) ? "Tunai" : metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) throws DataTidakValidException {
        if (metodePembayaran != null && !metodePembayaran.trim().isEmpty()) {
            this.metodePembayaran = metodePembayaran.trim();
        } else {
            throw new DataTidakValidException("Metode pembayaran harus dipilih.");
        }
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) throws DataTidakValidException {
        if (tanggalMasuk == null) {
            throw new DataTidakValidException("Tanggal masuk harus dipilih.");
        }
        if (tanggalMasuk.isAfter(LocalDate.now())) {
            throw new DataTidakValidException("Tanggal masuk tidak boleh di masa depan.");
        }
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getCatatan() {
        return (catatan == null || catatan.isBlank()) ? "-" : catatan;
    }

    public void setCatatan(String catatan) throws DataTidakValidException {
        String bersih = (catatan == null) ? "" : catatan.trim();
        if (bersih.length() > 200) {
            throw new DataTidakValidException("Catatan maksimal 200 karakter.");
        }
        this.catatan = bersih;
    }

    public boolean isLunas() {
        return lunas;
    }

    public void setLunas(boolean lunas) {
        this.lunas = lunas;
    }

    public String getStatusBayar() {
        return lunas ? "Lunas" : "Belum Lunas";
    }

    public static int getTotalLaundryBerhasilDibuat() {
        return totalLaundryBerhasilDibuat;
    }
    
    public String getInfoTeks() {
        return String.format("[Laundry] %s | Telp: %s | Berat: %.1f kg | Status: %s",
                this.namaPelanggan, this.noTelepon, this.beratKg, this.status);
    }

    public void tampilkanInfo() {
        System.out.printf("[Laundry] Pelanggan: %-15s | Telp: %-13s | Berat: %5.1f kg | Status: %-9s%n",
                this.namaPelanggan, this.noTelepon, this.beratKg, this.status);
    }

    public void aksiLaundry() {
        System.out.println("-> Pesanan sedang diproses oleh petugas laundry.");
    }

    public abstract void hitungEstimasiSelesai();
}