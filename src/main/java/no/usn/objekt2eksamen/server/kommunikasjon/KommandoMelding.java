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
        OPPRETT_SAK, HENT_BRUKERE, VELG_BRUKER
    }
}