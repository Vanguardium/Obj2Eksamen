package no.usn.objekt2eksamen.frontend;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.server.kommunikasjon.SakServer;

import java.io.IOException;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainApplication extends Application {
    private Klient klient;
    private SakServer server;
    private ExecutorService serverExecutor;
    
    @Override
    public void start(Stage vindu) throws IOException {
        try {
            // Initialize database
            initializeDatabase();
            
            // Start the server first
            startServer();
            
            // Wait a moment for the server to initialize
            Thread.sleep(1000);
            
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
            showError("Error", "Application error: " + e.getMessage());
            Platform.exit();
        }
    }
    
    private void initializeDatabase() throws SQLException {
        // Initialize the database
        DbUtil.initDatabase();
    }
    
    private void startServer() {
        server = new SakServer();
        serverExecutor = Executors.newSingleThreadExecutor();
        
        serverExecutor.submit(() -> {
            try {
                server.start();
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("Error starting server: " + e.getMessage());
            }
        });
        
        System.out.println("Server started in background");
    }
    
    private void connectToServer() {
        try {
            // Create new Klient instance
            klient = new Klient();
            
            // Connect to server
            boolean connected = klient.kobleOpp();
            if (!connected) {
                throw new IOException("Failed to connect to server");
            }
            
            System.out.println("Connected to server successfully");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error connecting to server: " + e.getMessage());
            
            // Show error dialog but allow application to continue
            Platform.runLater(() -> 
                showError("Connection Error", 
                          "Could not connect to server: " + e.getMessage() + 
                          "\nSome features may be unavailable.")
            );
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
        
        // Stop the server if running
        if (server != null) {
            try {
                server.avslutt();
                System.out.println("Server stopped");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        // Shut down executor if running
        if (serverExecutor != null && !serverExecutor.isShutdown()) {
            serverExecutor.shutdownNow();
        }
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        cleanupResources();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}