package no.usn.objekt2eksamen.server.kommunikasjon;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SakServer {
    private ServerSocket tjenerSocket;
    private final int PORT = 8000;
    private ExecutorService trådPool;
    private boolean kjører = true;

    public SakServer() {
        this.trådPool = Executors.newFixedThreadPool(10);
    }

    public void start() {
        try {
            tjenerSocket = new ServerSocket(PORT);
            System.out.println("Tjener startet på port " + PORT);

            while (kjører) {
                Socket klientSocket = tjenerSocket.accept();
                System.out.println("Ny klient tilkoblet: " + klientSocket.getInetAddress());

                KlientHåndterer klientHåndterer = new KlientHåndterer(klientSocket);
                trådPool.submit(klientHåndterer);
            }
        } catch (IOException e) {
            System.err.println("Tjenerfeil: " + e.getMessage());
        } finally {
            avslutt();
        }
    }

    public void avslutt() {
        kjører = false;
        if (trådPool != null) {
            trådPool.shutdown();
        }
        try {
            if (tjenerSocket != null && !tjenerSocket.isClosed()) {
                tjenerSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Feil ved lukking av tjener: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SakServer server = new SakServer();
        server.start();
    }
}


//public class SakServer {
//    private static final int PORT = 8000;
//
//    public static void main(String[] args) {
//        try {
//            // Initialiserer databasen
//            //DbUtil.initDatabase(); //bruker sql i resource mappen
//            System.out.println("Database initialisert");
//
//            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
//                System.out.println("Server startet på port:  " + PORT);
//
//                while (true) {
//                Socket socket = serverSocket.accept();
//                System.out.println("Klient koblet til: " + socket.getInetAddress().getHostAddress());
//
//                try {
//                    Connection connection = DbUtil.getConnection();
//
//                    // Lager en ny tråd for hver klient
//                    // og sender socketen og forbindelsen til klientbehandleren
//                    KlientHåndterer klientHåndterer = new KlientHåndterer(socket);
//                    Thread thread = new Thread(klientHåndterer);
//                    thread.setUncaughtExceptionHandler((t, e) -> {
//                        System.err.println("Uncaught exception in thread: " + t.getName());
//                        e.printStackTrace();
//                    });
//                    thread.start();
//                } catch (SQLException e) {
//                    System.err.println("Database koblingsfeil: " + e.getMessage());
//                    socket.close();
//                }
//            }
//            }
//        } catch (IOException e) {
//            System.err.println("IOException: " + e.getMessage());
//        } catch (Exception e) {
//            System.err.println("Server error: " + e.getMessage());
//        }
//    }
//}