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
import javafx.scene.control.ComboBox;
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

public class DiskSCAN {
    @FXML
    private TableView<ScanStep> resultTable;
    @FXML
    private TextField maxCylinderField;
    @FXML
    private TextField initialHeadField;
    @FXML
    private TextField requestsField;
    @FXML
    private ComboBox<String> directionBox;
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

    private final ObservableList<ScanStep> steps = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        resultTable.setItems(steps);
        resultTable.getColumns().setAll(
                createColumn("Step", ScanStep::stepProperty, 55),
                createColumn("From", ScanStep::fromProperty, 85),
                createColumn("To (seek sequence)", ScanStep::toProperty, 145),
                createColumn("Movement", ScanStep::movementProperty, 110)
        );
        directionBox.setItems(FXCollections.observableArrayList("UP", "DOWN"));
        directionBox.setValue("UP");
        serviceStepAxis.setLabel("Service step (0 = initial head)");
        cylinderAxis.setLabel("Cylinder");
        pathChart.setAnimated(false);
        pathChart.setCreateSymbols(true);
        clearResults();
    }

    private TableColumn<ScanStep, String> createColumn(
            String title,
            Function<ScanStep, StringProperty> property,
            double width) {
        TableColumn<ScanStep, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> property.apply(cell.getValue()));
        column.setPrefWidth(width);
        return column;
    }

    @FXML
    private void onRun() {
        clearResults();
        Integer maxCylinder = parseInteger(maxCylinderField.getText(), "Maximum cylinder");
        if (maxCylinder == null) {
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

        if (maxCylinder <= 0) {
            showError("Maximum cylinder must be greater than 0.");
            return;
        }
        if (initialHead < 0 || initialHead > maxCylinder) {
            showError("Initial head position must be between 0 and " + maxCylinder + ".");
            return;
        }
        for (Integer request : requests) {
            if (request < 0 || request > maxCylinder) {
                showError("Every request must be between 0 and " + maxCylinder + ".");
                return;
            }
        }
        String direction = directionBox.getValue();
        if (!"UP".equals(direction) && !"DOWN".equals(direction)) {
            showError("Choose UP or DOWN as the initial direction.");
            return;
        }

        int[] requestArray = new int[requests.size()];
        for (int i = 0; i < requests.size(); i++) {
            requestArray[i] = requests.get(i);
        }

        DiskSCANScheduler.Result result = DiskSCANScheduler.schedule(
                requestArray, initialHead, maxCylinder, direction);
        steps.clear();
        for (int i = 0; i < result.movements.size(); i++) {
            steps.add(new ScanStep(
                    Integer.toString(i + 1),
                    Integer.toString(result.sequence.get(i)),
                    Integer.toString(result.sequence.get(i + 1)),
                    Integer.toString(result.movements.get(i))
            ));
        }

        totalMovementLabel.setText(Integer.toString(result.totalMovement) + " cylinders");
        averageSeekLabel.setText(String.format(Locale.ROOT, "%.2f cylinders", result.averageSeek));
        renderPath(result.sequence);
        chartMessage.setText("");
    }

    @FXML
    private void onLoadSample() {
        maxCylinderField.setText("199");
        initialHeadField.setText("50");
        requestsField.setText("82, 170, 43, 140, 24, 16, 190, 75, 55, 100, 10, 35, 125, 65, 180, 5, 90, 150, 30, 110");
        directionBox.setValue("UP");
        clearResults();
    }

    @FXML
    private void onClearAll() {
        maxCylinderField.clear();
        initialHeadField.clear();
        requestsField.clear();
        directionBox.setValue("UP");
        clearResults();
    }

    @FXML
    private void onBackToMenu(ActionEvent event) throws IOException {
        Parent menu = FXMLLoader.load(DiskSCAN.class.getResource("main-menu.fxml"));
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
        alert.setHeaderText("Unable to run Disk SCAN");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static final class ScanStep {
        private final StringProperty step = new SimpleStringProperty();
        private final StringProperty from = new SimpleStringProperty();
        private final StringProperty to = new SimpleStringProperty();
        private final StringProperty movement = new SimpleStringProperty();

        private ScanStep(String step, String from, String to, String movement) {
            this.step.set(step);
            this.from.set(from);
            this.to.set(to);
            this.movement.set(movement);
        }

        private StringProperty stepProperty() {
            return step;
        }

        private StringProperty fromProperty() {
            return from;
        }

        private StringProperty toProperty() {
            return to;
        }

        private StringProperty movementProperty() {
            return movement;
        }
    }
}
