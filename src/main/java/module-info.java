module com.example.objekt2eksamentest {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    //requires rt;

    // opens com.example.objekt2eksamentest to javafx.fxml;
    opens com.example.objekt2eksamentest.controller to javafx.fxml;
    opens com.example.objekt2eksamentest.pages to javafx.graphics, javafx.fxml;
    
    exports com.example.objekt2eksamentest.controller;
    exports com.example.objekt2eksamentest.pages;
}