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
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class CPUFCFS {
    @FXML
    private TableView<ProcessRow> processTable;
    @FXML
    private TextField processIdField;
    @FXML
    private TextField arrivalTimeField;
    @FXML
    private TextField burstTimeField;
    @FXML
    private HBox ganttContainer;
    @FXML
    private Label ganttMessage;
    @FXML
    private Label summaryLabel;
    @FXML
    private ScrollPane ganttScroll;

    private final ObservableList<ProcessRow> processRows = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        processTable.setItems(processRows);
        processTable.setEditable(true);
        processTable.getColumns().setAll(
                createColumn("Process ID", ProcessRow::idProperty, ProcessRow::setId, true),
                createColumn("Arrival Time", ProcessRow::arrivalTimeProperty, ProcessRow::setArrivalTime, true),
                createColumn("Burst Time", ProcessRow::burstTimeProperty, ProcessRow::setBurstTime, true),
                createColumn("Start Time", ProcessRow::startTimeProperty, ProcessRow::setStartTime, false),
                createColumn("Completion Time", ProcessRow::completionTimeProperty, ProcessRow::setCompletionTime, false),
                createColumn("Turnaround Time", ProcessRow::turnaroundTimeProperty, ProcessRow::setTurnaroundTime, false),
                createColumn("Waiting Time", ProcessRow::waitingTimeProperty, ProcessRow::setWaitingTime, false),
                createColumn("Response Time", ProcessRow::responseTimeProperty, ProcessRow::setResponseTime, false)
        );
        ganttMessage.setText("Add processes, then press Run to generate the Gantt chart.");
        summaryLabel.setText("");
        ganttScroll.setFitToHeight(true);
    }

    private TableColumn<ProcessRow, String> createColumn(
            String title,
            Function<ProcessRow, StringProperty> property,
            BiConsumer<ProcessRow, String> setter,
            boolean editable) {
        TableColumn<ProcessRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> property.apply(cell.getValue()));
        column.setPrefWidth(130);
        if (editable) {
            column.setCellFactory(TextFieldTableCell.forTableColumn());
            column.setOnEditCommit(event -> {
                setter.accept(event.getRowValue(), event.getNewValue().trim());
                invalidateResults();
            });
        }
        return column;
    }

    @FXML
    private void onAddProcess() {
        String id = processIdField.getText().trim();
        if (id.isEmpty()) {
            showError("Enter a process ID.");
            return;
        }
        if (containsProcessId(id)) {
            showError("Process IDs must be unique.");
            return;
        }

        Integer arrivalTime = parseInteger(arrivalTimeField.getText(), "Arrival time");
        Integer burstTime = parseInteger(burstTimeField.getText(), "Burst time");
        if (arrivalTime == null || burstTime == null) {
            return;
        }
        if (arrivalTime < 0 || burstTime <= 0) {
            showError("Arrival time must be 0 or greater and burst time must be greater than 0.");
            return;
        }

        processRows.add(new ProcessRow(id, arrivalTime.toString(), burstTime.toString()));
        processIdField.setText("P" + (processRows.size() + 1));
        invalidateResults();
    }

    @FXML
    private void onRemoveSelected() {
        ProcessRow selected = processTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a process row to remove.");
            return;
        }
        processRows.remove(selected);
        invalidateResults();
    }

    @FXML
    private void onLoadSample() {
        processRows.setAll(
                new ProcessRow("P1", "0", "5"),
                new ProcessRow("P2", "1", "3"),
                new ProcessRow("P3", "2", "8"),
                new ProcessRow("P4", "20", "2"),
                new ProcessRow("P5", "21", "4"),
                new ProcessRow("P6", "22", "6"),
                new ProcessRow("P7", "24", "2"),
                new ProcessRow("P8", "28", "7"),
                new ProcessRow("P9", "30", "3"),
                new ProcessRow("P10", "32", "5")
        );
        processIdField.setText("P11");
        arrivalTimeField.setText("0");
        burstTimeField.setText("1");
        invalidateResults();
    }

    @FXML
    private void onClearAll() {
        processRows.clear();
        processIdField.setText("P1");
        arrivalTimeField.setText("0");
        burstTimeField.setText("1");
        invalidateResults();
    }

    @FXML
    private void onRun() {
        if (processRows.isEmpty()) {
            showError("Add at least one process before running the simulation.");
            return;
        }

        List<Process> processes = new ArrayList<>();
        Map<String, ProcessRow> rowsById = new HashMap<>();
        for (ProcessRow row : processRows) {
            String id = row.getId().trim();
            if (id.isEmpty() || rowsById.containsKey(id)) {
                showError("Every process must have a unique, non-empty ID.");
                return;
            }

            Integer arrivalTime = parseInteger(row.getArrivalTime(), "Arrival time for " + id);
            Integer burstTime = parseInteger(row.getBurstTime(), "Burst time for " + id);
            if (arrivalTime == null || burstTime == null) {
                return;
            }
            if (arrivalTime < 0 || burstTime <= 0) {
                showError("Arrival times must be 0 or greater and burst times must be greater than 0.");
                return;
            }

            rowsById.put(id, row);
            processes.add(new Process(id, arrivalTime, burstTime));
        }

        CPUFCFSScheduler.Result result = CPUFCFSScheduler.schedule(processes);
        for (CPUFCFSScheduler.Row resultRow : result.rows) {
            ProcessRow row = rowsById.get(resultRow.id);
            row.setStartTime(Integer.toString(resultRow.startTime));
            row.setCompletionTime(Integer.toString(resultRow.completionTime));
            row.setTurnaroundTime(Integer.toString(resultRow.turnaroundTime));
            row.setWaitingTime(Integer.toString(resultRow.waitingTime));
            row.setResponseTime(Integer.toString(resultRow.responseTime));
        }

        renderGanttChart(result.gantt);
        summaryLabel.setText(String.format(Locale.ROOT,
                "Average waiting: %.2f   Average turnaround: %.2f   Average response: %.2f   CPU utilization: %.2f%%   Throughput: %.4f",
                result.averageWaitingTime, result.averageTurnaroundTime, result.averageResponseTime,
                result.cpuUtilization, result.throughput));
    }

    @FXML
    private void onBackToMenu(ActionEvent event) throws IOException {
        Parent menu = FXMLLoader.load(CPUFCFS.class.getResource("main-menu.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setTitle("CPU and Disk Scheduling Simulator");
        stage.getScene().setRoot(menu);
    }

    private void renderGanttChart(List<CPUFCFSScheduler.Block> blocks) {
        List<CpuGanttTimeline.Segment> segments = new ArrayList<>();
        for (CPUFCFSScheduler.Block blockInfo : blocks) {
            segments.add(new CpuGanttTimeline.Segment(
                    blockInfo.label, blockInfo.start, blockInfo.end));
        }
        CpuGanttTimeline.render(ganttContainer, ganttScroll, ganttMessage, segments);
    }

    private boolean containsProcessId(String id) {
        for (ProcessRow row : processRows) {
            if (row.getId().trim().equals(id)) {
                return true;
            }
        }
        return false;
    }

    private Integer parseInteger(String value, String fieldName) {
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            showError(fieldName + " must be a whole number.");
            return null;
        }
    }

    private void invalidateResults() {
        for (ProcessRow row : processRows) {
            row.setStartTime("");
            row.setCompletionTime("");
            row.setTurnaroundTime("");
            row.setWaitingTime("");
            row.setResponseTime("");
        }
        ganttContainer.getChildren().clear();
        ganttMessage.setText("Add processes, then press Run to generate the Gantt chart.");
        summaryLabel.setText("");
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Invalid Input");
        alert.setHeaderText("Unable to continue");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static final class ProcessRow {
        private final StringProperty id = new SimpleStringProperty();
        private final StringProperty arrivalTime = new SimpleStringProperty();
        private final StringProperty burstTime = new SimpleStringProperty();
        private final StringProperty startTime = new SimpleStringProperty("");
        private final StringProperty completionTime = new SimpleStringProperty("");
        private final StringProperty turnaroundTime = new SimpleStringProperty("");
        private final StringProperty waitingTime = new SimpleStringProperty("");
        private final StringProperty responseTime = new SimpleStringProperty("");

        private ProcessRow(String id, String arrivalTime, String burstTime) {
            setId(id);
            setArrivalTime(arrivalTime);
            setBurstTime(burstTime);
        }

        private String getId() {
            return id.get();
        }

        private void setId(String value) {
            id.set(value);
        }

        private StringProperty idProperty() {
            return id;
        }

        private String getArrivalTime() {
            return arrivalTime.get();
        }

        private void setArrivalTime(String value) {
            arrivalTime.set(value);
        }

        private StringProperty arrivalTimeProperty() {
            return arrivalTime;
        }

        private String getBurstTime() {
            return burstTime.get();
        }

        private void setBurstTime(String value) {
            burstTime.set(value);
        }

        private StringProperty burstTimeProperty() {
            return burstTime;
        }

        private void setStartTime(String value) {
            startTime.set(value);
        }

        private StringProperty startTimeProperty() {
            return startTime;
        }

        private void setCompletionTime(String value) {
            completionTime.set(value);
        }

        private StringProperty completionTimeProperty() {
            return completionTime;
        }

        private void setTurnaroundTime(String value) {
            turnaroundTime.set(value);
        }

        private StringProperty turnaroundTimeProperty() {
            return turnaroundTime;
        }

        private void setWaitingTime(String value) {
            waitingTime.set(value);
        }

        private StringProperty waitingTimeProperty() {
            return waitingTime;
        }

        private void setResponseTime(String value) {
            responseTime.set(value);
        }

        private StringProperty responseTimeProperty() {
            return responseTime;
        }
    }
}
