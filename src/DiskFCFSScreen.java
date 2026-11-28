import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * UI screen for Disk Scheduling - FCFS.
 * It only collects input, calls DiskFCFS.schedule(...), and shows the Result.
 */
public class DiskFCFSScreen {

    // Same sample data as DiskFCFS.main(): head 50, cylinders 0..199, 20 requests.
    private static final int SAMPLE_START_HEAD = 50;
    private static final int SAMPLE_LAST_CYLINDER = 199;
    private static final int[] SAMPLE_QUEUE = {
            82, 170, 43, 140, 24, 16, 190, 75, 55, 100, 10, 35, 125, 65, 180, 5, 90, 150, 30, 110
    };

    // Same limits as DiskFCFS.
    private static final int MIN_REQUESTS = 1;
    private static final int MAX_REQUESTS = 100;
    private static final int MAX_DISK_CYLINDER = 9999;

    private static final String ROOT_STYLE = "-fx-base: #2a2c36; -fx-background-color: #1e1f26;";
    private static final String CARD = "-fx-background-color: #2a2c36; -fx-background-radius: 12;";
    private static final String BTN = "-fx-background-color: #3b82f6; -fx-text-fill: white; "
            + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String BTN_HOVER = "-fx-background-color: #2563eb; -fx-text-fill: white; "
            + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String BTN_GRAY = "-fx-background-color: #4b5563; -fx-text-fill: white; "
            + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String BTN_GRAY_HOVER = "-fx-background-color: #374151; -fx-text-fill: white; "
            + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";

    // One row of the step table.
    static class StepRow {
        final int step;
        final int from;
        final int to;
        final int distance;

        StepRow(int step, int from, int to, int distance) {
            this.step = step;
            this.from = from;
            this.to = to;
            this.distance = distance;
        }
    }

    private final Runnable onBack;

    private TextField headField;
    private TextField cylinderField;
    private TextArea requestsArea;
    private Label errorLabel;
    private Label totalLabel;
    private Label averageLabel;
    private Label sequenceLabel;
    private TableView<StepRow> table;
    private Canvas pathCanvas;

    public DiskFCFSScreen(Runnable onBack) {
        this.onBack = onBack;
    }

