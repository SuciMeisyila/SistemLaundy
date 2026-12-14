package com.mycompany.sistemlaundry.controller;

import com.mycompany.sistemlaundry.model.*;
import com.mycompany.sistemlaundry.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.*;

public class DashboardController {

    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";
    private static final String STYLE_CLEAR = "";
    private static final String POLA_ID_PELANGGAN = "[a-zA-Z0-9]{3,15}";
    private static final int PANJANG_MINIMAL_NAMA_LAUNDRY = 2;
    private static final int PANJANG_MINIMAL_NAMA_ANGGOTA = 3;
    private static final int JUMLAH_ITEM_SATUAN_DEFAULT = 1;
    private static final int RATING_MIN = 1;
    private static final int RATING_MAX = 5;
    private static final int DOUBLE_CLICK_COUNT = 2;

    private static final List<String> DAFTAR_STATUS = List.of(
            Laundry.STATUS_DIPROSES,
            Laundry.STATUS_SELESAI,
            Laundry.STATUS_DIAMBIL
    );
    private static final List<Integer> PILIHAN_BINTANG = List.of(1, 2, 3, 4, 5);

    private ManajemenOutletLaundry outletLaundry;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    // Header
    @FXML private Label lblJudulOutlet;
    @FXML private Label lblPetugasAktif;
    @FXML private Button btnUbahNamaOutlet;
    @FXML private Button btnSimpanData;
    @FXML private Button btnLogout;

    // Tab 1: Form Tambah Laundry
    @FXML private ToggleGroup tgJenisLaundry;
    @FXML private RadioButton rbKiloan;
    @FXML private RadioButton rbSatuan;
    @FXML private RadioButton rbDryCleaning;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfNoTelepon;
    @FXML private Label lblErrorTelepon;
    @FXML private TextField tfBeratKg;
    @FXML private Label lblErrorBerat;
    @FXML private ComboBox<String> cbStatus;
    @FXML private Label lblErrorStatus;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblDetail1;
    @FXML private TextField tfDetail1;
    @FXML private Label lblErrorDetail1;
    @FXML private Label lblDetail2;
    @FXML private TextField tfDetail2;
    @FXML private Label lblErrorDetail2;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkAntarJemput;
    @FXML private Button btnTambahLaundry;
    @FXML private Button btnResetLaundry;

    // Tab 1: Daftar Laundry
    @FXML private TextField tfCariLaundry;
    @FXML private Button btnCariNamaDialog;
    @FXML private ListView<String> lvLaundry;
    @FXML private Button btnBeriRating;
    @FXML private Button btnHapusLaundry;

    // Tab 2: Manajemen Pelanggan
    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaAnggota;
    @FXML private Label lblErrorNamaAnggota;
    @FXML private TextField tfTelpAnggota;
    @FXML private Label lblErrorTelpAnggota;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private Button btnDaftarPelanggan;
    @FXML private Button btnResetPelanggan;
    @FXML private ListView<String> lvPelanggan;

    // Tab 3: Ringkasan & Log
    @FXML private ComboBox<String> cbPilihLaundry;
    @FXML private DatePicker dpTanggalLog;
    @FXML private Button btnCatatRingkasan;
    @FXML private Button btnMuatLog;
    @FXML private TextArea taLogTransaksi;

    // Footer
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML
    public void initialize() {
        cbStatus.getItems().setAll(DAFTAR_STATUS);
        cbStatus.setValue(Laundry.STATUS_DIPROSES);
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalLog.setValue(LocalDate.now());
        handlePilihJenis(null);
    }

