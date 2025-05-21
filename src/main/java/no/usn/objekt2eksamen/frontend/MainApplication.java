package no.usn.objekt2eksamen.frontend;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.frontend.socket.Klient;

import java.io.IOException;

public class MainApplication extends Application {
    private Klient klient;
    private static Klient klientInstance;
    
    // Public static getter for the client
    public static Klient getKlient() {
        return klientInstance;
    }
    
    @Override
    public void start(Stage vindu) throws IOException {
        try {
            // Connect to server
            connectToServer();
            
            // Load UI
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(
                "/no/usn/objekt2eksamen/frontend/view/mainapplication-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1000, 700);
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
    
    private void connectToServer() {
        try {
            // Create new Klient instance (defaults to localhost:8000)
            // For production, you might want to configure this with external settings
            klient = new Klient();
            klientInstance = klient;
            
            // Connect to server
            boolean connected = klient.kobleOpp();
            if (!connected) {
                throw new IOException("Failed to connect to server");
            }
            
            System.out.println("Connected to server successfully");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error connecting to server: " + e.getMessage());
            
            // Exit application if server connection fails
            Platform.runLater(() -> {
                System.err.println("Exiting application due to server connection failure");
                Platform.exit();
            });
        }
    }
    
    private void cleanupResources() {
        // Disconnect from server if connected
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