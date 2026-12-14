package com.mycompany.sistemlaundry.view;

import java.util.*;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

public class DialogHelper{
    public static void tampilkanAlert(AlertType tipe, String judul, String header, String pesan){
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
    
    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        tampilkanAlert(tipe, judul, null, pesan);
    }

    public static boolean tampilkanKonfirmasi(String judul, String header, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> tampilkanInputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    public static <T> Optional<T> tampilkanPilihan(String judul, String header, String label, T nilaiAwal, List<T> pilihan) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(nilaiAwal, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}