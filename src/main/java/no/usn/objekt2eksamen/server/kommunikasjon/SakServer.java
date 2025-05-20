package no.usn.objekt2eksamen.server.kommunikasjon;

import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;

public class SakServer {
    private static final int PORT = 8000;
    
    public static void main(String[] args) {
        try {
            // Initialiserer databasen
            DbUtil.initDatabase();
            System.out.println("Database initialisert");
            
            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                System.out.println("Server startet på port:  " + PORT);
                
                while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Klient koblet til: " + socket.getInetAddress().getHostAddress());
                
                try {
                    Connection connection = DbUtil.getConnection();
                    
                    // Lager en ny tråd for hver klient
                    // og sender socketen og forbindelsen til klientbehandleren
                    Klientbehandler klientHandler = new Klientbehandler(socket, connection);
                    Thread thread = new Thread(klientHandler);
                    thread.start();
                } catch (SQLException e) {
                    System.err.println("Database koblingsfeil: " + e.getMessage());
                    socket.close();
                }
            }
            }
        } catch (SQLException e) {
            System.err.println("Database init error: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}