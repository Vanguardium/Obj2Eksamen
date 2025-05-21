package no.usn.objekt2eksamen.frontend;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.controller.MainController;
import no.usn.objekt2eksamen.controller.TesterController;
import no.usn.objekt2eksamen.frontend.socket.Klient;

import java.io.IOException;

public class MainApplication extends Application {
    private Klient klient;

    @Override
    public void start(Stage vindu) throws IOException {
        try {
            klient = new Klient();
            boolean connected = klient.kobleOpp();
            if (!connected) {
                throw new IOException("Failed to connect to server");
            }

            ApplicationContext.getInstance().registerService(Klient.class, klient);

            FXMLLoader mainViewLoader = new FXMLLoader(getClass().getResource(
                    "/no/usn/objekt2eksamen/frontend/view/mainapplication-view.fxml"));

            Scene scene = new Scene(mainViewLoader.load(), 1000, 700);
            vindu.setTitle("Sakshåndtering");
            vindu.setScene(scene);
            vindu.show();
            
            vindu.setOnCloseRequest(event -> cleanupResources());
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Application error: " + e.getMessage());
            Platform.exit();
        }
    }
    
    private void cleanupResources() {
        if (klient != null) {
            try {
                klient.kobleNed();
                System.out.println("Disconnected from server");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void stop() {
        cleanupResources();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
