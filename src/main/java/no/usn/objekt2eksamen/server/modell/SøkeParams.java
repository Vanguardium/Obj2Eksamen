package no.usn.objekt2eksamen.server.modell;

import java.util.List;

public class SøkeParams {

    private List<Sak.Prioritet> priotriteter;
    private String reporter;
    private String brukernavn;

    public SøkeParams(List<Sak.Prioritet> priotriteter, String reporter, String brukernavn) {
        this.priotriteter = priotriteter;
        this.reporter = reporter;
        this.brukernavn = brukernavn;
    }

    public String getReporter() {
        return reporter;
    }

    public String getBrukernavn() {
        return brukernavn;
    }

    public void setBrukernavn(String brukernavn) {
        this.brukernavn = brukernavn;
    }

    public void setReporter(String reporter) {
        this.reporter = reporter;
    }

    public List<Sak.Prioritet> getPriotriteter() {
        return priotriteter;
    }

    public void setPriotriteter(List<Sak.Prioritet> priotriteter) {
        this.priotriteter = priotriteter;
    }
}
