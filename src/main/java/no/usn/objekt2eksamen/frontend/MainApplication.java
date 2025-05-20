package no.usn.objekt2eksamen.frontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
/*import javafx.scene.control.*;*/
import javafx.stage.Stage;

import java.io.IOException;

public class MainApplication extends Application {
    @Override
    public void start(Stage vindu) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/mainapplication-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700);
        vindu.setTitle("Sakshåndtering");
        vindu.setScene(scene);
        vindu.show();
    }

    public static void main(String[] args) {
        launch();
    }
}