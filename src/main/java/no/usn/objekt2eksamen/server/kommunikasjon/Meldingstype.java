package no.usn.objekt2eksamen.server.kommunikasjon;

public class Meldingstype {

    public static final int HENT_BRUKERE = 1;
    public static final int VELG_BRUKER = 2;
    public static final int HENT_SAKER = 3;
    
    public static final int HENT_STATUSER = 10;
    public static final int HENT_KATEGORIER = 11;
    public static final int HENT_PRIORITETER = 12;
    
    public static final int SOK_SAKER = 13;
    public static final int OPPRETT_SAK = 14;
    public static final int OPPDATER_SAK_STATUS = 15;
    public static final int TILDEL_SAK = 16;
    public static final int SØK_SAKER = 17;

    public static final int SUKSESS = 200;
    public static final int FEIL = 400;
}
