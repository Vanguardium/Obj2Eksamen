package no.usn.objekt2eksamen.kommunikasjon;

import no.usn.objekt2eksamen.server.kommunikasjon.*;
import no.usn.objekt2eksamen.server.modell.*;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Client-side component that communicates with the server's Klientbehandler
 */
public class ServerKlient {
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 8000;
    
    private boolean isConnected = false;
    
    private static ServerKlient instance;
    
    // Singleton pattern for application-wide access
    public static synchronized ServerKlient getInstance() {
        if (instance == null) {
            instance = new ServerKlient();
        }
        return instance;
    }
    
    private ServerKlient() {
        // Private constructor for singleton pattern
    }
    
    /**
     * Establishes connection to the server
     */
    public void connectToServer() throws IOException {
        try {
            // Check if we already have an open connection
            if (socket != null && !socket.isClosed()) {
                isConnected = true;
                return; // Already connected
            }
            
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());
            isConnected = true;
            System.out.println("Database tilkoblet");
        } catch (IOException e) {
            isConnected = false;
            throw new IOException("Kunne ikke koble til serveren: " + e.getMessage(), e);
        }
    }
    
    /**
     * Returns connection status
     */
    public boolean isConnected() {
        return isConnected;
    }
    
    /**
     * Fetches list of users from server
     */
    public List<Bruker> hentBrukere() {
        if (!isConnected) {
            return new ArrayList<>();
        }
        
        try {
            // Remove debug messages
            output.writeInt(Meldingstype.HENT_BRUKERE);
            output.flush();
            
            @SuppressWarnings("unchecked")
            List<Bruker> brukere = (List<Bruker>) input.readObject();
            return brukere != null ? brukere : new ArrayList<>();
        } catch (EOFException e) {
            isConnected = false;
            return new ArrayList<>();
        } catch (ClassNotFoundException | IOException e) {
            return new ArrayList<>();
        }
    }
    
    /**
     * Selects a user on the server
     */
    public boolean velgBruker(String brukernavn) {
        if (!isConnected) {
            System.err.println("Brukeren er ikke tilkoblet til serveren");
            return false;
        }
        
        try {
            output.writeInt(Meldingstype.VELG_BRUKER);
            output.writeObject(brukernavn);
            output.flush();
            
            int response = input.readInt();
            return response == Meldingstype.SUKSESS;
        } catch (IOException e) {
            e.printStackTrace();
            isConnected = false;
            return false;
        }
    }
    
    /**
     * Fetches list of cases from server
     */
    public List<Sak> hentSaker() {
        if (!isConnected) {
            return new ArrayList<>();
        }
        
        try {
            output.writeInt(Meldingstype.HENT_SAKER);
            output.flush();
            
            int response = input.readInt();
            if (response == Meldingstype.SUKSESS) {
                @SuppressWarnings("unchecked")
                List<Sak> saker = (List<Sak>) input.readObject();
                return saker != null ? saker : new ArrayList<>();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
    
    /**
     * Gets all statuses from server
     */
    public List<Status> getStatuses() {
        if (!isConnected) {
            return new ArrayList<>();
        }
        
        try {
            output.writeInt(Meldingstype.HENT_STATUSER);
            output.flush();
            
            int responseCode = input.readInt();
            
            if (responseCode == Meldingstype.SUKSESS) {
                @SuppressWarnings("unchecked")
                List<Status> statuser = (List<Status>) input.readObject();
                return statuser != null ? statuser : new ArrayList<>();
            } else {
                return new ArrayList<>();
            }
        } catch (EOFException e) {
            isConnected = false;
            return new ArrayList<>();
        } catch (ClassNotFoundException | IOException e) {
            return new ArrayList<>();
        }
    }
    
    /**
     * Gets all categories from server
     */
    public List<Kategori> getKategorier() {
        if (!isConnected) {
            return new ArrayList<>();
        }
        
        try {
            output.writeInt(Meldingstype.HENT_KATEGORIER);
            output.flush();
            
            int responseCode = input.readInt();
            
            if (responseCode == Meldingstype.SUKSESS) {
                @SuppressWarnings("unchecked")
                List<Kategori> kategorier = (List<Kategori>) input.readObject();
                return kategorier != null ? kategorier : new ArrayList<>();
            } else {
                return new ArrayList<>();
            }
        } catch (EOFException e) {
            isConnected = false;
            return new ArrayList<>();
        } catch (ClassNotFoundException | IOException e) {
            return new ArrayList<>();
        }
    }
    
    /**
     * Gets all distinct priorities from server
     */
    public List<String> getPrioriteter() {
        if (!isConnected) {
            return new ArrayList<>();
        }
        
        try {
            output.writeInt(Meldingstype.HENT_PRIORITETER);
            output.flush();
            
            int responseCode = input.readInt();
            
            if (responseCode == Meldingstype.SUKSESS) {
                @SuppressWarnings("unchecked")
                List<String> prioriteter = (List<String>) input.readObject();
                return prioriteter != null ? prioriteter : new ArrayList<>();
            } else {
                return new ArrayList<>();
            }
        } catch (EOFException e) {
            isConnected = false;
            return new ArrayList<>();
        } catch (ClassNotFoundException | IOException e) {
            return new ArrayList<>();
        }
    }
    
    /**
     * Searches for cases with given parameters
     */
    public List<Sak> searchSaker(SøkeParams params) {
        if (!isConnected) {
            return new ArrayList<>();
        }
        
        try {
            output.writeInt(Meldingstype.SOK_SAKER);
            output.writeObject(params);
            output.flush();
            
            int responseCode = input.readInt();
            
            if (responseCode == Meldingstype.SUKSESS) {
                @SuppressWarnings("unchecked")
                List<Sak> saker = (List<Sak>) input.readObject();
                return saker != null ? saker : new ArrayList<>();
            } else {
                return new ArrayList<>();
            }
        } catch (EOFException e) {
            isConnected = false;
            return new ArrayList<>();
        } catch (ClassNotFoundException | IOException e) {
            return new ArrayList<>();
        }
    }
    
    /**
     * Closes all connections
     */
    public synchronized void close() {
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (socket != null) socket.close();
            
            input = null;
            output = null;
            socket = null;
            isConnected = false;
            
            instance = null;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}