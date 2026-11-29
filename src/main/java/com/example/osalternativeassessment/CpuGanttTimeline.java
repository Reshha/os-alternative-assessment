package com.example.osalternativeassessment;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

final class CpuGanttTimeline {
    private CpuGanttTimeline() {
    }

    static void render(HBox container, ScrollPane scrollPane, Label timelineLabel, List<Segment> segments) {
        container.getChildren().clear();
        container.setSpacing(0);
        scrollPane.setFitToHeight(true);
        scrollPane.setFitToWidth(false);

        if (segments.isEmpty()) {
            timelineLabel.setText("Run the simulation to generate the Gantt chart.");
            return;
        }

        int totalTime = segments.get(segments.size() - 1).endTime;
        double viewportWidth = scrollPane.getViewportBounds().getWidth();
        double pixelsPerTimeUnit = viewportWidth > 0
                ? Math.max(44.0, Math.min(72.0, viewportWidth / Math.max(1, totalTime)))
                : 44.0;

        for (int i = 0; i < segments.size(); i++) {
            Segment segment = segments.get(i);
            double width = (segment.endTime - segment.startTime) * pixelsPerTimeUnit;

            Label processLabel = new Label(segment.processId);
            processLabel.getStyleClass().add("gantt-process-label");
            StackPane block = new StackPane(processLabel);
            block.setMinSize(width, 70);
            block.setPrefSize(width, 70);
            block.setMaxSize(width, 70);
            block.getStyleClass().add("gantt-block");
            if ("Idle".equals(segment.processId)) {
                block.getStyleClass().add("gantt-idle");
            } else {
                int colorIndex = Math.floorMod(segment.processId.hashCode(), 5);
                block.getStyleClass().add("gantt-color-" + colorIndex);
            }

            Label startTick = new Label(i == 0 ? Integer.toString(segment.startTime) : "");
            Label endTick = new Label(Integer.toString(segment.endTime));
            startTick.getStyleClass().add("gantt-time-label");
            endTick.getStyleClass().add("gantt-time-label");
            Region spacer = new Region();
            HBox tickRow = new HBox(startTick, spacer, endTick);
            tickRow.setAlignment(Pos.CENTER_LEFT);
            tickRow.setMinWidth(width);
            tickRow.setPrefWidth(width);
            tickRow.setMaxWidth(width);
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

            VBox segmentView = new VBox(4, block, tickRow);
            segmentView.setMinWidth(width);
            segmentView.setPrefWidth(width);
            segmentView.setMaxWidth(width);
            container.getChildren().add(segmentView);
        }

        timelineLabel.setText("Time scale: 0 - " + totalTime);
        scrollPane.setHvalue(0);
    }

    static final class Segment {
        private final String processId;
        private final int startTime;
        private final int endTime;

        Segment(String processId, int startTime, int endTime) {
            this.processId = processId;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }
}
