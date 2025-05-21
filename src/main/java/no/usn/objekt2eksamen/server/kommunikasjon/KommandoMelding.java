package no.usn.objekt2eksamen.server.kommunikasjon;
import java.io.Serializable;

public class KommandoMelding implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Kommando kommando;
    private final Serializable payload;

    public KommandoMelding(Kommando kommando, Serializable payload) {
        this.kommando = kommando;
        this.payload = payload;
    }

    public Kommando getKommando() {
        return kommando;
    }

    public Serializable getPayload() {
        return payload;
    }

    @SuppressWarnings("unchecked")
    public <T> T getPayloadAs(Class<T> klasse) {
        if (payload != null && klasse.isInstance(payload)) {
            return (T) payload;
        }
        return null;
    }

    public enum Kommando implements Serializable {
        FEIL,
        SUKSESS,
        OPPRETT_SAK, 
        HENT_BRUKERE,
        HENT_BRUKER,
        HENT_SAK,
        HENT_ALLE_SAKER,
        SØK_SAKER,
        OPPDATER_SAK,
        OPPDATER_UTVIKLER_KOMMENTAR,
        OPPDATER_TESTER_TILBAKEMELDING,
        OPPDATER_STATUS,
        OPPDATER_MOTTAKER,
        OPPDATER_REPORTER,
        TILDEL_SAK_TIL_UTVIKLER,
        HENT_ALLE_KATEGORIER,
        HENT_ALLE_STATUSER
    }
}
