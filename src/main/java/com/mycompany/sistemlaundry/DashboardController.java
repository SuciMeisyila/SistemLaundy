package com.mycompany.sistemlaundry;

import java.util.*;
import javafx.scene.input.*;
import javafx.scene.control.*;
import javafx.fxml.FXML;
import java.time.LocalDate;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert.AlertType;

public class DashboardController {

    private ManajemenOutletLaundry outlet;
    private Runnable onLogoutCallback;

    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulOutlet;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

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

    @FXML private TextField tfCariLaundry;
    @FXML private ListView<String> lvLaundry;

    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaAnggota;
    @FXML private Label lblErrorNamaAnggota;
    @FXML private TextField tfTelpAnggota;
    @FXML private Label lblErrorTelpAnggota;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPelanggan;

    @FXML private ComboBox<String> cbPilihLaundry;
    @FXML private DatePicker dpTanggalLog;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        if (cbStatus != null) {
            cbStatus.getItems().setAll("Diproses", "Selesai", "Diambil");
            cbStatus.setValue("Diproses");
        }
        if (dpTanggalMasuk != null) {
            dpTanggalMasuk.setValue(LocalDate.now());
        }
        if (dpTanggalLog != null) {
            dpTanggalLog.setValue(LocalDate.now());
        }
        sinkronkanFieldJenis();
    }

    public void initData(ManajemenOutletLaundry outletData, String namaPetugas, Runnable onLogout) {
        this.outlet = outletData;
        this.onLogoutCallback = onLogout;

        if (lblJudulOutlet != null && outlet != null) {
            lblJudulOutlet.setText(outlet.getNamaOutlet().toUpperCase());
        }
        if (lblPetugasAktif != null) {
            lblPetugasAktif.setText("Petugas: " + namaPetugas);
        }
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        sinkronkanFieldJenis();
    }

    private void sinkronkanFieldJenis() {
        if (lblDetail1 == null || tfDetail1 == null || lblDetail2 == null || tfDetail2 == null) {
            return;
        }
        if (rbSatuan != null && rbSatuan.isSelected()) {
            lblDetail1.setText("Jenis Barang:");
            tfDetail1.setPromptText("Contoh: Bed Cover / Jas");
            lblDetail2.setText("Jumlah & Harga/Item:");
            tfDetail2.setPromptText("Contoh: 2, 15000");
        } else if (rbDryCleaning != null && rbDryCleaning.isSelected()) {
            lblDetail1.setText("Jenis Pakaian:");
            tfDetail1.setPromptText("Contoh: Gaun Pengantin");
            lblDetail2.setText("Harga Layanan (Rp):");
            tfDetail2.setPromptText("Contoh: 35000");
        } else {
            lblDetail1.setText("Jenis Layanan:");
            tfDetail1.setPromptText("Contoh: Reguler / Express");
            lblDetail2.setText("Harga per Kg (Rp):");
            tfDetail2.setPromptText("Contoh: 8000");
        }
        if (lblErrorDetail1 != null) lblErrorDetail1.setText("");
        if (tfDetail1 != null) tfDetail1.setStyle("");
        if (lblErrorDetail2 != null) lblErrorDetail2.setText("");
        if (tfDetail2 != null) tfDetail2.setStyle("");
    }

    @FXML
    private void handleAksiLaundry(ActionEvent event) {
        if (event.getSource() instanceof Button sumber) {
            if ("btnTambahLaundry".equals(sumber.getId())) {
                prosesTambahLaundry();
            } else if ("btnResetLaundry".equals(sumber.getId())) {
                resetFormLaundry();
                setStatusBar("Form laundry dibersihkan.");
            }
        }
    }

    @FXML
    private void handleKeyFormLaundry(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahLaundry();
        }
    }

    private void prosesTambahLaundry() {
        bersihkanErrorLaundry();
        boolean isValid = true;

        String nama = tfNamaPelanggan != null ? tfNamaPelanggan.getText().trim() : "";
        String telp = tfNoTelepon != null ? tfNoTelepon.getText().trim() : "";
        String teksBerat = tfBeratKg != null ? tfBeratKg.getText().trim() : "";
        String status = cbStatus != null ? cbStatus.getValue() : null;
        LocalDate tanggalMasuk = dpTanggalMasuk != null ? dpTanggalMasuk.getValue() : null;
        String detail1 = tfDetail1 != null ? tfDetail1.getText().trim() : "";
        String detail2 = tfDetail2 != null ? tfDetail2.getText().trim() : "";

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNama, "Nama pelanggan wajib diisi.");
            isValid = false;
        } else if (nama.length() < 2) {
            setErrorField(tfNamaPelanggan, lblErrorNama, "Nama pelanggan minimal 2 karakter.");
            isValid = false;
        }

        if (telp.isEmpty()) {
            setErrorField(tfNoTelepon, lblErrorTelepon, "Nomor telepon wajib diisi.");
            isValid = false;
        } else if (!telp.matches("\\d{10,13}")) {
            setErrorField(tfNoTelepon, lblErrorTelepon, "Nomor telepon harus 10-13 digit angka.");
            isValid = false;
        }

        if (teksBerat.isEmpty()) {
            setErrorField(tfBeratKg, lblErrorBerat, "Berat (kg) wajib diisi.");
            isValid = false;
        }

        if (status == null || status.isBlank()) {
            setErrorControl(cbStatus, lblErrorStatus, "Status wajib dipilih.");
            isValid = false;
        }

        if (tanggalMasuk == null) {
            setErrorControl(dpTanggalMasuk, lblErrorTanggal, "Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tanggalMasuk.isAfter(LocalDate.now())) {
            setErrorControl(dpTanggalMasuk, lblErrorTanggal, "Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (detail1.isEmpty()) {
            setErrorField(tfDetail1, lblErrorDetail1, "Kolom detail layanan wajib diisi.");
            isValid = false;
        }

        if (detail2.isEmpty()) {
            setErrorField(tfDetail2, lblErrorDetail2, "Kolom tarif/jumlah wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Gagal",
                    "Data Laundry Belum Lengkap / Tidak Valid",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan."
            );
            return;
        }

        try {
            double beratKg = Double.parseDouble(teksBerat.replace(",", "."));
            Laundry laundryBaru;

            if (rbSatuan != null && rbSatuan.isSelected()) {
                String[] bagian = detail2.split(",");
                int jumlahBarang = Integer.parseInt(bagian[0].trim());
                double hargaPerItem = (bagian.length > 1)
                        ? Double.parseDouble(bagian[1].trim().replace(",", "."))
                        : 15000.0;
                laundryBaru = new LaundrySatuan(nama, telp, beratKg, status, detail1, jumlahBarang, hargaPerItem);
            } else if (rbDryCleaning != null && rbDryCleaning.isSelected()) {
                double hargaLayanan = Double.parseDouble(detail2.replace(",", "."));
                laundryBaru = new LaundryDryCleaning(nama, telp, beratKg, status, detail1, hargaLayanan);
            } else {
                double hargaPerKg = Double.parseDouble(detail2.replace(",", "."));
                laundryBaru = new LaundryKiloan(nama, telp, beratKg, status, detail1, hargaPerKg);
            }

            outlet.tambahLaundry(laundryBaru);
            resetFormLaundry();
            refreshSemuaTampilan();

            setStatusBar("Laundry atas nama \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil", "Data Laundry Tersimpan", "Pesanan laundry berhasil ditambahkan ke " + outlet.getNamaOutlet() + "."
            );

        } catch (NumberFormatException e) {
            setErrorField(tfBeratKg, lblErrorBerat, "Pastikan berat, jumlah, dan harga berupa angka valid.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data", "NumberFormatException Terdeteksi", "Kolom numerik hanya boleh diisi angka yang valid."
            );
        } catch (DataTidakValidException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Validasi Domain Gagal", "DataTidakValidException Tertangkap", e.getMessage()
            );
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem","Gagal Menambahkan Laundry",e.getMessage()
            );
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        String kataKunci = tfCariLaundry != null ? tfCariLaundry.getText() : "";
        muatListLaundry(kataKunci);
        setStatusBar("Filter aktif: \"" + kataKunci + "\"");
    }

    @FXML
    private void handleKlikDaftarLaundry(MouseEvent event) {
        if (lvLaundry == null || outlet == null) return;
        int idxList = lvLaundry.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        Laundry terpilih = outlet.getLaundryInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Detail Laundry",
                    "Informasi Pesanan: " + terpilih.getNamaPelanggan(),
                    terpilih.getInfoTeks()
            );
        } else if (event.getButton() == MouseButton.SECONDARY) {
            setStatusBar(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol Rating/Hapus.",
                    terpilih.getNamaPelanggan(), event.getX(), event.getY()
            ));
        }
    }

    @FXML
    private void handleCariNamaDialog(ActionEvent event) {
        if (outlet == null) return;

        Optional<String> hasil = DialogHelper.tampilkanInputTeks("Cari Laundry", "Pencarian Nama Pelanggan", "Masukkan nama pelanggan:", "");

        hasil.ifPresent(namaCari -> {
            try {
                outlet.cariLaundry(namaCari);
                String ringkasan = outlet.cariLaundryLiveTeks(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Hasil Pencarian", "Kata kunci: " + namaCari.trim(), ringkasan);
            } catch (DataTidakValidException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Tidak Valid","Validasi Pencarian Gagal",e.getMessage());
            }
        });
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        try {
            if (lvLaundry == null || outlet == null) {
                throw new NullPointerException("Komponen daftar laundry belum siap.");
            }
            int idxList = lvLaundry.getSelectionModel().getSelectedIndex();
            if (idxList < 0 || idxList >= indeksTampil.size()) {
                throw new NullPointerException("Pilih terlebih dahulu satu data laundry pada daftar.");
            }

            Laundry terpilih = outlet.getLaundryInt(indeksTampil.get(idxList));
            if (!(terpilih instanceof DapatDinilai dinilai)) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung","Layanan Tidak Dapat Diberi Rating","Pesanan milik " + terpilih.getNamaPelanggan() + " tidak menerapkan fitur penilaian (DapatDinilai).");
                return;
            }

            List<Integer> pilihanBintang = List.of(1, 2, 3, 4, 5);
            Optional<Integer> hasilRating = DialogHelper.tampilkanPilihan("Beri Rating Layanan","Ulasan untuk: " + terpilih.getNamaPelanggan(),"Pilih jumlah bintang (1 - 5):",5,pilihanBintang);

            hasilRating.ifPresent(bintang -> {
                dinilai.beriRating(bintang);
                setStatusBar("Rating " + bintang + "/5 diberikan untuk " + terpilih.getNamaPelanggan() + ".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION,"Rating Tersimpan","Terima Kasih!",
                        "Rating " + bintang + "/5 bintang tercatat untuk " + terpilih.getNamaPelanggan() + ".");
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusLaundry(ActionEvent event) {
        if (lvLaundry == null || outlet == null) return;
        int idxList = lvLaundry.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih data laundry yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Laundry target = outlet.getLaundryInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi Penghapusan","Hapus Data Laundry: " + target.getNamaPelanggan(),"Apakah Anda yakin ingin menghapus data laundry ini?");

        if (setuju) {
            try {
                outlet.getDaftarLaundry().remove(idxAsli);
                Laundry.totalLaundryBerhasilDibuat = outlet.getJumlahLaundry();
                refreshSemuaTampilan();
                setStatusBar("Data laundry \"" + target.getNamaPelanggan() + "\" telah dihapus.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data laundry berhasil dihapus.");
            } catch (IndexOutOfBoundsException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Indeks", e.getMessage());
            }
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        if (event.getSource() instanceof Button sumber && "btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            return;
        }

        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfIdPelanggan != null ? tfIdPelanggan.getText().trim() : "";
        String nama = tfNamaAnggota != null ? tfNamaAnggota.getText().trim() : "";
        String telp = tfTelpAnggota != null ? tfTelpAnggota.getText().trim() : "";

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches("[A-Za-z0-9_-]{3,15}")) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID harus 3-15 karakter alfanumerik.");
            isValid = false;
        } else if (outlet != null && outlet.getPelanggan(id) != null) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID \"" + id + "\" sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (telp.isEmpty()) {
            setErrorField(tfTelpAnggota, lblErrorTelpAnggota, "Nomor telepon wajib diisi.");
            isValid = false;
        } else if (!telp.matches("\\d{10,13}")) {
            setErrorField(tfTelpAnggota, lblErrorTelpAnggota, "Nomor telepon harus 10-13 digit angka.");
            isValid = false;
        }

        if (chkSetujuAturan != null && !chkSetujuAturan.isSelected()) {
            if (lblErrorSetuju != null) {
                lblErrorSetuju.setText("Wajib menyetujui ketentuan layanan laundry.");
            }
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING,"Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID, Nama, Nomor Telepon, dan persetujuan ketentuan.");
            return;
        }

        if (outlet != null) {
            outlet.tambahPelanggan(new Pelanggan(id, nama, telp));
            resetFormPelanggan();
            refreshSemuaTampilan();
            setStatusBar("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION,"Pendaftaran Sukses",
                    "Pelanggan " + nama + " berhasil didaftarkan ke sistem.");
        }
    }

    @FXML
    private void handleCatatRingkasan(ActionEvent event) {
        if (outlet == null) return;
        int idx = cbPilihLaundry != null ? cbPilihLaundry.getSelectionModel().getSelectedIndex() : -1;
        LocalDate tgl = dpTanggalLog != null ? dpTanggalLog.getValue() : LocalDate.now();

        if (idx < 0 || idx >= outlet.getJumlahLaundry()) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Belum Dipilih",
                    "Pilih salah satu data laundry terlebih dahulu."
            );
            return;
        }

        Laundry item = outlet.getLaundryInt(idx);
        String ringkasan = "[" + tgl + "] " + item.getInfoTeks();
        if (taLogTransaksi != null) {
            taLogTransaksi.appendText(ringkasan + "\n");
        }
        setStatusBar("Ringkasan transaksi dicatat untuk " + item.getNamaPelanggan() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Catatan Ditambahkan", ringkasan);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        if (outlet != null) {
            outlet.bacaLogTransaksi();
            setStatusBar("Proses baca log_transaksi.txt dipanggil.");
        }
    }

    @FXML
    private void handleUbahNamaOutlet(ActionEvent event) {
        if (outlet == null) return;

        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Outlet",
                "Pembaruan Identitas Sistem",
                "Masukkan nama outlet baru:",
                outlet.getNamaOutlet()
        );

        hasil.ifPresent(namaBaru -> {
            String bersih = namaBaru.trim();
            if (bersih.length() < 3) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Nama Terlalu Pendek",
                        "Nama outlet minimal 3 karakter."
                );
            } else {
                setStatusBar("Nama outlet diperbarui menjadi: " + bersih);
                if (lblJudulOutlet != null) {
                    lblJudulOutlet.setText(bersih.toUpperCase());
                }
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        if (outlet != null) {
            outlet.simpanDataKeFile();
            setStatusBar("Data laundry berhasil disimpan ke data_laundry.dat.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Penyimpanan Berhasil",
                    "Seluruh data telah diserialisasi ke data_laundry.dat."
            );
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi("Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");

        if (setuju) {
            if (outlet != null) {
                outlet.simpanDataKeFile();
            }
            if (onLogoutCallback != null) {
                onLogoutCallback.run();
            }
        }
    }

    public void refreshSemuaTampilan() {
        if (outlet == null) return;

        String filter = tfCariLaundry != null ? tfCariLaundry.getText() : "";
        muatListLaundry(filter);

        if (lvPelanggan != null) {
            lvPelanggan.getItems().clear();
            for (int i = 0; i < outlet.getJumlahLaundry(); i++) {
                Laundry l = outlet.getLaundryInt(i);
                Pelanggan p = outlet.getPelanggan(l.getNoTelepon());
                if (p != null) {
                    lvPelanggan.getItems().add(p.getIdPelanggan() + " — " + p.getNama() + " (" + p.getNoTelepon() + ")");
                }
            }
        }

        if (cbPilihLaundry != null) {
            cbPilihLaundry.getItems().clear();
            for (Laundry l : outlet.getDaftarLaundry()) {
                cbPilihLaundry.getItems().add(l.getInfoTeks());
            }
        }

        if (lblStatistik != null) {
            lblStatistik.setText("Laundry: " + outlet.getJumlahLaundry() + " | Pelanggan: " + outlet.getJumlahPelanggan());
        }
    }

    private void muatListLaundry(String filter) {
        if (lvLaundry == null || outlet == null) return;
        lvLaundry.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<Laundry> semua = outlet.getDaftarLaundry();

        for (int i = 0; i < semua.size(); i++) {
            Laundry l = semua.get(i);
            if (kunci.isEmpty() || l.getNamaPelanggan().toLowerCase().contains(kunci)) {
                lvLaundry.getItems().add((indeksTampil.size() + 1) + ". " + l.getInfoTeks());
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        if (field != null) {
            field.setStyle("-fx-border-color: #dc2626;");
        }
        if (labelError != null) {
            labelError.setText(pesan);
        }
    }

    private void setErrorControl(Control control, Label labelError, String pesan) {
        if (control != null) {
            control.setStyle("-fx-border-color: #dc2626;");
        }
        if (labelError != null) {
            labelError.setText(pesan);
        }
    }

    private void bersihkanErrorLaundry() {
        if (tfNamaPelanggan != null) tfNamaPelanggan.setStyle("");
        if (lblErrorNama != null) lblErrorNama.setText("");
        if (tfNoTelepon != null) tfNoTelepon.setStyle("");
        if (lblErrorTelepon != null) lblErrorTelepon.setText("");
        if (tfBeratKg != null) tfBeratKg.setStyle("");
        if (lblErrorBerat != null) lblErrorBerat.setText("");
        if (cbStatus != null) cbStatus.setStyle("");
        if (lblErrorStatus != null) lblErrorStatus.setText("");
        if (dpTanggalMasuk != null) dpTanggalMasuk.setStyle("");
        if (lblErrorTanggal != null) lblErrorTanggal.setText("");
        if (tfDetail1 != null) tfDetail1.setStyle("");
        if (lblErrorDetail1 != null) lblErrorDetail1.setText("");
        if (tfDetail2 != null) tfDetail2.setStyle("");
        if (lblErrorDetail2 != null) lblErrorDetail2.setText("");
    }

    private void bersihkanErrorPelanggan() {
        if (tfIdPelanggan != null) tfIdPelanggan.setStyle("");
        if (lblErrorIdPelanggan != null) lblErrorIdPelanggan.setText("");
        if (tfNamaAnggota != null) tfNamaAnggota.setStyle("");
        if (lblErrorNamaAnggota != null) lblErrorNamaAnggota.setText("");
        if (tfTelpAnggota != null) tfTelpAnggota.setStyle("");
        if (lblErrorTelpAnggota != null) lblErrorTelpAnggota.setText("");
        if (lblErrorSetuju != null) lblErrorSetuju.setText("");
    }

    private void resetFormLaundry() {
        bersihkanErrorLaundry();
        if (tfNamaPelanggan != null) tfNamaPelanggan.clear();
        if (tfNoTelepon != null) tfNoTelepon.clear();
        if (tfBeratKg != null) tfBeratKg.clear();
        if (tfDetail1 != null) tfDetail1.clear();
        if (tfDetail2 != null) tfDetail2.clear();
        if (taCatatan != null) taCatatan.clear();
        if (chkAntarJemput != null) chkAntarJemput.setSelected(false);
        if (cbStatus != null) cbStatus.setValue("Diproses");
        if (dpTanggalMasuk != null) dpTanggalMasuk.setValue(LocalDate.now());
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        if (tfIdPelanggan != null) tfIdPelanggan.clear();
        if (tfNamaAnggota != null) tfNamaAnggota.clear();
        if (tfTelpAnggota != null) tfTelpAnggota.clear();
        if (chkSetujuAturan != null) chkSetujuAturan.setSelected(false);
    }

    private void setStatusBar(String pesan) {
        if (lblStatusBar != null) {
            lblStatusBar.setText(pesan);
        }
    }
}