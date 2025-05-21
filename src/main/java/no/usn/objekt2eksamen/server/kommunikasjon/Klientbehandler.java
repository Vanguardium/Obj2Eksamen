package no.usn.objekt2eksamen.server.kommunikasjon;

import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.server.dao.Kategoridao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.modell.*;
import no.usn.objekt2eksamen.server.tjeneste.BrukerTjeneste;
import no.usn.objekt2eksamen.server.tjeneste.SakTjeneste;

import java.io.*;
import java.net.Socket;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class Klientbehandler implements Runnable {
    private Socket socket;
    private Connection connection;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    
    private BrukerTjeneste brukerTjeneste;
    private SakTjeneste sakTjeneste;
    private Statusdao statusdao;
    private Kategoridao kategoridao;
    
    private String aktivBruker = null;
    
    public Klientbehandler(Socket socket, Connection connection) {
        this.socket = socket;
        this.connection = connection;
        
        // Initialiserer DAO-er og tjenester
        statusdao = new Statusdao(connection);
        kategoridao = new Kategoridao(connection);
        BrukerDao brukerDao = new BrukerDao(connection);
        brukerTjeneste = new BrukerTjeneste(brukerDao);
        sakTjeneste = new SakTjeneste(connection);
    }
    
    private void handleHentBrukere() {
        try {
            // Get all users from the database
            List<Bruker> brukere = brukerTjeneste.getAllBrukere();
            
            // Protect against null
            if (brukere == null) {
                brukere = new ArrayList<>();
            }
            
            // Send the response
            output.writeObject(brukere);
            output.flush();
        } catch (Exception e) {
            try {
                // Send an empty list instead of null to avoid serialization issues
                output.writeObject(new ArrayList<>());
                output.flush();
            } catch (IOException ioe) {
                // Silent catch
            }
        }
    }
    
    @Override
    public void run() {
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());
            
            while (true) {
                try {
                    int meldingsType = input.readInt();
                    
                    switch (meldingsType) {
                        case Meldingstype.HENT_BRUKERE:
                            handleHentBrukere();
                            break;
                            
                        case Meldingstype.VELG_BRUKER:
                            handleVelgBruker();
                            break;
                            
                        case Meldingstype.HENT_SAKER:
                            handleHentSaker();
                            break;
                            
                        case Meldingstype.OPPRETT_SAK:
                            handleOpprettSak();
                            break;
                            
                        case Meldingstype.OPPDATER_SAK_STATUS:
                            handleOppdaterSakStatus();
                            break;
                            
                        case Meldingstype.TILDEL_SAK:
                            handleTildelSak();
                            break;
                            
                        case Meldingstype.SØK_SAKER:
                            handleSokSaker();
                            break;
                            
                        // Handlers for new message types
                        case Meldingstype.HENT_STATUSER:
                            handleHentStatuser();
                            break;
                            
                        case Meldingstype.HENT_KATEGORIER:
                            handleHentKategorier();
                            break;
                            
                        case Meldingstype.HENT_PRIORITETER:
                            handleHentPrioriteter();
                            break;
                            
                        default:
                            output.writeInt(Meldingstype.FEIL);
                            output.flush();
                    }
                } catch (EOFException e) {
                    System.out.println("Server: Client disconnected: " + socket.getInetAddress());
                    break; // Break the loop if client disconnects
                } catch (Exception e) {
                    e.printStackTrace();
                    try {
                        output.writeInt(Meldingstype.FEIL);
                        output.flush();
                    } catch (IOException ioe) {
                        // If we can't send error back, connection is likely broken
                        break;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            closeConnections();
        }
    }
    
    private void handleVelgBruker() throws IOException, ClassNotFoundException {
        String brukernavn = (String) input.readObject();
        boolean valid = brukerTjeneste.validerBruker(brukernavn);
        
        if (valid) {
            aktivBruker = brukernavn;
            output.writeInt(Meldingstype.SUKSESS);
        } else {
            output.writeInt(Meldingstype.FEIL);
        }
        output.flush();
    }
    
    private void handleHentSaker() throws IOException {
        try {
            // Check if a user is selected
            if (aktivBruker == null) {
                output.writeInt(Meldingstype.FEIL);
                output.flush();
                return;
            }
            
            // Use the existing service to get saker for the active user
            List<Sak> saker = sakTjeneste.getSaker(aktivBruker);
            
            // Null check
            if (saker == null) {
                saker = new ArrayList<>();
            }
            
            // Send success status code followed by data
            output.writeInt(Meldingstype.SUKSESS);
            output.writeObject(saker);
            output.flush();
        } catch (Exception e) {
            // On error, send error status code
            output.writeInt(Meldingstype.FEIL);
            output.flush();
        }
    }
    
    private void handleOpprettSak() throws IOException, ClassNotFoundException {
        try {
            if (aktivBruker == null) {
                output.writeInt(Meldingstype.FEIL);
                output.flush();
                return;
            }
            
            Sak sak = (Sak) input.readObject();
            boolean success = sakTjeneste.opprettSak(sak, aktivBruker);
            
            output.writeInt(success ? Meldingstype.SUKSESS : Meldingstype.FEIL);
            output.flush();
        } catch (Exception e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
            System.err.println("Feil ved oppretting av sak: " + e.getMessage());
        }
    }
    
    private void handleOppdaterSakStatus() throws IOException, ClassNotFoundException {
        try {
            if (aktivBruker == null) {
                output.writeInt(Meldingstype.FEIL);
                output.flush();
                return;
            }
            
            Sak sak = (Sak) input.readObject();
            int nyStatusId = input.readInt();
            String kommentar = (String) input.readObject();
            
            boolean success = sakTjeneste.oppdaterStatus(sak.getId(), nyStatusId, aktivBruker, kommentar);
            
            output.writeInt(success ? Meldingstype.SUKSESS : Meldingstype.FEIL);
            output.flush();
        } catch (Exception e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
            System.err.println("Feil ved oppdatering av status: " + e.getMessage());
        }
    }
    
    private void handleTildelSak() throws IOException, ClassNotFoundException {
        try {
            if (aktivBruker == null) {
                output.writeInt(Meldingstype.FEIL);
                output.flush();
                return;
            }
            
            int sakId = input.readInt();
            String utvikler = (String) input.readObject();
            boolean success = sakTjeneste.tildelSak(sakId, utvikler, aktivBruker);
            output.writeInt(success ? Meldingstype.SUKSESS : Meldingstype.FEIL);
            output.flush();
        } catch (Exception e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
            System.err.println("Feil ved tildeling: " + e.getMessage());
        }
    }
    
    private void handleHentStatuser() throws IOException {
        try {
            // Change getAllStatuses() to getAll()
            List<Status> statuser = statusdao.getAll();
            
            if (statuser == null) {
                statuser = new ArrayList<>();
            }
            
            output.writeInt(Meldingstype.SUKSESS);
            output.writeObject(statuser);
            output.flush();
        } catch (Exception e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
        }
    }
    
    private void handleHentKategorier() throws IOException {
        try {
            // Fixed: Use kategoridao instead of kategoriTjeneste
            List<Kategori> kategorier = kategoridao.getAllKategorier();
            
            if (kategorier == null) {
                kategorier = new ArrayList<>();
            }
            
            output.writeInt(Meldingstype.SUKSESS);
            output.writeObject(kategorier);
            output.flush();
        } catch (Exception e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
        }
    }
    
    private void handleHentPrioriteter() throws IOException {
        try {
            List<String> prioriteter = sakTjeneste.getAllPrioriteter();
            
            if (prioriteter == null) {
                prioriteter = new ArrayList<>();
            }
            
            output.writeInt(Meldingstype.SUKSESS);
            output.writeObject(prioriteter);
            output.flush();
        } catch (Exception e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
        }
    }
    
    private void handleSokSaker() throws IOException, ClassNotFoundException {
        try {
            SøkeParams params = (SøkeParams) input.readObject();
            List<Sak> saker = sakTjeneste.searchSaker(params);
            
            if (saker == null) {
                saker = new ArrayList<>();
            }
            
            output.writeInt(Meldingstype.SUKSESS);
            output.writeObject(saker);
            output.flush();
        } catch (ClassNotFoundException | IOException e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
        }
    }
    
    private void closeConnections() {
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (socket != null) socket.close();
            // Don't close the connection here as it may be shared with other handlers
            // if (connection != null) connection.close();
        } catch (Exception e) {
            System.err.println("Error closing client connection: " + e.getMessage());
        }
    }
}