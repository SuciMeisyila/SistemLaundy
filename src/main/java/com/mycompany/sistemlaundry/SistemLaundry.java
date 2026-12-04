package com.mycompany.sistemlaundry;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SistemLaundry extends Application {

    private ManajemenOutletLaundry outletUnila;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

    private static final String STYLE_LOGIN = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_LOGIN_HOVER = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_INFO = "-fx-font-size: 11px; -fx-text-fill: #666666;";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        outletUnila = new ManajemenOutletLaundry("Outlet Laundry Unila");
        outletUnila.bukaOutlet();
        outletUnila.muatDataDariFile();

        if (outletUnila.getJumlahLaundry() == 0) {
            isiDataAwal();
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = muatSceneDashboardFXML();

        primaryStage.setTitle("Sistem Laundry - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            outletUnila.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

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

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("SISTEM LAUNDRY UNILA");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle(STYLE_INFO);

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle(STYLE_LOGIN);
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 440, 340);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                if (dashboardController != null) {
                    dashboardController.initData(outletUnila, user, this::kembaliKeLogin);
                }

                primaryStage.setTitle("Sistem Laundry - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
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

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle(STYLE_INFO);
        });

        btnLogin.setOnMouseEntered(event -> btnLogin.setStyle(STYLE_LOGIN_HOVER));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(STYLE_LOGIN));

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

    private Scene muatSceneDashboardFXML() {
        try {
            URL fxmlUrl = getClass().getResource("/com/mycompany/sistemlaundry/DashboardView.fxml");
            if (fxmlUrl == null) {
                throw new IOException("File /com/mycompany/sistemlaundry/DashboardView.fxml tidak ditemukan di resources.");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            dashboardController = loader.getController();
            dashboardController.initData(outletUnila, "admin", this::kembaliKeLogin);

            return new Scene(root, 1020, 680);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Memuat FXML",
                    "Kesalahan Saat Memuat DashboardView.fxml",
                    e.getMessage()
            );
            VBox fallback = new VBox(10, new Label("Gagal memuat DashboardView.fxml: " + e.getMessage()));
            fallback.setPadding(new Insets(20));
            return new Scene(fallback, 600, 300);
        }
    }

    private void kembaliKeLogin() {
        primaryStage.setTitle("Sistem Laundry - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.setWidth(440);
        primaryStage.setHeight(370);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}