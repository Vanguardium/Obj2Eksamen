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
    
    @Override
    public void run() {
        try {
            // Lager strømmer for kommunikasjon
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());
            
            while (true) {
                // Leser meldingstype fra klienten
                int meldingsType = (int) input.readObject();
                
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
                        
                    case Meldingstype.HENT_STATUSER:
                        handleHentStatuser();
                        break;
                        
                    case Meldingstype.HENT_KATEGORIER:
                        handleHentKategorier();
                        break;
                        
                    default:
                        output.writeInt(Meldingstype.FEIL);
                        output.flush();
                }
            }
        } catch (EOFException e) {
            System.out.println("Klient frakoblet: " + socket.getInetAddress());
        } catch (IOException | ClassNotFoundException e) {
        } finally {
            closeConnections();
        }
    }
    
    private void handleHentBrukere() throws IOException {
        try {
            List<Bruker> brukere = brukerTjeneste.getAllBrukere();
            output.writeObject(brukere);
            output.flush();
        } catch (Exception e) {
            output.writeObject(null);
            output.flush();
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
            if (aktivBruker == null) {
                output.writeInt(Meldingstype.FEIL);
                output.flush();
                return;
            }
            
            List<Sak> saker = sakTjeneste.getSaker(aktivBruker);
            output.writeInt(Meldingstype.SUKSESS);
            output.writeObject(saker);
            output.flush();
        } catch (Exception e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
            System.err.println("Feil ved henting av sak: " + e.getMessage());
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
    
    private void handleSokSaker() throws IOException, ClassNotFoundException {
        try {
            if (aktivBruker == null) {
                output.writeInt(Meldingstype.FEIL);
                output.flush();
                return;
            }
            
            SøkeParams params = (SøkeParams) input.readObject();
            
            List<Sak> results = sakTjeneste.søkSaker(params);
            
            output.writeInt(Meldingstype.SUKSESS);
            output.writeObject(results);
            output.flush();
        } catch (Exception e) {
            output.writeInt(Meldingstype.FEIL);
            output.flush();
            System.err.println("Feil ved søking: " + e.getMessage());
        }
    }
    
    private void handleHentStatuser() throws IOException {
        try {
            List<Status> statuser = statusdao.getAll();
            output.writeObject(statuser);
            output.flush();
        } catch (Exception e) {
            output.writeObject(null);
            output.flush();
            System.err.println("Feil ved henting av statuser: " + e.getMessage());
        }
    }
    
    private void handleHentKategorier() throws IOException {
        try {
            List<Kategori> kategorier = kategoridao.getAll();
            output.writeObject(kategorier);
            output.flush();
        } catch (Exception e) {
            output.writeObject(null);
            output.flush();
            System.err.println("Feil ved henting av kategori: " + e.getMessage());
        }
    }
    
    private void closeConnections() {
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (socket != null) socket.close();
            if (connection != null) connection.close();
        } catch (Exception e) {
            System.err.println("Feil stenge connection: " + e.getMessage());
        }
    }
}