package no.usn.objekt2eksamen.server.konfigurasjon;

import no.usn.objekt2eksamen.server.kommunikasjon.KommandoMelding;
import no.usn.objekt2eksamen.server.modell.Bruker;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.util.List;

class Klient {
    private Socket socket;
    private ObjectOutputStream ut;
    private ObjectInputStream inn;
    private final String VERT;
    private final int PORT;

    public Klient() {
        this("localhost", 8000);
    }

    public Klient(String vert, int port) {
        this.VERT = vert;
        this.PORT = port;
    }

    public boolean kobleOpp() {
        try {
            System.out.println("Kobler til tjener på " + VERT + ":" + PORT + "...");
            socket = new Socket(VERT, PORT);

            // Viktig: Opprett output stream først!
            ut = new ObjectOutputStream(socket.getOutputStream());
            inn = new ObjectInputStream(socket.getInputStream());

            System.out.println("Koblet til!");
            return true;
        } catch (IOException e) {
            System.err.println("Tilkoblingsfeil: " + e.getMessage());
            return false;
        }
    }

    public KommandoMelding sendKommando(KommandoMelding.Kommando kommando, Serializable payload) {
        try {
            System.out.println("Sender kommando: " + kommando);
            KommandoMelding melding = new KommandoMelding(kommando, payload);
            ut.writeObject(melding);
            ut.flush();

            Object svar = inn.readObject();
            if (svar instanceof KommandoMelding) {
                return (KommandoMelding) svar;
            } else {
                System.err.println("Mottok ugyldig svartype");
                return new KommandoMelding(KommandoMelding.Kommando.FEIL, "Ugyldig svarformat");
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Kommunikasjonsfeil: " + e.getMessage());
            return new KommandoMelding(KommandoMelding.Kommando.FEIL, "Kommunikasjonsfeil: " + e.getMessage());
        }
    }

    // Brukeroperasjoner
//    public Bruker opprettBruker(String navn, int alder) {
//        Bruker nyBruker = new Bruker(navn, alder);
//        KommandoMelding svar = sendKommando(KommandoMelding.Kommando.OPPRETT_BRUKER, nyBruker);
//
//        if (svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
//            return svar.getPayloadAs(Bruker.class);
//        } else if (svar.getKommando() == KommandoMelding.Kommando.FEIL) {
//            String feil = (String) svar.getPayload();
//            System.err.println("Feil ved opprettelse av bruker: " + feil);
//        }
//        return null;
//    }

    public List<Bruker> hentBruker() {
        KommandoMelding svar = sendKommando(KommandoMelding.Kommando.HENT_BRUKERE, null);

        if (svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
            return (List<Bruker>) svar.getPayload();
        } else if (svar.getKommando() == KommandoMelding.Kommando.FEIL) {
            String feil = (String) svar.getPayload();
            System.err.println("Feil ved henting av bruker: " + feil);
        }
        return null;
    }

    // Produktoperasjoner
//    public Produkt opprettProdukt(String navn, double pris) {
//        Produkt nyttProdukt = new Produkt(navn, pris);
//        KommandoMelding svar = sendKommando(KommandoMelding.Kommando.OPPRETT_PRODUKT, nyttProdukt);
//
//        if (svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
//            return svar.getPayloadAs(Produkt.class);
//        } else if (svar.getKommando() == KommandoMelding.Kommando.FEIL) {
//            String feil = (String) svar.getPayload();
//            System.err.println("Feil ved opprettelse av produkt: " + feil);
//        }
//        return null;
//    }
//
//    public Produkt hentProdukt(int id) {
//        KommandoMelding svar = sendKommando(KommandoMelding.Kommando.HENT_PRODUKT, id);
//
//        if (svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
//            return svar.getPayloadAs(Produkt.class);
//        } else if (svar.getKommando() == KommandoMelding.Kommando.FEIL) {
//            String feil = (String) svar.getPayload();
//            System.err.println("Feil ved henting av produkt: " + feil);
//        }
//        return null;
//    }

    public void kobleNed() {
        try {
            if (inn != null) inn.close();
            if (ut != null) ut.close();
            if (socket != null) socket.close();
            System.out.println("Koblet fra tjeneren");
        } catch (IOException e) {
            System.err.println("Feil ved lukking av tilkobling: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Klient klient = new Klient();

        if (klient.kobleOpp()) {
            try {
              List<Bruker> list = klient.hentBruker();
              System.out.println("Brukere: " + list);
            } catch (Exception e) {
                System.err.println("Feil under behandling: " + e.getMessage());
            } finally {
                klient.kobleNed();
            }
        }
    }
}