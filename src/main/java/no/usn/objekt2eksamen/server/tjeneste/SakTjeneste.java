package no.usn.objekt2eksamen.server.tjeneste;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.server.dao.Kategoridao;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.modell.Bruker;
import no.usn.objekt2eksamen.server.modell.Kategori;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.SøkeParams;
import no.usn.objekt2eksamen.server.modell.Status;

public class SakTjeneste {
    private Sakdao sakdao;
    private BrukerDao brukerDao;
    private Statusdao statusDao;
    private Kategoridao kategoridao;
    private Connection connection;

    public SakTjeneste (Connection connection) {
        this.connection = connection;
        this.statusDao = new Statusdao(connection);
        this.kategoridao = new Kategoridao(connection);
        this.brukerDao = new BrukerDao(connection);
        this.sakdao = new Sakdao(connection, statusDao, kategoridao);
    }
    // Metode for å hente saker, til riktig bruker
    public List<Sak> getSaker(String brukernavn) {
        Bruker bruker = brukerDao.getByUsername(brukernavn);
        if(bruker == null) {
            return new ArrayList<>();
        }

        if (bruker.getRolle().equals("LEDER")) {
            return sakdao.getAll();
        } else if (bruker.getRolle().equals("UTVIKLER")) {
           return sakdao.getAll();
           // return sakdao.getUtvikler(brukernavn); // TODO VIKTIG
        } else if (bruker.getRolle().equals("TESTER")) {
            //return sakdao.getTester(brukernavn); // TODO VIKTIG
            return sakdao.getAll(); 
        } 
        return new ArrayList<>();
    }

    // Oppretter sak
    public boolean opprettSak(Sak sak, String brukernavn) {
        Bruker bruker = brukerDao.getByUsername(brukernavn);
        if (bruker == null || !(bruker.getRolle().equals("TESTER") || bruker.getRolle().equals("LEDER")) ){
            return false;
        }
        sak.setReporter(brukernavn);
        sak.setOpprettet(LocalDateTime.now());

        Status innsendt = statusDao.get(1); // ID 1 er innsendt i databasen
        sak.setStatusId(innsendt.getStatusId());
        sak.setStatus(innsendt);
        sakdao.add(sak);
        return true;
    }

    public boolean tildelSak(int sakID, String utviklerBrukernavn, String lederBrukernavn) {
        Bruker leder = brukerDao.getByUsername(lederBrukernavn);
        if (leder == null || !(leder.getRolle().equals("LEDER"))) {
            return false;
        }
        Bruker utvikler = brukerDao.getByUsername(utviklerBrukernavn);
        if (utvikler == null || !(utvikler.getRolle().equals("UTVIKLER"))) {
            return false;
        }
        Sak sak = sakdao.get(sakID);
        if (sak == null) {
            return false;
        }

        // Kan bare gis sak hvis status er innsendt eller test mislyktes
        if (sak.getStatus().getStatusKode().equals("SUBMITTED") ||
            sak.getStatus().getStatusKode().equals("TEST_FAILED")) {
            sak.setMotaker(utviklerBrukernavn);
            sak.setOppdatert(LocalDateTime.now());
            Status tildelt = statusDao.get(2); // ID 2 er tildelt i databasen
            sak.setStatusId(tildelt.getStatusId());
            sak.setStatus(tildelt);
            sakdao.update(sak);
            return true;
        }
        return false;
    }
    public boolean oppdaterStatus (int sakID, int nyStatusId, String brukernavn, String kommentar) {
        Bruker bruker = brukerDao.getByUsername(brukernavn);
        if (bruker == null) {
            return false;
        }
        Sak sak = sakdao.get(sakID);
        if (sak == null) {
            return false;
        }
        Status nyStatus = statusDao.get(nyStatusId);
        if (nyStatus == null) {
            return false;
        }
        boolean gyldigStatus = false;
        if(bruker.getRolle().equals("UTVIKLER")) {
            gyldigStatus = utviklerOppdattering(sak, nyStatus, brukernavn, kommentar);
        } else if (bruker.getRolle().equals("TESTER")) {
            gyldigStatus = testerOppdatering(sak, nyStatus, brukernavn, kommentar);
        } else if (bruker.getRolle().equals("LEDER")) {
            gyldigStatus = lederOppdatering(sak, nyStatus, brukernavn, kommentar);
        }

        if(gyldigStatus) {
            sak.setOppdatert(LocalDateTime.now());
            sak.setStatusId(nyStatus.getStatusId());
            sak.setStatus(nyStatus);
            sakdao.update(sak);
            return true;
        }
        return false;
    }
    private boolean utviklerOppdattering(Sak sak, Status nyStatus, String brukernavn, String kommentar) {
        if(!sak.getMotaker().equals(brukernavn)) {
            return false;
        }
        if ((sak.getStatus().getStatusKode().equals("ASSIGNED") &&
        nyStatus.getStatusKode().equals("IN_PROGRESS")) ||
        (sak.getStatus().getStatusKode().equals("IN_PROGRESS") &&
        nyStatus.getStatusKode().equals("FIXED"))) {
            if (kommentar != null && !kommentar.isEmpty()) {
                sak.setUtviklerkommentar(kommentar);
            }
            return true;
        }
        return false;
    }
    private boolean testerOppdatering(Sak sak, Status nyStatus, String brukernavn, String kommentar) {
        if (!sak.getReporter().equals(brukernavn)) {
            return false;
        }
        if (sak.getStatus().getStatusKode().equals("FIXED") &&
        (nyStatus.getStatusKode().equals("RESOLVED")) ||
         nyStatus.getStatusKode().equals("TEST_FAILED")) {
            if (kommentar != null && !kommentar.isEmpty()) {
                sak.setTesterTilbakemelding(kommentar);
            }
            return true;
    }
        return false;
    }
    private boolean lederOppdatering(Sak sak, Status nyStatus, String brukernavn, String kommentar) {
        if (!brukernavn.equals("leder")) {
            return false;
        }
        if (sak.getStatus().getStatusKode().equals("RESOLVED") &&
        nyStatus.getStatusKode().equals("CLOSED")) {
            return true;
        }
        return false;
    }
    public List<Sak> søkSaker(SøkeParams søkeParams) {
        return sakdao.getMedSøkeParams(søkeParams);
    }
    
    public List<Kategori> getKategorier() {
        return kategoridao.getAll();
    }
    
    public List<Status> getStatuser() {
        return statusDao.getAll();
    }
    
    public List<String> getAllPrioriteter() {
        List<String> prioriteter = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT DISTINCT prioritet FROM saker ORDER BY prioritet")) {
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                prioriteter.add(rs.getString("prioritet"));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving priorities: " + e.getMessage());
        }
        
        return prioriteter;
    }

    // Use the existing search method instead of duplicating functionality
    public List<Sak> searchSaker(SøkeParams params) {
        // Simply delegate to the existing method
        return søkSaker(params);
    }
}
