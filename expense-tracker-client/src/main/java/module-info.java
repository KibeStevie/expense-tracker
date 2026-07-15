module org.kibelabs {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens org.kibelabs to javafx.fxml;
    opens org.kibelabs.models to javafx.base;

    exports org.kibelabs;
}