package no.usn.objekt2eksamen.server.kommunikasjon;



import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.server.dao.Kategoridao;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Bruker;
import no.usn.objekt2eksamen.server.modell.Sak;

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
//            case OPPRETT_BRUKER:
//                Bruker nyBruker = melding.getPayloadAs(Bruker.class);
//                if (nyBruker != null) {
//                    Bruker opprettetBruker = opprettBruker(nyBruker);
//                    sendSvar(KommandoMelding.Kommando.SUKSESS, opprettetBruker);
//                } else {
//                    sendFeil("Ugyldig brukerdata");
//                }
//                break;

            case HENT_BRUKERE: {
                List<Bruker> alleBrukere = brukerDao.getAll();
                sendSvar(KommandoMelding.Kommando.SUKSESS, (Serializable) alleBrukere);
                break;
            }

            case OPPRETT_SAK:{
                Sak sak = melding.getPayloadAs(Sak.class);
                int sakId = sakDao.add(sak);
                sendSvar(KommandoMelding.Kommando.SUKSESS, sakDao.get(sakId));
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