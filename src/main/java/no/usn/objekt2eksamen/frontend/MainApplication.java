package no.usn.objekt2eksamen.frontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.server.kommunikasjon.SakServer;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainApplication extends Application {
    private ExecutorService serverExecutor;
    
    @Override
    public void start(Stage vindu) throws IOException {
        // Start server automatically without prompt
        startServer();
        
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/mainapplication-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700);
        vindu.setTitle("Sakshåndtering");
        vindu.setScene(scene);
        vindu.show();
        
        vindu.setOnCloseRequest(event -> {
            if (serverExecutor != null) {
                serverExecutor.shutdown();
            }
        });
    }
    
    private void startServer() {
        serverExecutor = Executors.newSingleThreadExecutor();
        serverExecutor.submit(() -> {
            try {
                System.out.println("Starting server...");
                SakServer.main(new String[]{});
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("Failed to start server: " + e.getMessage());
            }
        });
        
        // Give the server a moment to start up
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        if (serverExecutor != null) {
            serverExecutor.shutdown();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}