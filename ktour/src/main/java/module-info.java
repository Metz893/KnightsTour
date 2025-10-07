module com.metz {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.metz to javafx.fxml;
    exports com.metz;
}
