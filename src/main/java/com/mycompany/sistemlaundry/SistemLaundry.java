package com.mycompany.sistemlaundry;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SistemLaundry extends Application {

    // Model utama dari tahap sebelumnya (tetap dipakai ulang)
    private ManajemenOutletLaundry outletUnila;

    // Referensi Stage & 2 Scene untuk perpindahan halaman
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // Komponen Dashboard yang perlu diperbarui secara dinamis
    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarLaundry;
    private TextField tfCari;

    private static final String STYLE_LOGIN = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_LOGIN_HOVER = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_TAMBAH = "-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_TAMBAH_HOVER = "-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_INFO = "-fx-font-size: 11px; -fx-text-fill: #666666;";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi objek outlet & muat data biner (Deserialization)
        outletUnila = new ManajemenOutletLaundry("Outlet Laundry Unila");
        outletUnila.bukaOutlet();
        outletUnila.muatDataDariFile();

        if (outletUnila.getJumlahLaundry() == 0) {
            isiDataAwal();
        }

        // Membangun dua Scene berbeda
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // === 1. PENGATURAN STAGE (WINDOW) ===
        primaryStage.setTitle("Sistem Laundry - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);   // Ukuran dikunci khusus saat di halaman login
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Otomatis simpan data (Serialization) ketika jendela ditutup lewat tombol [X]
        primaryStage.setOnCloseRequest(event -> {
            outletUnila.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    // Data contoh
    private void isiDataAwal() {
        try {
            outletUnila.tambahPelanggan(new Pelanggan("P001", "Andi", "081234567890"));
            outletUnila.tambahPelanggan(new Pelanggan("P002", "Budi", "082345678901"));
            outletUnila.tambahPelanggan(new Pelanggan("P003", "Citra", "083456789012"));

            outletUnila.tambahLaundry(new LaundryKiloan("Andi", "081234567890", 3.0, "Diproses", "Reguler", 7000));
            outletUnila.tambahLaundry(new LaundrySatuan("Budi", "082345678901", 0.5, "Selesai", "Jas", 1, 25000));
            outletUnila.tambahLaundry(new LaundryDryCleaning("Citra", "083456789012", 2.0, "Diproses", "Gaun Pesta", 30000));
            outletUnila.tambahLaundry(new LaundryKiloan("Dewi", "084567890123", 5.0, "Diambil", "Express", 10000));
            outletUnila.tambahLaundry(new LaundrySatuan("Eko", "085678901234", 1.0, "Diproses", "Selimut", 2, 20000));
        } catch (DataTidakValidException e) {
            System.out.println("Gagal memuat data awal: " + e.getMessage());
        }
    }

    // SCENE 1: HALAMAN LOGIN (Menggunakan VBox, GridPane, dan HBox)
    private Scene buatSceneLogin() {
        // LAYOUT 1: VBox sebagai wadah vertikal utama halaman Login
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        // CONTROL 1: Label
        Label lblJudul = new Label("SISTEM LAUNDRY UNILA");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        // LAYOUT 2: GridPane untuk menyusun form input berpasangan (Baris & Kolom)
        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        // CONTROL 2: TextField
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        // CONTROL 3: PasswordField (menyamarkan karakter)
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        // Label umpan balik status login
        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle(STYLE_INFO);

        // CONTROL 4: Button
        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle(STYLE_LOGIN);
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        // LAYOUT 3: HBox untuk menyusun tombol secara horizontal
        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 440, 340);

        //VARIASI EVENT DASAR DI SCENE LOGIN ---

        // Logika aksi login dipakai ulang oleh Button & PasswordField
        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanLaundry();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                // BERPINDAH SCENE pada Stage yang sama
                primaryStage.setTitle("Sistem Laundry - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);   // Dashboard boleh di-resize
                primaryStage.setMinWidth(900);
                primaryStage.setMinHeight(620);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle(STYLE_INFO);
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // 1. ActionEvent (klik tombol & tekan Enter pada PasswordField)
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle(STYLE_INFO);
        });

        // 2. MouseEvent (efek hover saat kursor masuk & keluar tombol)
        btnLogin.setOnMouseEntered(event -> btnLogin.setStyle(STYLE_LOGIN_HOVER));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(STYLE_LOGIN));

        // 3. KeyEvent (shortcut tombol ESC pada keyboard untuk mereset input)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    // SCENE 2: DASHBOARD UTAMA (Menggunakan BorderPane, HBox, VBox, GridPane)
    private Scene buatSceneDashboard() {
        // LAYOUT 4: BorderPane sebagai kerangka utama aplikasi desktop
        BorderPane rootDashboard = new BorderPane();

        // --- ZONA TOP: Header / Navbar (HBox) ---
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("SISTEM LAUNDRY - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        // Spacer fleksibel agar info petugas & tombol logout rata kanan
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // --- ZONA LEFT: Sidebar Ringkasan & Aksi Cepat (VBox) ---
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        lblStatistik.setWrapText(true);

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar laundry untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // --- ZONA CENTER: Form Tambah Laundry + Pencarian + Daftar (VBox) ---
        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        // Bagian A: Form Tambah Laundry (GridPane 4 kolom)
        Label lblFormHeader = new Label("Tambah Data Laundry Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridLaundry = new GridPane();
        gridLaundry.setHgap(10);
        gridLaundry.setVgap(8);

        // CONTROL 5 (Tambahan): ComboBox untuk memilih tipe laundry & status
        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Laundry Kiloan", "Laundry Satuan", "Laundry Dry Cleaning");
        cbJenis.setValue("Laundry Kiloan");
        cbJenis.setPrefWidth(200);

        ComboBox<String> cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll("Diproses", "Selesai", "Diambil");
        cbStatus.setValue("Diproses");
        cbStatus.setPrefWidth(200);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama pelanggan");
        tfNama.setPrefWidth(200);

        TextField tfTelepon = new TextField();
        tfTelepon.setPromptText("10-13 digit angka");
        tfTelepon.setPrefWidth(200);

        TextField tfBerat = new TextField();
        tfBerat.setPrefWidth(200);

        Label lblDetail = new Label();
        TextField tfDetail = new TextField();
        tfDetail.setPrefWidth(200);

        TextField tfJumlah = new TextField();
        tfJumlah.setPrefWidth(200);

        Label lblHarga = new Label();
        TextField tfHarga = new TextField();
        tfHarga.setPrefWidth(200);

        Button btnTambah = new Button("Tambah Laundry");
        btnTambah.setStyle(STYLE_TAMBAH);

        gridLaundry.add(new Label("Tipe Laundry:"), 0, 0);
        gridLaundry.add(cbJenis, 1, 0);
        gridLaundry.add(new Label("Status:"), 2, 0);
        gridLaundry.add(cbStatus, 3, 0);

        gridLaundry.add(new Label("Nama Pelanggan:"), 0, 1);
        gridLaundry.add(tfNama, 1, 1);
        gridLaundry.add(new Label("No. Telepon:"), 2, 1);
        gridLaundry.add(tfTelepon, 3, 1);

        gridLaundry.add(new Label("Berat (kg):"), 0, 2);
        gridLaundry.add(tfBerat, 1, 2);
        gridLaundry.add(lblDetail, 2, 2);
        gridLaundry.add(tfDetail, 3, 2);

        gridLaundry.add(new Label("Jumlah Barang:"), 0, 3);
        gridLaundry.add(tfJumlah, 1, 3);
        gridLaundry.add(lblHarga, 2, 3);
        gridLaundry.add(tfHarga, 3, 3);

        gridLaundry.add(btnTambah, 1, 4);

        // Bagian B: Bar Pencarian (HBox) + Daftar Laundry (TextArea)
        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama pelanggan untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Laundry:"), tfCari);

        // CONTROL 6 (Tambahan): TextArea untuk menampilkan daftar laundry
        taDaftarLaundry = new TextArea();
        taDaftarLaundry.setEditable(false);
        taDaftarLaundry.setWrapText(true);
        taDaftarLaundry.setPrefRowCount(8);
        taDaftarLaundry.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarLaundry, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridLaundry, barCari, taDaftarLaundry);
        rootDashboard.setCenter(kontenUtama);

        // --- ZONA BOTTOM: Status Bar (HBox) ---
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        //VARIASI EVENT DASAR DI SCENE DASHBOARD

        // 1. ActionEvent: Mengubah label & field aktif saat tipe laundry dipilih
        Runnable aturFormSesuaiJenis = () -> {
            String jenis = cbJenis.getValue();
            boolean kiloan = "Laundry Kiloan".equals(jenis);
            boolean satuan = "Laundry Satuan".equals(jenis);

            tfBerat.setDisable(!kiloan);
            tfJumlah.setDisable(!satuan);
            if (!kiloan) tfBerat.clear();
            if (!satuan) tfJumlah.clear();

            tfBerat.setPromptText(kiloan ? "Contoh: 3.5" : "Tidak dipakai");
            tfJumlah.setPromptText(satuan ? "Contoh: 2" : "Tidak dipakai");

            if (kiloan) {
                lblDetail.setText("Jenis Layanan:");
                tfDetail.setPromptText("Reguler / Express");
                lblHarga.setText("Harga per Kg (Rp):");
                tfHarga.setPromptText("Contoh: 7000");
            } else if (satuan) {
                lblDetail.setText("Jenis Barang:");
                tfDetail.setPromptText("Jas / Selimut / Sepatu");
                lblHarga.setText("Harga per Item (Rp):");
                tfHarga.setPromptText("Contoh: 25000");
            } else {
                lblDetail.setText("Jenis Pakaian:");
                tfDetail.setPromptText("Contoh: Gaun Pesta");
                lblHarga.setText("Harga Layanan (Rp):");
                tfHarga.setPromptText("Contoh: 30000");
            }
        };
        aturFormSesuaiJenis.run(); // inisialisasi tampilan awal
        cbJenis.setOnAction(event -> aturFormSesuaiJenis.run());

        // 2. ActionEvent: Menambahkan objek Laundry ke ManajemenOutletLaundry
        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                String telepon = tfTelepon.getText().trim();
                String status = cbStatus.getValue();
                String detail = tfDetail.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());

                Laundry baru;
                if ("Laundry Kiloan".equals(jenis)) {
                    double berat = Double.parseDouble(tfBerat.getText().trim());
                    baru = new LaundryKiloan(nama, telepon, berat, status, detail, harga);
                } else if ("Laundry Satuan".equals(jenis)) {
                    int jumlah = Integer.parseInt(tfJumlah.getText().trim());
                    baru = new LaundrySatuan(nama, telepon, 0, status, detail, jumlah, harga);
                } else {
                    baru = new LaundryDryCleaning(nama, telepon, 0.0, status, detail, harga);
                }

                outletUnila.tambahLaundry(baru);

                tfNama.clear();
                tfTelepon.clear();
                tfBerat.clear();
                tfDetail.clear();
                tfJumlah.clear();
                tfHarga.clear();
                tfCari.clear();
                perbaruiTampilanLaundry();
                lblStatusBar.setText("Sukses: Laundry atas nama \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Berat / jumlah / harga harus berupa angka!");
            } catch (DataTidakValidException e) {
                lblStatusBar.setText("Error Validasi: " + e.getMessage());
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        // 3. ActionEvent: Simpan data ke file .dat (Serialization) & Refresh
        btnSimpanFile.setOnAction(event -> {
            outletUnila.simpanDataKeFile();
            lblStatusBar.setText("Data laundry & pelanggan berhasil disimpan ke data_laundry.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanLaundry();
            lblStatusBar.setText("Daftar laundry berhasil dimuat ulang.");
        });

        // 4. ActionEvent: Logout -> Kembali ke Scene 1 (Login)
        btnLogout.setOnAction(event -> {
            outletUnila.simpanDataKeFile();
            primaryStage.setTitle("Sistem Laundry - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(440);
            primaryStage.setHeight(370);
            primaryStage.centerOnScreen();
        });

        // 5. KeyEvent: Live Search setiap kali pengguna mengetik di kolom pencarian
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarLaundry.setText(outletUnila.cariLaundryLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // 6. MouseEvent: Efek Hover pada tombol & Double-Click pada daftar laundry
        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle(STYLE_TAMBAH_HOVER);
            lblStatusBar.setText("Klik untuk menambahkan laundry baru ke outlet.");
        });
        btnTambah.setOnMouseExited(event -> btnTambah.setStyle(STYLE_TAMBAH));

        taDaftarLaundry.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanLaundry();
                lblStatusBar.setText("Double-click terdeteksi: Daftar laundry disegarkan.");
            }
        });

        return new Scene(rootDashboard, 940, 640);
    }

    private void perbaruiTampilanLaundry() {
        taDaftarLaundry.setText(outletUnila.getSemuaLaundryTeks());
        lblStatistik.setText(
                "Outlet: " + outletUnila.getNamaOutlet() + "\n"
              + "Total Laundry   : " + outletUnila.getJumlahLaundry() + "\n"
              + "Total Pelanggan : " + outletUnila.getJumlahPelanggan());
    }

    public static void main(String[] args) {
        // Memulai JavaFX Application Thread dan otomatis memanggil start()
        launch(args);
    }
}