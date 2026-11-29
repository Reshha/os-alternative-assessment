module com.example.osalternativeassessment {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens com.example.osalternativeassessment to javafx.fxml;
    exports com.example.osalternativeassessment;
}