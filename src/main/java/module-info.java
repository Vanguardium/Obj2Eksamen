module com.example.objekt2eksamentest {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    //requires rt;

    // opens com.example.objekt2eksamentest to javafx.fxml;
    opens no.usn.objekt2eksamen.frontend.controller to javafx.fxml;
    opens no.usn.objekt2eksamen.frontend.pages to javafx.graphics, javafx.fxml;
    
    exports no.usn.objekt2eksamen.frontend.controller;
    exports no.usn.objekt2eksamen.frontend.pages;
}