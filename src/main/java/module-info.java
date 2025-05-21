module com.example.objekt2eksamentest {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jdk.httpserver;
    requires jdk.compiler;
    //requires rt;

    opens no.usn.objekt2eksamen.controller to javafx.fxml;
    opens no.usn.objekt2eksamen.model to javafx.graphics, javafx.fxml;
    opens no.usn.objekt2eksamen.frontend to javafx.graphics, javafx.fxml;
    
    // Add this line to allow JavaFX to access your model classes via reflection
    opens no.usn.objekt2eksamen.common.modell to javafx.base, javafx.controls;
    
    exports no.usn.objekt2eksamen.controller;
    exports no.usn.objekt2eksamen.model;
    exports no.usn.objekt2eksamen.frontend;
}