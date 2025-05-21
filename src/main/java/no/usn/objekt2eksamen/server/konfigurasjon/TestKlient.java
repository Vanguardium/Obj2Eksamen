package no.usn.objekt2eksamen.server.konfigurasjon;

import no.usn.objekt2eksamen.server.kommunikasjon.KommandoMelding;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.SøkeParams;

import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;

public class TestKlient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private final String HOST;
    private final int PORT;


    public TestKlient() {
        this("localhost", 8000);
    }


    public TestKlient(String host, int port) {
        this.HOST = host;
        this.PORT = port;
    }


    public boolean connect() {
        try {
            System.out.println("Connecting to server at " + HOST + ":" + PORT + "...");
            socket = new Socket(HOST, PORT);

            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println("Connected successfully!");
            return true;
        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
            return false;
        }
    }


    public String sendJsonRequest(String jsonRequest) {
        try {
            System.out.println("Sending: " + jsonRequest);

            out.println(jsonRequest);

            String response = in.readLine();
            System.out.println("Received: " + response);
            return response;
        } catch (IOException e) {
            System.err.println("Error in communication: " + e.getMessage());
            return null;
        }
    }

    public void createUser(String name, int age) {

        String json = "{\"type\":\"CREATE\",\"entity\":\"user\",\"data\":{\"name\":\"" + name + "\",\"age\":" + age + "}}";
        String response = sendJsonRequest(json);

        if (response != null) {
            System.out.println("Server response: " + response);
        } else {
            System.out.println("Failed to get response from server");
        }
    }

    // Example CRUD operation - Get User
    public void getUser(int userId) {
        String json = "{\"type\":\"READ\",\"entity\":\"user\",\"id\":" + userId + "}";
        String response = sendJsonRequest(json);

        if (response != null) {
            System.out.println("Server response: " + response);
        } else {
            System.out.println("Failed to get response from server");
        }
    }

    public void hentAlleBrukere(){
        KommandoMelding melding = new KommandoMelding(KommandoMelding.Kommando.HENT_BRUKERE, 1);

        try {
            ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
            output.writeObject(melding);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendSøkeparams(){
        SøkeParams søkeParams = new SøkeParams(
                List.of(Sak.Prioritet.HØY, Sak.Prioritet.LAV),
                "tes",
                "utv",
                List.of(1, 2),
                List.of(1,2),
                LocalDateTime.parse("2025-04-20T10:43:20"),
                LocalDateTime.parse("2025-06-20T10:43:20"),
                LocalDateTime.parse("2025-04-20T10:43:20"),
                LocalDateTime.parse("2025-06-20T10:43:20")
        );
        try {
            ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream());
            output.writeObject(søkeParams);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Close the connection
    public void disconnect() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            System.out.println("Disconnected from server");
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    // Main method to run the client
    public static void main(String[] args) {
        TestKlient klient = new TestKlient();

        // Try to connect to the server
        if (klient.connect()) {
            try {
                // Send a few CRUD requests
                klient.hentAlleBrukere();

            } finally {
                // Make sure we always disconnect properly
                klient.disconnect();
            }
        }
    }
}