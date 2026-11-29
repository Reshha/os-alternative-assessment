package com.example.osalternativeassessment;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class DiskFCFS {
    @FXML
    private TableView<DiskStep> resultTable;
    @FXML
    private TextField diskSizeField;
    @FXML
    private TextField initialHeadField;
    @FXML
    private TextField requestsField;
    @FXML
    private Label totalMovementLabel;
    @FXML
    private Label averageSeekLabel;
    @FXML
    private Label chartMessage;
    @FXML
    private LineChart<Number, Number> pathChart;
    @FXML
    private NumberAxis serviceStepAxis;
    @FXML
    private NumberAxis cylinderAxis;

    private final ObservableList<DiskStep> steps = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        resultTable.setItems(steps);
        resultTable.getColumns().setAll(
                createColumn("Step", DiskStep::stepProperty, 55),
                createColumn("Cylinder", DiskStep::cylinderProperty, 120),
                createColumn("Head Movement", DiskStep::movementProperty, 125),
                createColumn("Head Position", DiskStep::headPositionProperty, 115)
        );
        serviceStepAxis.setLabel("Service step (0 = initial head)");
        cylinderAxis.setLabel("Cylinder");
        pathChart.setAnimated(false);
        pathChart.setCreateSymbols(true);
        clearResults();
    }

    private TableColumn<DiskStep, String> createColumn(
            String title,
            Function<DiskStep, StringProperty> property,
            double width) {
        TableColumn<DiskStep, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> property.apply(cell.getValue()));
        column.setPrefWidth(width);
        return column;
    }

    @FXML
    private void onRun() {
        Integer diskSize = parseInteger(diskSizeField.getText(), "Disk size");
        if (diskSize == null) {
            return;
        }
        Integer initialHead = parseInteger(initialHeadField.getText(), "Initial head position");
        if (initialHead == null) {
            return;
        }
        List<Integer> requests = parseRequests(requestsField.getText());
        if (requests == null) {
            return;
        }

        DiskFCFSScheduler.Result result;
        try {
            result = DiskFCFSScheduler.schedule(requests, initialHead, diskSize);
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
            return;
        }

        steps.clear();
        for (int i = 0; i < result.seekSequence.size(); i++) {
            steps.add(new DiskStep(
                    Integer.toString(i + 1),
                    Integer.toString(result.seekSequence.get(i)),
                    Integer.toString(result.stepMovements.get(i)),
                    Integer.toString(result.path.get(i + 1))
            ));
        }

        totalMovementLabel.setText(Integer.toString(result.totalHeadMovement) + " cylinders");
        averageSeekLabel.setText(String.format(Locale.ROOT, "%.2f cylinders", result.averageSeekDistance));
        renderPath(result.path);
        chartMessage.setText("");
    }

    @FXML
    private void onLoadSample() {
        diskSizeField.setText("200");
        initialHeadField.setText("53");
        requestsField.setText("98, 183, 37, 122, 14, 124, 65, 67, 45, 99, 150, 30, 15, 190, 85, 110, 75, 160, 10, 130");
        clearResults();
    }

    @FXML
    private void onClearAll() {
        diskSizeField.clear();
        initialHeadField.clear();
        requestsField.clear();
        clearResults();
    }

    @FXML
    private void onBackToMenu(ActionEvent event) throws IOException {
        Parent menu = FXMLLoader.load(DiskFCFS.class.getResource("main-menu.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle("CPU and Disk Scheduling Simulator");
        stage.getScene().setRoot(menu);
    }

    private void renderPath(List<Integer> path) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Disk head");
        for (int step = 0; step < path.size(); step++) {
            series.getData().add(new XYChart.Data<>(step, path.get(step)));
        }
        pathChart.getData().setAll(series);
    }

    private List<Integer> parseRequests(String input) {
        String value = input.trim();
        if (value.isEmpty()) {
            showError("Enter at least one cylinder request.");
            return null;
        }

        List<Integer> requests = new ArrayList<>();
        for (String token : value.split("[,\\s]+")) {
            try {
                requests.add(Integer.valueOf(token));
            } catch (NumberFormatException exception) {
                showError("Cylinder requests must be whole numbers.");
                return null;
            }
        }
        return requests;
    }

    private Integer parseInteger(String value, String fieldName) {
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            showError(fieldName + " must be a whole number.");
            return null;
        }
    }

    private void clearResults() {
        steps.clear();
        totalMovementLabel.setText("--");
        averageSeekLabel.setText("--");
        pathChart.getData().clear();
        chartMessage.setText("Enter disk details and press Run to plot the head path.");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Invalid Input");
        alert.setHeaderText("Unable to run Disk FCFS");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static final class DiskStep {
        private final StringProperty step = new SimpleStringProperty();
        private final StringProperty cylinder = new SimpleStringProperty();
        private final StringProperty movement = new SimpleStringProperty();
        private final StringProperty headPosition = new SimpleStringProperty();

        private DiskStep(String step, String cylinder, String movement, String headPosition) {
            this.step.set(step);
            this.cylinder.set(cylinder);
            this.movement.set(movement);
            this.headPosition.set(headPosition);
        }

        private StringProperty stepProperty() {
            return step;
        }

        private StringProperty cylinderProperty() {
            return cylinder;
        }

        private StringProperty movementProperty() {
            return movement;
        }

        private StringProperty headPositionProperty() {
            return headPosition;
        }
    }
}