    public void initData(ManajemenOutletLaundry outlet, String namaPetugas, Runnable onLogout) {
        this.outletLaundry = outlet;
        this.onLogoutCallback = onLogout;
        lblJudulOutlet.setText(outletLaundry.getNamaOutlet().toUpperCase());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        bersihkanErrorDetailKhusus();
        if (rbSatuan != null && rbSatuan.isSelected()) {
            lblDetail1.setText("Jenis Barang Satuan:");
            tfDetail1.setPromptText("Contoh: Kemeja / Jas / Selimut");
            lblDetail2.setText("Harga per Item (Rp):");
            tfDetail2.setPromptText("Contoh: 15000");
        } else if (rbDryCleaning != null && rbDryCleaning.isSelected()) {
            lblDetail1.setText("Jenis Pakaian:");
            tfDetail1.setPromptText("Contoh: Jas / Gaun / Wol");
            lblDetail2.setText("Harga Layanan (Rp):");
            tfDetail2.setPromptText("Contoh: 25000");
        } else {
            lblDetail1.setText("Jenis Layanan:");
            tfDetail1.setPromptText("Contoh: Reguler / Express");
            lblDetail2.setText("Harga per Kg (Rp):");
            tfDetail2.setPromptText("Contoh: 8000");
        }
    }

    @FXML
    private void handleAksiLaundry(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber == btnTambahLaundry) {
            prosesTambahLaundry();
        } else if (sumber == btnResetLaundry) {
            resetFormLaundry();
            lblStatusBar.setText("Form laundry dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormLaundry(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahLaundry();
        }
    }

