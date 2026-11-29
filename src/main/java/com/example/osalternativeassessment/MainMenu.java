package com.example.osalternativeassessment;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainMenu extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainMenu.class.getResource("main-menu.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1100, 760);
        stage.setTitle("CPU and Disk Scheduling Simulator");
        stage.setMinWidth(960);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
        maximizeWindow(stage);
    }

    public static void maximizeWindow(Stage stage) {
        stage.setMaximized(true);
        Platform.runLater(() -> {
            if (stage.isShowing()) {
                stage.setMaximized(true);
            }
        });
    }
}
