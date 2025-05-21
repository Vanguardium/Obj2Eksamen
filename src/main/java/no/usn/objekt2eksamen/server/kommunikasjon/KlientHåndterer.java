package no.usn.objekt2eksamen.server.kommunikasjon;



import java.io.*;
import java.net.Socket;

class KlientHåndterer implements Runnable {
    private Socket klientSocket;
    private ObjectOutputStream ut;
    private ObjectInputStream inn;

    public KlientHåndterer(Socket socket) {
        this.klientSocket = socket;
        try {
            // Viktig: Opprett output stream først!
            this.ut = new ObjectOutputStream(klientSocket.getOutputStream());
            this.inn = new ObjectInputStream(klientSocket.getInputStream());
        } catch (IOException e) {
            System.err.println("Feil ved opprettelse av strømmer: " + e.getMessage());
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

            case HENT_BRUKERE:
                Integer brukerId = melding.getPayloadAs(Integer.class);
                if (brukerId != null) {
//                    Bruker bruker = hentBruker(brukerId);
//                    if (bruker != null) {
//                        sendSvar(KommandoMelding.Kommando.SUKSESS, bruker);
//                    } else {
//                        sendFeil("Bruker ikke funnet: " + brukerId);
//                    }
                    System.out.println("Hentet bruker med ID: " + brukerId);
                } else {
                    sendFeil("Ugyldig bruker-ID");
                }
                break;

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