    public Parent build() {
        // ----- header -----
        Button back = styledButton("< Back", BTN_GRAY, BTN_GRAY_HOVER);
        back.setOnAction(e -> onBack.run());

        Label title = new Label("Disk Scheduling - FCFS");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        HBox header = new HBox(16, back, title);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 20, 8, 20));

        // ----- input panel -----
        headField = new TextField();
        headField.setPromptText("e.g. 50");

        cylinderField = new TextField();
        cylinderField.setPromptText("e.g. 199");

        requestsArea = new TextArea();
        requestsArea.setPromptText("In arrival order, separated by commas or spaces. e.g. 82, 170, 43, 140");
        requestsArea.setWrapText(true);
        requestsArea.setPrefRowCount(5);

        errorLabel = new Label();
        errorLabel.setWrapText(true);
        errorLabel.setStyle("-fx-text-fill: #f87171; -fx-font-size: 12px;");

        Button run = styledButton("Run FCFS", BTN, BTN_HOVER);
        run.setMaxWidth(Double.MAX_VALUE);
        run.setOnAction(e -> runSimulation());

        Button sample = styledButton("Load Sample Data", BTN_GRAY, BTN_GRAY_HOVER);
        sample.setMaxWidth(Double.MAX_VALUE);
        sample.setOnAction(e -> loadSample());

        Button clear = styledButton("Clear", BTN_GRAY, BTN_GRAY_HOVER);
        clear.setMaxWidth(Double.MAX_VALUE);
        clear.setOnAction(e -> clearAll());

        VBox inputs = new VBox(8,
                caption("Initial head position"), headField,
                caption("Highest cylinder number (1 - " + MAX_DISK_CYLINDER + ")"), cylinderField,
                caption("Request queue (" + MIN_REQUESTS + " - " + MAX_REQUESTS + " requests)"), requestsArea,
                errorLabel, run, sample, clear);
        inputs.setPadding(new Insets(20));
        inputs.setPrefWidth(300);
        inputs.setStyle(CARD);

        ScrollPane inputScroll = new ScrollPane(inputs);
        inputScroll.setFitToWidth(true);
        inputScroll.setPrefWidth(325);
        inputScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // ----- results -----
        totalLabel = new Label("-");
        averageLabel = new Label("-");
        HBox stats = new HBox(16, statCard("Total head movement", totalLabel),
                statCard("Average seek distance", averageLabel));

        sequenceLabel = new Label("Run the simulation to see the seek sequence.");
        sequenceLabel.setWrapText(true);
        sequenceLabel.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");
        VBox sequenceBox = new VBox(6, caption("Seek sequence"), sequenceLabel);
        sequenceBox.setPadding(new Insets(12));
        sequenceBox.setStyle(CARD);

        ScrollPane sequenceScroll = new ScrollPane(sequenceBox);
        sequenceScroll.setFitToWidth(true);
        sequenceScroll.setPrefViewportHeight(90);
        sequenceScroll.setMinHeight(90);
        sequenceScroll.setMaxHeight(90);
        sequenceScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No results yet."));
        table.getColumns().add(column("Step", r -> r.step));
        table.getColumns().add(column("From", r -> r.from));
        table.getColumns().add(column("To", r -> r.to));
        table.getColumns().add(column("Distance", r -> r.distance));

        pathCanvas = new Canvas(10, 10);
        ScrollPane pathScroll = new ScrollPane(pathCanvas);
        pathScroll.setPannable(true);
        pathScroll.setStyle("-fx-background: #2a2c36; -fx-background-color: #2a2c36;");

        Tab stepsTab = new Tab("Step Movements", table);
        Tab pathTab = new Tab("Head Path", pathScroll);
        stepsTab.setClosable(false);
        pathTab.setClosable(false);
        TabPane tabs = new TabPane(stepsTab, pathTab);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        VBox results = new VBox(12, stats, sequenceScroll, tabs);
        results.setPadding(new Insets(0, 0, 0, 16));
        HBox.setHgrow(results, Priority.ALWAYS);

        HBox body = new HBox(inputScroll, results);
        body.setPadding(new Insets(8, 20, 20, 20));

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(body);
        root.setStyle(ROOT_STYLE);
        return root;
    }

    // ---------- actions ----------

    private void runSimulation() {
        errorLabel.setText("");
        try {
            int highest = parseWholeNumber(cylinderField.getText(), "Highest cylinder number");
            if (highest < 1 || highest > MAX_DISK_CYLINDER) {
                throw new IllegalArgumentException(
                        "Highest cylinder number must be from 1 to " + MAX_DISK_CYLINDER + ".");
            }
            int head = parseWholeNumber(headField.getText(), "Initial head position");
            List<Integer> requests = parseRequests(requestsArea.getText());
            if (requests.size() < MIN_REQUESTS || requests.size() > MAX_REQUESTS) {
                throw new IllegalArgumentException(
                        "Number of requests must be from " + MIN_REQUESTS + " to " + MAX_REQUESTS + ".");
            }

            // instantiate: the UI only calls the algorithm and reads the Result.
            DiskFCFS.Result r = DiskFCFS.schedule(requests, head, highest + 1);

            showResult(r, highest);
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    private void loadSample() {
        headField.setText(String.valueOf(SAMPLE_START_HEAD));
        cylinderField.setText(String.valueOf(SAMPLE_LAST_CYLINDER));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < SAMPLE_QUEUE.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(SAMPLE_QUEUE[i]);
        }
        requestsArea.setText(sb.toString());
        runSimulation();
    }

    private void clearAll() {
        headField.clear();
        cylinderField.clear();
        requestsArea.clear();
        errorLabel.setText("");
        totalLabel.setText("-");
        averageLabel.setText("-");
        sequenceLabel.setText("Run the simulation to see the seek sequence.");
        table.getItems().clear();
        pathCanvas.setWidth(10);
        pathCanvas.setHeight(10);
    }

    // ---------- showing the result ----------

    private void showResult(DiskFCFS.Result r, int highest) {
        totalLabel.setText(String.valueOf(r.totalHeadMovement));
        averageLabel.setText(String.format("%.2f", r.averageSeekDistance));

        StringBuilder seq = new StringBuilder();
        for (int i = 0; i < r.seekSequence.size(); i++) {
            if (i > 0) {
                seq.append(" -> ");
            }
            seq.append(r.seekSequence.get(i));
        }
        sequenceLabel.setText(seq.toString());

        table.getItems().clear();
        for (int i = 0; i < r.stepMovements.size(); i++) {
            table.getItems().add(new StepRow(i + 1, r.seekSequence.get(i),
                    r.seekSequence.get(i + 1), r.stepMovements.get(i)));
        }

        drawPath(r, highest);
    }

    // Head path: cylinders run left to right, each step goes one row down.
    private void drawPath(DiskFCFS.Result r, int highest) {
        List<Integer> seq = r.seekSequence;
        double left = 50;
        double right = 40;
        double top = 40;
        double rowHeight = 24;
        double plotWidth = 560;

        double width = left + plotWidth + right;
        double height = top + (seq.size() - 1) * rowHeight + 40;
        pathCanvas.setWidth(width);
        pathCanvas.setHeight(height);

        GraphicsContext g = pathCanvas.getGraphicsContext2D();
        g.setFill(Color.web("#2a2c36"));
        g.fillRect(0, 0, width, height);
        g.setFont(Font.font(11));

        // axis labels and light grid lines
        int ticks = 5;
        for (int t = 0; t <= ticks; t++) {
            int cylinder = (int) Math.round(highest * (double) t / ticks);
            double x = left + (double) cylinder / highest * plotWidth;
            g.setStroke(Color.web("#3b3f4d"));
            g.setLineWidth(1);
            g.strokeLine(x, 28, x, height - 10);
            g.setFill(Color.web("#9ca3af"));
            g.setTextAlign(TextAlignment.CENTER);
            g.fillText(String.valueOf(cylinder), x, 18);
        }

        // path lines
        g.setStroke(Color.web("#60a5fa"));
        g.setLineWidth(2);
        for (int i = 0; i < seq.size() - 1; i++) {
            double x1 = left + (double) seq.get(i) / highest * plotWidth;
            double x2 = left + (double) seq.get(i + 1) / highest * plotWidth;
            g.strokeLine(x1, top + i * rowHeight, x2, top + (i + 1) * rowHeight);
        }

        // points, cylinder numbers, and step numbers
        for (int i = 0; i < seq.size(); i++) {
            double x = left + (double) seq.get(i) / highest * plotWidth;
            double y = top + i * rowHeight;

            g.setFill(i == 0 ? Color.web("#34d399") : Color.web("#f59e0b"));
            g.fillOval(x - 4, y - 4, 8, 8);

            g.setFill(Color.WHITE);
            if (x > left + plotWidth - 30) {
                g.setTextAlign(TextAlignment.RIGHT);
                g.fillText(String.valueOf(seq.get(i)), x - 8, y + 4);
            } else {
                g.setTextAlign(TextAlignment.LEFT);
                g.fillText(String.valueOf(seq.get(i)), x + 8, y + 4);
            }

            g.setFill(Color.web("#9ca3af"));
            g.setTextAlign(TextAlignment.RIGHT);
            g.fillText(i == 0 ? "Start" : String.valueOf(i), left - 10, y + 4);
        }
    }

    // ---------- input parsing ----------

    private int parseWholeNumber(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    private List<Integer> parseRequests(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Enter at least one request.");
        }
        List<Integer> requests = new ArrayList<>();
        for (String token : trimmed.split("[,\\s]+")) {
            try {
                requests.add(Integer.parseInt(token));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("\"" + token + "\" is not a whole number.");
            }
        }
        return requests;
    }

    // ---------- small UI helpers ----------

    private Label caption(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 12px;");
        return l;
    }

    private VBox statCard(String captionText, Label valueLabel) {
        valueLabel.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");
        VBox card = new VBox(4, caption(captionText), valueLabel);
        card.setPadding(new Insets(12, 16, 12, 16));
        card.setStyle(CARD);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private TableColumn<StepRow, Integer> column(String title, Function<StepRow, Integer> getter) {
        TableColumn<StepRow, Integer> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue())));
        c.setSortable(false);
        return c;
    }

    private Button styledButton(String text, String normal, String hover) {
        Button b = new Button(text);
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }
}
