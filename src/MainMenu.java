import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MainMenu extends Application {
    @Override
    public void start(Stage stage) {
        stage.setTitle("CPU and Disk Scheduling Simulator");
        stage.setScene(new Scene(new Label("JavaFX works"), 400, 200));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
