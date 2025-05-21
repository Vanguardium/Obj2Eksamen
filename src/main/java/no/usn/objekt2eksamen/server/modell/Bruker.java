package no.usn.objekt2eksamen.server.modell;

import java.io.Serializable;

public class Bruker implements Serializable {
    // Add a serialVersionUID for better version control
    private static final long serialVersionUID = 1L;
    
    /*instangsvariabler for brukere
    I databasen har vi en tabell med brukere som har følgende kolonner:
    brukernavn og roller siden passord og autentisering ikke er relevant
    */
    private String brukernavn;
    private String rolle;

    //ENUM for de gitte roller i databasen
    public enum Rolle {
        TESTER, UTVIKLER, LEDER
    }
    
    public Bruker() {
    }

    public Bruker(String brukernavn, String rolle) {
        setBrukernavn(brukernavn);
        setRolle(rolle);
    }

    public String getBrukernavn() {
        return brukernavn;
    }
    
    public String getRolle() {
        return rolle;
    }
    
    // Disse settermetodene er antageligvis ikke nødvendige i denne omgang, 
    //siden roller allerede er satt i databasen
    public void setRolle(String rolle) {
        if (rolle.equalsIgnoreCase("tester") || rolle.equalsIgnoreCase("utvikler") || rolle.equalsIgnoreCase("leder")) {
            this.rolle = rolle;
        } else {
            throw new IllegalArgumentException("Ugyldig rolle: " + rolle);
        }
    }
    
    public void setBrukernavn(String brukernavn) {
        this.brukernavn = brukernavn;
    }

    @Override
    public String toString() {
        return brukernavn;
    }
}
