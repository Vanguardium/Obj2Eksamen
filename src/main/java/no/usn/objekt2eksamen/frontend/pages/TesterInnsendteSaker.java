package no.usn.objekt2eksamen.frontend.pages;


import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.layout.*;
/*import javafx.scene.control.*;*/
import javafx.stage.*;



public class TesterInnsendteSaker extends Application{
@Override
public void start(Stage vindu) throws Exception {
    Pane panel = new BorderPane();

    Scene scene = new Scene(panel, 800, 500);
    vindu.setTitle("Sakshåndtering - Tester - Mine innsendte saker");
    vindu.setScene(scene);
    vindu.show();
}
    

    public static void main(String[] args) {
        launch(args);
    }

    
}
