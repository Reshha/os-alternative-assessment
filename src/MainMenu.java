import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main menu of the CPU and Disk Scheduling Simulator.
 * UI only: no algorithm logic lives in this file.
 */
public class MainMenu extends Application {

    private static final double WINDOW_WIDTH = 900;
    private static final double WINDOW_HEIGHT = 600;

    private static final String BG = "-fx-background-color: #1e1f26;";
    private static final String CARD = "-fx-background-color: #2a2c36; -fx-background-radius: 12;";
    private static final String BTN = "-fx-background-color: #3b82f6; -fx-text-fill: white; "
            + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String BTN_HOVER = "-fx-background-color: #2563eb; -fx-text-fill: white; "
            + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String BTN_GRAY = "-fx-background-color: #4b5563; -fx-text-fill: white; "
            + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String BTN_GRAY_HOVER = "-fx-background-color: #374151; -fx-text-fill: white; "
            + "-fx-font-size: 14px; -fx-background-radius: 8; -fx-cursor: hand;";

    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("CPU and Disk Scheduling Simulator");
        stage.setScene(new Scene(buildMainMenu(), WINDOW_WIDTH, WINDOW_HEIGHT));
        stage.setMinWidth(700);
        stage.setMinHeight(500);
        stage.show();
    }

    // ---------- Screen switching ----------

    private void setScreen(Parent root) {
        stage.getScene().setRoot(root);
    }

    private void showMainMenu() {
        setScreen(buildMainMenu());
    }

    private void showAbout() {
        setScreen(buildAbout());
    }

    // Each algorithm button ends up here. Right now every algorithm shows a placeholder screen.
    // When an algorithm's screen is ready, add a case for it, for example:
    //     case "Disk FCFS": setScreen(new DiskFcfsScreen(this::showMainMenu).build()); return;
    private void openAlgorithm(String group, String algorithm) {
        String key = group + " " + algorithm;
        switch (key) {
            case "Disk FCFS":
                setScreen(new DiskFCFSScreen(this::showMainMenu).build());
                return;
            default:
                setScreen(buildPlaceholder(group, algorithm));
        }
    }

    // ---------- Main menu ----------

    private Parent buildMainMenu() {
        Label title = new Label("CPU and Disk Scheduling Simulator");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitle = new Label("ICS26012 - Operating Systems  |  Choose an algorithm to simulate");
        subtitle.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");

        VBox cpuCard = buildGroupCard("CPU Scheduling", new String[]{"FCFS", "Round Robin"},
                new String[]{"FCFS (First-Come, First-Served)", "Round Robin"});
        VBox diskCard = buildGroupCard("Disk Scheduling", new String[]{"FCFS", "SCAN"},
                new String[]{"FCFS (First-Come, First-Served)", "SCAN (Elevator)"});
        HBox.setHgrow(cpuCard, Priority.ALWAYS);
        HBox.setHgrow(diskCard, Priority.ALWAYS);

        HBox groups = new HBox(24, cpuCard, diskCard);
        groups.setAlignment(Pos.CENTER);

        Button about = styledButton("About", BTN_GRAY, BTN_GRAY_HOVER);
        about.setPrefWidth(140);
        about.setOnAction(e -> showAbout());

        Button exit = styledButton("Exit", BTN_GRAY, BTN_GRAY_HOVER);
        exit.setPrefWidth(140);
        exit.setOnAction(e -> Platform.exit());

        HBox bottom = new HBox(16, about, exit);
        bottom.setAlignment(Pos.CENTER);

        VBox root = new VBox(24, title, subtitle, groups, bottom);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32));
        root.setStyle(BG);
        return root;
    }

    // ids = what the program uses to identify the algorithm, labels = what the button says
    private VBox buildGroupCard(String groupName, String[] ids, String[] labels) {
        Label header = new Label(groupName);
        header.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        VBox card = new VBox(14, header);
        card.setPadding(new Insets(24));
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle(CARD);

        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            Button b = styledButton(labels[i], BTN, BTN_HOVER);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setPrefHeight(44);
            b.setOnAction(e -> openAlgorithm(groupName.startsWith("CPU") ? "CPU" : "Disk", id));
            card.getChildren().add(b);
        }
        return card;
    }

    // ---------- About screen ----------

    private Parent buildAbout() {
        Label title = new Label("About");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label project = new Label("CPU and Disk Scheduling Simulator in Java");
        project.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        Label course = new Label("ICS26012 - Operating Systems  |  3ITF");
        course.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");

        Label group = new Label("Group 4");
        group.setStyle("-fx-text-fill: #60a5fa; -fx-font-size: 22px; -fx-font-weight: bold;");

        VBox members = new VBox(8,
                memberLabel("Jimenez, Dale Justin"),
                memberLabel("Leal, Lowell Asher"),
                memberLabel("Salunga, Carlos Miguel"),
                memberLabel("Sia, Tyron James"));
        members.setAlignment(Pos.CENTER);

        Label adviser = new Label("Presented to: Michelle C. Decamora, MIT");
        adviser.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 13px;");

        VBox card = new VBox(14, project, course, group, members, adviser);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28));
        card.setMaxWidth(520);
        card.setStyle(CARD);

        Button back = styledButton("Back to Main Menu", BTN, BTN_HOVER);
        back.setPrefWidth(200);
        back.setOnAction(e -> showMainMenu());

        VBox root = new VBox(24, title, card, back);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32));
        root.setStyle(BG);
        return root;
    }

    private Label memberLabel(String name) {
        Label l = new Label(name);
        l.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
        return l;
    }

    // ---------- Placeholder for algorithm screens not connected yet ----------

    private Parent buildPlaceholder(String group, String algorithm) {
        Label title = new Label(group + " Scheduling - " + algorithm);
        title.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");

        Label note = new Label("This screen is not connected yet.");
        note.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 15px;");

        Button back = styledButton("Back to Main Menu", BTN, BTN_HOVER);
        back.setPrefWidth(200);
        back.setOnAction(e -> showMainMenu());

        Region spacer = new Region();
        spacer.setPrefHeight(10);

        VBox root = new VBox(16, title, note, spacer, back);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32));
        root.setStyle(BG);
        return root;
    }

    // ---------- Helpers ----------

    private Button styledButton(String text, String normal, String hover) {
        Button b = new Button(text);
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
