module com.week.week13 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;


    opens com.week.week13 to javafx.fxml;
    exports com.week.week13;
}