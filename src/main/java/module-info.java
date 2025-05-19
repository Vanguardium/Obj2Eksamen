module com.example.objekt2eksamentest {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.objekt2eksamentest to javafx.fxml;
    exports com.example.objekt2eksamentest;
}