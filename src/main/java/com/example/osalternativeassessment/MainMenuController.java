package com.example.osalternativeassessment;

import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;

public class MainMenuController {
    @FXML
    private void onCpuFcfsClick(ActionEvent event) throws IOException {
        showAlgorithmScreen(event, "cpu-fcfs.fxml", "CPU FCFS");
    }

    @FXML
    private void onRoundRobinClick(ActionEvent event) throws IOException {
        showAlgorithmScreen(event, "cpu-round-robin.fxml", "CPU Round Robin");
    }

    @FXML
    private void onDiskFcfsClick(ActionEvent event) throws IOException {
        showAlgorithmScreen(event, "disk-fcfs.fxml", "Disk FCFS");
    }

    @FXML
    private void onScanClick(ActionEvent event) throws IOException {
        showAlgorithmScreen(event, "disk-scan.fxml", "Disk SCAN");
    }

    @FXML
    private void onAboutClick() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Group 4");
        alert.setContentText(
                "Dale Justin Jimenez\n" +
                "Lowell Asher Leal\n" +
                "Carlos Salunga\n" +
                "Tyron Sia");
        alert.showAndWait();
    }

    @FXML
    private void onExitClick() {
        Platform.exit();
    }

    private void showAlgorithmScreen(ActionEvent event, String fxmlFile, String title) throws IOException {
        Parent page = FXMLLoader.load(MainMenuController.class.getResource(fxmlFile));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle(title);
        stage.getScene().setRoot(page);
    }
}
