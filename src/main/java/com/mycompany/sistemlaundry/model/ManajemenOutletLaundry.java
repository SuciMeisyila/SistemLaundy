package com.mycompany.sistemlaundry.model;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Mengelola seluruh data operasional outlet laundry, daftar pelanggan,
 * serta persistensi berkas biner (.dat) dan log transaksi (.txt).
 */

public class ManajemenOutletLaundry {
    /**
     * Menambahkan data laundry baru setelah melewati validasi domain.
     *
     * @param laundry objek laundry yang akan ditambahkan
     * @throws DataTidakValidException jika data laundry tidak memenuhi aturan validasi
     */

    private static final String DEFAULT_FILE_DATABASE = "data_laundry.dat";
    private static final String DEFAULT_FILE_LOG = TransaksiLaundry.DEFAULT_FILE_LOG;
    private static final int RATING_MINIMAL = 1;
    private static final int RATING_MAKSIMAL = 5;
    private static final int PANJANG_MINIMAL_NAMA_OUTLET = 3;

    private String namaOutlet;
    private final String fileDatabase;
    private final String fileLog;
    private RuangLaundry ruangCuciUtama;
    private ArrayList<Laundry> daftarLaundry;
    private HashMap<String, Pelanggan> dataPelanggan;

    public ManajemenOutletLaundry(String namaOutlet) {
        this(namaOutlet, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    public ManajemenOutletLaundry(String namaOutlet, String fileDatabase, String fileLog) {
        this.namaOutlet = namaOutlet;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.ruangCuciUtama = new RuangLaundry("Ruang Cuci Utama", 50);
        this.daftarLaundry = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaOutlet() {
        System.out.println("\n... Menginisialisasi Sistem " + this.namaOutlet + " ...");
        ruangCuciUtama.bukaRuangan();
    }

    public String getNamaOutlet() {
        return this.namaOutlet;
    }

    public void setNamaOutlet(String namaOutlet) {
        if (namaOutlet == null || namaOutlet.trim().length() < PANJANG_MINIMAL_NAMA_OUTLET) {
            throw new IllegalArgumentException(
                    "Nama outlet minimal " + PANJANG_MINIMAL_NAMA_OUTLET + " karakter.");
        }
        this.namaOutlet = namaOutlet.trim();
    }

    public int getJumlahLaundry() {
        return daftarLaundry.size();
    }

    public int getJumlahPelanggan() {
        return dataPelanggan.size();
    }

    public boolean pelangganTerdaftar(String idPelanggan) {
        return dataPelanggan.containsKey(idPelanggan);
    }

    public Pelanggan getPelanggan(String idPelanggan) {
        return dataPelanggan.get(idPelanggan);
    }

    public Laundry getLaundryInt(int index) {
        if (index < 0 || index >= daftarLaundry.size()) {
            throw new IndexOutOfBoundsException("Indeks laundry tidak valid.");
        }
        return daftarLaundry.get(index);
    }

    public List<Laundry> getDaftarLaundry() {
        return Collections.unmodifiableList(this.daftarLaundry);
    }

    public List<Pelanggan> getDaftarPelanggan() {
        ArrayList<Pelanggan> hasil = new ArrayList<>(dataPelanggan.values());
        hasil.sort((a, b) -> a.getIdPelanggan().compareToIgnoreCase(b.getIdPelanggan()));
        return Collections.unmodifiableList(hasil);
    }

    public void tambahLaundry(Laundry laundryBaru) {
        if (laundryBaru == null) {
            throw new IllegalArgumentException("Objek laundry tidak boleh null.");
        }
        daftarLaundry.add(laundryBaru);
    }

    public void tambahPelanggan(Pelanggan pelangganBaru) {
        if (pelangganBaru == null) {
            throw new IllegalArgumentException("Objek pelanggan tidak boleh null.");
        }
        if (dataPelanggan.containsKey(pelangganBaru.getIdPelanggan())) {
            throw new IllegalArgumentException(
                    "ID " + pelangganBaru.getIdPelanggan() + " sudah terdaftar (duplikasi ditolak).");
        }
        dataPelanggan.put(pelangganBaru.getIdPelanggan(), pelangganBaru);
    }

    public void hapusLaundry(int index) {
        if (index < 0 || index >= daftarLaundry.size()) {
            throw new IndexOutOfBoundsException("Indeks laundry tidak valid.");
        }
        daftarLaundry.remove(index);
        Laundry.totalLaundryBerhasilDibuat = daftarLaundry.size();
    }

    public boolean hapusPelanggan(String idPelanggan) {
        return dataPelanggan.remove(idPelanggan) != null;
    }

    public List<Laundry> cariLaundry(String nama) throws DataTidakValidException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataTidakValidException("Kata kunci pencarian nama tidak boleh kosong.");
        }
        List<Laundry> hasil = new ArrayList<>();
        for (Laundry l : daftarLaundry) {
            if (l.getNamaPelanggan().equalsIgnoreCase(nama.trim())) {
                hasil.add(l);
            }
        }
        return hasil;
    }

    public String getSemuaLaundryTeks() {
        if (daftarLaundry.isEmpty()) {
            return "Belum ada data laundry yang tersimpan.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarLaundry.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarLaundry.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariLaundryLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaLaundryTeks();
        }
        String kunci = kataKunci.trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (Laundry l : daftarLaundry) {
            if (l.getNamaPelanggan().toLowerCase().contains(kunci)) {
                sb.append(nomor++).append(". ").append(l.getInfoTeks()).append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada laundry yang cocok dengan nama: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    public boolean apakahDapatDinilai(int index) {
        return getLaundryInt(index) instanceof DapatDinilai;
    }

    public void beriRatingLaundry(int index, int bintang) {
        if (bintang < RATING_MINIMAL || bintang > RATING_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Rating harus bernilai antara " + RATING_MINIMAL + " hingga " + RATING_MAKSIMAL + ".");
        }
        Laundry target = getLaundryInt(index);
        if (!(target instanceof DapatDinilai)) {
            throw new IllegalStateException(
                    "Laundry atas nama \"" + target.getNamaPelanggan() + "\" tidak dapat diberi rating.");
        }
        ((DapatDinilai) target).beriRating(bintang);
    }
        public String prosesTransaksi(String idPelanggan, int indexLaundry, LocalDate tanggal) throws IOException {
        if (idPelanggan == null || idPelanggan.isBlank() || tanggal == null) {
            throw new IllegalArgumentException("ID pelanggan dan tanggal transaksi wajib diisi.");
        }
        Pelanggan pelanggan = dataPelanggan.get(idPelanggan.trim());
        if (pelanggan == null) {
            throw new IllegalArgumentException("ID \"" + idPelanggan + "\" belum terdaftar.");
        }
        Laundry item = getLaundryInt(indexLaundry);
        return TransaksiLaundry.catatTransaksi(pelanggan, item, tanggal, fileLog);
    }

    public String getIsiLogTeks() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return "Belum ada log transaksi laundry.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner baca = new Scanner(berkasLog)) {
            while (baca.hasNextLine()) {
                sb.append(baca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membuka file log: " + e.getMessage();
        }
        return sb.length() == 0 ? "Log masih kosong." : sb.toString();
    }
    
    /**
     * Menyimpan state data outlet ke berkas biner dan menulis ringkasan log.
     *
     * @throws IOException jika terjadi kesalahan saat menulis berkas ke disk
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarLaundry);
            oos.writeObject(this.dataPelanggan);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File fileDb = new File(fileDatabase);
        if (!fileDb.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileDb))) {
            this.daftarLaundry = (ArrayList<Laundry>) ois.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) ois.readObject();
            Laundry.totalLaundryBerhasilDibuat = this.daftarLaundry.size();
        }
    }
}