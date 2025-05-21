package no.usn.objekt2eksamen.server.tjeneste;

import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.common.modell.Bruker;

import java.util.List;

public class BrukerTjeneste {
private BrukerDao brukerDao;
        
public BrukerTjeneste(BrukerDao brukerDao) {
    this.brukerDao = brukerDao;    
}

public Bruker getBruker(String brukernavn) {
    return brukerDao.getByUsername(brukernavn);
}
public List<Bruker> getAllBrukere() {
    return brukerDao.getAll();
}
public List<Bruker> getUtviklere() {
    //TODO: implementer filtrering av utviklere
    return brukerDao.getAll();
}
public boolean validerBruker(String brukernavn) {
    return brukerDao.getByUsername(brukernavn) != null;
}
}