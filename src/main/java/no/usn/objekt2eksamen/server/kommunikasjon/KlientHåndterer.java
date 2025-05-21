package no.usn.objekt2eksamen.server.kommunikasjon;



import no.usn.objekt2eksamen.common.kommunikasjon.KommandoMelding;
import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.server.dao.Kategoridao;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.common.modell.Bruker;
import no.usn.objekt2eksamen.common.modell.Sak;
import no.usn.objekt2eksamen.common.modell.SøkeParams;

import java.io.*;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

class KlientHåndterer implements Runnable {
    private Socket klientSocket;
    private ObjectOutputStream ut;
    private ObjectInputStream inn;

    private BrukerDao brukerDao;
    private Sakdao sakDao;
    private Kategoridao kategoriDao;
    private Statusdao statusDao;

    public KlientHåndterer(Socket socket) {
        this.klientSocket = socket;
        try {
            // Viktig: Opprett output stream først!
            this.ut = new ObjectOutputStream(klientSocket.getOutputStream());
            this.inn = new ObjectInputStream(klientSocket.getInputStream());
        } catch (IOException e) {
            System.err.println("Feil ved opprettelse av strømmer: " + e.getMessage());
        }
        try {
            Connection connection = DbUtil.getConnection();
            this.brukerDao = new BrukerDao(connection);
            this.kategoriDao = new Kategoridao(connection);
            this.statusDao = new Statusdao(connection);
            this.sakDao = new Sakdao(connection, statusDao, kategoriDao);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        try {
            Object inndata;
            while ((inndata = inn.readObject()) != null) {
                if (inndata instanceof KommandoMelding) {
                    KommandoMelding melding = (KommandoMelding) inndata;
                    System.out.println("Mottatt kommando: " + melding.getKommando());

                    behandleKommando(melding);
                } else {
                    sendFeil("Ukjent meldingsformat");
                }
            }
        } catch (EOFException e) {
            System.out.println("Klient frakoblet");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Feil ved håndtering av klient: " + e.getMessage());
        } finally {
            lukkRessurser();
        }
    }

    private void behandleKommando(KommandoMelding melding) throws IOException {
        switch (melding.getKommando()) {
            case HENT_BRUKERE: {
                List<Bruker> alleBrukere = brukerDao.getAll();
                sendSvar(KommandoMelding.Kommando.SUKSESS, (Serializable) alleBrukere);
                break;
            }
            
            case HENT_BRUKER: {
                String brukernavn = melding.getPayloadAs(String.class);
                Bruker bruker = brukerDao.getByUsername(brukernavn);
                if (bruker != null) {
                    sendSvar(KommandoMelding.Kommando.SUKSESS, bruker);
                } else {
                    sendFeil("Fant ikke bruker med brukernavn: " + brukernavn);
                }
                break;
            }

            case OPPRETT_SAK: {
                Sak sak = melding.getPayloadAs(Sak.class);
                int sakId = sakDao.add(sak);
                sendSvar(KommandoMelding.Kommando.SUKSESS, sakDao.get(sakId));
                break;
            }
            
            case HENT_SAK: {
                Integer sakId = melding.getPayloadAs(Integer.class);
                Sak sak = sakDao.get(sakId);
                if (sak != null) {
                    sendSvar(KommandoMelding.Kommando.SUKSESS, sak);
                } else {
                    sendFeil("Fant ikke sak med ID: " + sakId);
                }
                break;
            }
            
            case HENT_ALLE_SAKER: {
                List<Sak> alleSaker = sakDao.getAll();
                sendSvar(KommandoMelding.Kommando.SUKSESS, (Serializable) alleSaker);
                break;
            }
            
            case SØK_SAKER: {
                SøkeParams søkeParams = melding.getPayloadAs(SøkeParams.class);
                List<Sak> søkeResultater = sakDao.getMedSøkeParams(søkeParams);
                sendSvar(KommandoMelding.Kommando.SUKSESS, (Serializable) søkeResultater);
                break;
            }
            
            case OPPDATER_SAK: {
                Sak sak = melding.getPayloadAs(Sak.class);
                sakDao.update(sak);
                sendSvar(KommandoMelding.Kommando.SUKSESS, true);
                break;
            }
            
            case OPPDATER_UTVIKLER_KOMMENTAR: {
                Object[] params = (Object[]) melding.getPayload();
                int sakId = (Integer) params[0];
                String utviklerkommentar = (String) params[1];
                sakDao.updateUtviklerkommentar(sakId, utviklerkommentar);
                sendSvar(KommandoMelding.Kommando.SUKSESS, true);
                break;
            }
            
            case OPPDATER_TESTER_TILBAKEMELDING: {
                Object[] params = (Object[]) melding.getPayload();
                int sakId = (Integer) params[0];
                String testerTilbakemelding = (String) params[1];
                sakDao.updateTesterTilbakemelding(sakId, testerTilbakemelding);
                sendSvar(KommandoMelding.Kommando.SUKSESS, true);
                break;
            }
            
            case OPPDATER_STATUS: {
                Object[] params = (Object[]) melding.getPayload();
                int sakId = (Integer) params[0];
                int statusId = (Integer) params[1];
                sakDao.updateStatusId(sakId, statusId);
                sendSvar(KommandoMelding.Kommando.SUKSESS, true);
                break;
            }
            
            case OPPDATER_MOTTAKER: {
                Object[] params = (Object[]) melding.getPayload();
                int sakId = (Integer) params[0];
                String mottaker = (String) params[1];
                sakDao.updateMottaker(sakId, mottaker);
                sendSvar(KommandoMelding.Kommando.SUKSESS, true);
                break;
            }
            
            case OPPDATER_REPORTER: {
                Object[] params = (Object[]) melding.getPayload();
                int sakId = (Integer) params[0];
                String reporter = (String) params[1];
                sakDao.updateRepporter(sakId, reporter);
                sendSvar(KommandoMelding.Kommando.SUKSESS, true);
                break;
            }
            
            case TILDEL_SAK_TIL_UTVIKLER: {
                Object[] params = (Object[]) melding.getPayload();
                int sakId = (Integer) params[0];
                String utvikler = (String) params[1];
                sakDao.tildelSakTilUtvikler(sakId, utvikler);
                sendSvar(KommandoMelding.Kommando.SUKSESS, true);
                break;
            }
            
            case HENT_ALLE_KATEGORIER: {
                sendSvar(KommandoMelding.Kommando.SUKSESS, (Serializable) kategoriDao.getAll());
                break;
            }
            
            case HENT_ALLE_STATUSER: {
                sendSvar(KommandoMelding.Kommando.SUKSESS, (Serializable) statusDao.getAll());
                break;
            }

            default:
                sendFeil("Ikke støttet operasjon: " + melding.getKommando());
                break;
        }
    }

    private void sendSvar(KommandoMelding.Kommando kommando, Serializable payload) throws IOException {
        KommandoMelding svar = new KommandoMelding(kommando, payload);
        ut.writeObject(svar);
        ut.flush();
    }

    private void sendFeil(String feilmelding) throws IOException {
        KommandoMelding feilSvar = new KommandoMelding(KommandoMelding.Kommando.FEIL, feilmelding);
        ut.writeObject(feilSvar);
        ut.flush();
    }

    private void lukkRessurser() {
        try {
            if (inn != null) inn.close();
            if (ut != null) ut.close();
            if (klientSocket != null) klientSocket.close();
        } catch (IOException e) {
            System.err.println("Feil ved lukking av ressurser: " + e.getMessage());
        }
    }
}

