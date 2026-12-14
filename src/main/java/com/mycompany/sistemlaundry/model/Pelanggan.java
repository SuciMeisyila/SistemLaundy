/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemlaundry.model;

import java.io.Serializable;
/**
 *
 * @author ASUS
 */
public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public static final String POLA_ID = "[A-Za-z0-9_-]{3,15}";
    public static final String POLA_TELEPON = "\\d{10,13}";
    private static final int PANJANG_MINIMAL_NAMA = 3;
    
    private String idPelanggan;
    private String nama;
    private String noTelepon;
    private String email;
    
    public Pelanggan(String idPelanggan, String nama, String noTelepon) {
        this(idPelanggan, nama, noTelepon, "-");
    }

    public Pelanggan(String idPelanggan, String nama, String noTelepon, String email) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
        this.noTelepon = noTelepon;
        this.email = email;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }
    public String getNama() {
        return nama;
    }
    public String getNoTelepon() {
        return noTelepon;
    }
    public String getEmail() {
        return  (email == null || email.isBlank()) ? "-" : email;
    }
}