    private void prosesTambahLaundry() {
        if (!validasiInputLaundry()) {
            return;
        }
        try {
            Laundry laundryBaru = buatLaundryDariForm();
            String namaPelanggan = laundryBaru.getNamaPelanggan();
            outletLaundry.tambahLaundry(laundryBaru);

            resetFormLaundry();
            refreshSemuaTampilan();
            lblStatusBar.setText("Data laundry atas nama \"" + namaPelanggan + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Berhasil",
                    "Laundry berhasil ditambahkan ke " + outletLaundry.getNamaOutlet() + "."
            );
        } catch (NumberFormatException e) {
            setErrorField(tfBeratKg, lblErrorBerat, "Pastikan nilai angka (berat / harga) valid.");
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Berat (kg) dan kolom angka/harga harus diisi dengan format angka yang valid."
            );
        } catch (DataTidakValidException | IllegalArgumentException e) {
            setErrorField(tfNamaPelanggan, lblErrorNama, e.getMessage());
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Aturan Bisnis Dilanggar",
                    "Data Tidak Memenuhi Ketentuan",
                    e.getMessage()
            );
        }
    }

    private boolean validasiInputLaundry() {
        bersihkanErrorLaundry();
        boolean isValid = true;

        String nama = tfNamaPelanggan.getText().trim();
        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNama, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < PANJANG_MINIMAL_NAMA_LAUNDRY) {
            setErrorField(tfNamaPelanggan, lblErrorNama,
                    "Nama pelanggan minimal " + PANJANG_MINIMAL_NAMA_LAUNDRY + " karakter.");
            isValid = false;
        }

        String telepon = tfNoTelepon.getText().trim();
        if (telepon.isEmpty()) {
            setErrorField(tfNoTelepon, lblErrorTelepon, "No. telepon wajib diisi.");
            isValid = false;
        } else if (!telepon.matches(Laundry.POLA_TELEPON)) {
            setErrorField(tfNoTelepon, lblErrorTelepon, "No. telepon harus 10-13 digit angka.");
            isValid = false;
        }

        if (tfBeratKg.getText().trim().isEmpty()) {
            setErrorField(tfBeratKg, lblErrorBerat, "Berat (kg) wajib diisi.");
            isValid = false;
        }

        if (cbStatus.getValue() == null) {
            cbStatus.setStyle(STYLE_ERROR_BORDER);
            lblErrorStatus.setText("Silakan pilih status pesanan.");
            isValid = false;
        }

        LocalDate tanggalMasuk = dpTanggalMasuk.getValue();
        if (tanggalMasuk == null) {
            dpTanggalMasuk.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tanggalMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (tfDetail1.getText().trim().isEmpty()) {
            setErrorField(tfDetail1, lblErrorDetail1, "Kolom detail ini wajib diisi.");
            isValid = false;
        }

        if (tfDetail2.getText().trim().isEmpty()) {
            setErrorField(tfDetail2, lblErrorDetail2, "Kolom biaya/harga wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Gagal",
                    "Data Laundry Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan."
            );
        }
        return isValid;
    }

    private Laundry buatLaundryDariForm() throws DataTidakValidException {
        String nama = tfNamaPelanggan.getText().trim();
        String telepon = tfNoTelepon.getText().trim();
        double berat = Double.parseDouble(tfBeratKg.getText().trim());
        String status = cbStatus.getValue();
        String detail1 = tfDetail1.getText().trim();
        double nilaiHarga = Double.parseDouble(tfDetail2.getText().trim());

        Laundry laundryBaru;
        if (rbSatuan.isSelected()) {
            laundryBaru = new LaundrySatuan(
                    nama, telepon, berat, status, detail1, JUMLAH_ITEM_SATUAN_DEFAULT, nilaiHarga
            );
        } else if (rbDryCleaning.isSelected()) {
            laundryBaru = new LaundryDryCleaning(nama, telepon, berat, status, detail1, nilaiHarga);
        } else {
            laundryBaru = new LaundryKiloan(nama, telepon, berat, status, detail1, nilaiHarga);
        }

        laundryBaru.setTanggalMasuk(dpTanggalMasuk.getValue());
        laundryBaru.setCatatan(taCatatan.getText().trim());
        return laundryBaru;
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListLaundry(tfCariLaundry.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariLaundry.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarLaundry(MouseEvent event) {
        int idxList = lvLaundry.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }
        Laundry terpilih = outletLaundry.getLaundryInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == DOUBLE_CLICK_COUNT) {
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Detail Laundry",
                    terpilih.getNamaPelanggan(),
                    terpilih.getDetailLengkap()
            );
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f). Gunakan tombol di bawah untuk Rating/Hapus.",
                    terpilih.getNamaPelanggan(), event.getX(), event.getY()
            ));
        }
    }

    @FXML
    private void handleCariNamaDialog(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Laundry (Exact)",
                "Pencarian Nama Pelanggan Tepat",
                "Masukkan nama lengkap pelanggan:",
                ""
        );

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Input Kosong",
                        "Nama pencarian tidak boleh kosong."
                );
                return;
            }
            try {
                List<Laundry> ditemukan = outletLaundry.cariLaundry(namaCari);
                if (ditemukan.isEmpty()) {
                    DialogHelper.tampilkanAlert(
                            AlertType.INFORMATION,
                            "Tidak Ditemukan",
                            "Tidak ada data laundry dengan nama \"" + namaCari.trim() + "\"."
                    );
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (Laundry item : ditemukan) {
                    sb.append(item.getDetailLengkap()).append("\n\n");
                }
                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Hasil Pencarian (" + ditemukan.size() + ")",
                        namaCari.trim(),
                        sb.toString().trim()
                );
            } catch (DataTidakValidException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Pencarian Tidak Valid",
                        "Validasi Pencarian Gagal",
                        e.getMessage()
                );
            }
        });
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        int idxList = lvLaundry.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Belum Ada Pilihan",
                    "Pilih terlebih dahulu satu data laundry pada daftar sebelum memberi rating."
            );
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Laundry terpilih = outletLaundry.getLaundryInt(idxAsli);

        if (!outletLaundry.apakahDapatDinilai(idxAsli)) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Tidak Didukung",
                    "Laundry atas nama \"" + terpilih.getNamaPelanggan()
                            + "\" tidak menerapkan kontrak DapatDinilai."
            );
            return;
        }

        Optional<Integer> hasilRating = DialogHelper.tampilkanPilihan(
                "Beri Rating Layanan",
                "Ulasan untuk: " + terpilih.getNamaPelanggan(),
                "Pilih jumlah bintang (" + RATING_MIN + "-" + RATING_MAX + "):",
                RATING_MAX,
                PILIHAN_BINTANG
        );

        hasilRating.ifPresent(bintang -> {
            try {
                outletLaundry.beriRatingLaundry(idxAsli, bintang);
                lblStatusBar.setText("Rating " + bintang + "/5 diberikan untuk \""
                        + terpilih.getNamaPelanggan() + "\".");
                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Rating Tersimpan",
                        "Terima kasih! Anda memberi " + bintang + "/5 bintang untuk \""
                                + terpilih.getNamaPelanggan() + "\"."
                );
            } catch (IllegalArgumentException | IllegalStateException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Gagal Memberi Rating",
                        e.getMessage()
                );
            }
        });
    }

    @FXML
    private void handleHapusLaundry(ActionEvent event) {
        int idxList = lvLaundry.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Belum Dipilih",
                    "Pilih data laundry yang ingin dihapus dari daftar terlebih dahulu."
            );
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Laundry target = outletLaundry.getLaundryInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Laundry: " + target.getNamaPelanggan(),
                "Apakah Anda yakin ingin menghapus data laundry ini secara permanen?"
        );

        if (setuju) {
            outletLaundry.hapusLaundry(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Data laundry \"" + target.getNamaPelanggan() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Terhapus",
                    "Data laundry berhasil dihapus."
            );
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        if (event.getSource() == btnResetPelanggan) {
            resetFormPelanggan();
            lblStatusBar.setText("Form pelanggan dibersihkan.");
            return;
        }
        prosesDaftarPelanggan();
    }

    private void prosesDaftarPelanggan() {
        if (!validasiFormPelanggan()) {
            return;
        }

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaAnggota.getText().trim();
        String telp = tfTelpAnggota.getText().trim();

        try {
            outletLaundry.tambahPelanggan(new Pelanggan(id, nama, telp));
            resetFormPelanggan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ").");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Pendaftaran Sukses",
                    "Pelanggan " + nama + " berhasil didaftarkan ke sistem."
            );
        } catch (IllegalArgumentException e) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, e.getMessage());
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Pendaftaran Ditolak",
                    e.getMessage()
            );
        }
    }

    private boolean validasiFormPelanggan() {
        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim();
        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches(POLA_ID_PELANGGAN)) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan,
                    "ID pelanggan harus 3-15 karakter alfanumerik.");
            isValid = false;
        }

        String nama = tfNamaAnggota.getText().trim();
        if (nama.isEmpty()) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < PANJANG_MINIMAL_NAMA_ANGGOTA) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota,
                    "Nama minimal " + PANJANG_MINIMAL_NAMA_ANGGOTA + " karakter.");
            isValid = false;
        }

        String telp = tfTelpAnggota.getText().trim();
        if (telp.isEmpty()) {
            setErrorField(tfTelpAnggota, lblErrorTelpAnggota, "No. telepon wajib diisi.");
            isValid = false;
        } else if (!telp.matches(Laundry.POLA_TELEPON)) {
            setErrorField(tfTelpAnggota, lblErrorTelpAnggota,
                    "No. telepon harus 10-13 digit angka.");
            isValid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui ketentuan layanan laundry.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID, Nama, No. Telepon, dan persetujuan ketentuan."
            );
        }
        return isValid;
    }

    @FXML
    private void handleCatatRingkasan(ActionEvent event) {
        int idxLaundry = cbPilihLaundry.getSelectionModel().getSelectedIndex();
        LocalDate tanggal = dpTanggalLog.getValue();

        Optional<String> inputId = DialogHelper.tampilkanInputTeks(
                "ID Pelanggan Terdaftar",
                "Verifikasi Pelanggan untuk Log Transaksi",
                "Masukkan ID pelanggan yang sudah terdaftar:",
                ""
        );

        if (inputId.isEmpty()) {
            return;
        }

        String idPelanggan = inputId.get().trim();
        if (idPelanggan.isEmpty() || idxLaundry < 0 || tanggal == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Form Belum Lengkap",
                    "Lengkapi ID pelanggan, pilihan data laundry, dan tanggal catatan."
            );
            return;
        }

        try {
            String struk = outletLaundry.prosesTransaksi(idPelanggan, idxLaundry, tanggal);
            taLogTransaksi.setText(outletLaundry.getIsiLogTeks());
            lblStatusBar.setText("Transaksi dicatat untuk ID Pelanggan: " + idPelanggan);
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Struk Transaksi",
                    "Transaksi Berhasil",
                    struk
            );
        } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Transaksi Ditolak",
                    e.getMessage()
            );
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Mencatat Log",
                    "Gagal menulis log transaksi: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(outletLaundry.getIsiLogTeks());
        lblStatusBar.setText("Riwayat log transaksi berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaOutlet(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Outlet",
                "Pembaruan Identitas Sistem",
                "Masukkan nama outlet baru:",
                outletLaundry.getNamaOutlet()
        );

        hasil.ifPresent(namaBaru -> {
            try {
                outletLaundry.setNamaOutlet(namaBaru);
                lblJudulOutlet.setText(outletLaundry.getNamaOutlet().toUpperCase());
                lblStatusBar.setText("Nama outlet diubah menjadi: " + outletLaundry.getNamaOutlet());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Nama Tidak Valid",
                        e.getMessage()
                );
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            outletLaundry.simpanDataKeFile();
            lblStatusBar.setText("Data laundry berhasil disimpan ke file database.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Penyimpanan Berhasil",
                    "Seluruh data laundry dan pelanggan telah diserialisasi ke file."
            );
        } catch (IOException e) {
            lblStatusBar.setText("Gagal menyimpan data: " + e.getMessage());
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Menyimpan",
                    "Terjadi kesalahan saat menulis file database: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?"
        );

        if (setuju && onLogoutCallback != null) {
            try {
                outletLaundry.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Peringatan Simpan Data",
                        "Gagal menyimpan otomatis saat logout: " + e.getMessage()
                );
            }
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListLaundry(tfCariLaundry.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : outletLaundry.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " - " + p.getNama() + " (" + p.getNoTelepon() + ")");
        }

        cbPilihLaundry.getItems().clear();
        for (Laundry l : outletLaundry.getDaftarLaundry()) {
            cbPilihLaundry.getItems().add(l.getNamaPelanggan() + " (" + l.getStatus() + ")");
        }

        taLogTransaksi.setText(outletLaundry.getIsiLogTeks());
        lblStatistik.setText("Laundry: " + outletLaundry.getJumlahLaundry()
                + " | Pelanggan: " + outletLaundry.getJumlahPelanggan());
    }

    private void muatListLaundry(String filter) {
        lvLaundry.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<Laundry> semua = outletLaundry.getDaftarLaundry();

        for (int i = 0; i < semua.size(); i++) {
            Laundry item = semua.get(i);
            if (kunci.isEmpty() || item.getNamaPelanggan().toLowerCase().contains(kunci)) {
                lvLaundry.getItems().add((indeksTampil.size() + 1) + ". "
                        + item.getInfoTeks() + " [" + item.getStatus() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle(STYLE_ERROR_BORDER);
        labelError.setText(pesan);
    }

    private void bersihkanErrorDetailKhusus() {
        tfDetail1.setStyle(STYLE_CLEAR);
        lblErrorDetail1.setText("");
        tfDetail2.setStyle(STYLE_CLEAR);
        lblErrorDetail2.setText("");
    }

    private void bersihkanErrorLaundry() {
        tfNamaPelanggan.setStyle(STYLE_CLEAR);
        lblErrorNama.setText("");
        tfNoTelepon.setStyle(STYLE_CLEAR);
        lblErrorTelepon.setText("");
        tfBeratKg.setStyle(STYLE_CLEAR);
        lblErrorBerat.setText("");
        cbStatus.setStyle(STYLE_CLEAR);
        lblErrorStatus.setText("");
        dpTanggalMasuk.setStyle(STYLE_CLEAR);
        lblErrorTanggal.setText("");
        bersihkanErrorDetailKhusus();
    }

    private void resetFormLaundry() {
        bersihkanErrorLaundry();
        tfNamaPelanggan.clear();
        tfNoTelepon.clear();
        tfBeratKg.clear();
        cbStatus.setValue(Laundry.STATUS_DIPROSES);
        dpTanggalMasuk.setValue(LocalDate.now());
        tfDetail1.clear();
        tfDetail2.clear();
        taCatatan.clear();
        chkAntarJemput.setSelected(false);
        rbKiloan.setSelected(true);
        handlePilihJenis(null);
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle(STYLE_CLEAR);
        lblErrorIdPelanggan.setText("");
        tfNamaAnggota.setStyle(STYLE_CLEAR);
        lblErrorNamaAnggota.setText("");
        tfTelpAnggota.setStyle(STYLE_CLEAR);
        lblErrorTelpAnggota.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPelanggan.clear();
        tfNamaAnggota.clear();
        tfTelpAnggota.clear();
        chkSetujuAturan.setSelected(false);
    }
}